package com.drobosoft.DReader.data.booxy

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONException
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.parser.Parser
import java.io.IOException
import java.security.MessageDigest
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.TimeUnit

data class BooxyBook(
    val id: Int,
    val title: String,
    val originalTitle: String = "",
    val authors: String = "",
    val description: String = "",
    val year: String = "",
    val isbn: String = "",
    val pages: Int? = null,
    val language: String = "",
    val rating: Float? = null,
    val matchScore: Int = 0,
    val authorMatched: Boolean = false,
    val strongAuthorMatch: Boolean = false,
    val isbnMatched: Boolean = false,
)

data class BooxyBookUserState(
    val userStars: Int = 0,
    val remotePercent: Int? = null,
    val remotePage: Int? = null,
    val remoteTotalPages: Int? = null,
)

data class BooxySearchOutcome(
    val books: List<BooxyBook>,
    val executedQueries: List<String>,
)

data class BooxyBooklist(val id: Int, val name: String)

class BooxyRepository(context: Context) {
    private val credentialStore = BooxyCredentialStore(context.applicationContext)
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun savedUsername(): String? = withContext(Dispatchers.IO) {
        runCatching { credentialStore.read()?.username }.getOrNull()
    }

    suspend fun signIn(username: String, password: String) = withContext(Dispatchers.IO) {
        require(username.isNotBlank() && password.isNotBlank()) { "Zadejte přezdívku a heslo." }
        val result = api(
            "/Account/Login",
            form = listOf(
                "nick" to username.trim(),
                "password" to doubleMd5(password),
            ),
        )
        requireStatus(result, "OK")
        val user = result.optJSONObject("user")
            ?: throw IOException("Odpověď CBDB neobsahuje přihlášeného uživatele.")
        val token = user.optString("user_token")
        val userId = user.optInt("id", 0)
        if (token.isBlank() || userId <= 0) {
            throw IOException("Odpověď CBDB neobsahuje platný token nebo ID uživatele.")
        }
        credentialStore.write(BooxyAccount(username.trim(), userId, token))
    }

    suspend fun signOut() = withContext(Dispatchers.IO) { credentialStore.clear() }

    /**
     * Searches CBDB without any language filters via public web adv_search (with API fallback),
     * tries smart title variants when needed, and scores results by author + title + ISBN.
     */
    suspend fun searchBooksSmart(
        title: String,
        authorHint: String,
        isbn: String?,
    ): BooxySearchOutcome = withContext(Dispatchers.IO) {
        val found = linkedMapOf<Int, BooxyBook>()
        val usedQueries = ArrayList<String>()

        val cleanIsbn = isbn.orEmpty().filter(Char::isLetterOrDigit)
        if (cleanIsbn.length in 10..13) {
            val response = runCatching {
                api("/Search/FindByISBNExtended/${Uri.encode(cleanIsbn)}")
            }.getOrNull()
            if (response != null && status(response) == "OK") {
                usedQueries += "ISBN: $cleanIsbn"
                booksArray(response.optJSONObject("search_results"))?.forEach { book ->
                    found[book.id] = book.copy(isbnMatched = true)
                }
            }
        }

        val variants = buildTitleSearchQueries(title, authorHint)
        for (query in variants) {
            if (found.values.any { it.isbnMatched }) break
            val hasStrongMatch = found.values.any {
                val scored = scoreBook(it, title, authorHint)
                scored.matchScore >= STRONG_MATCH_THRESHOLD &&
                    (authorHint.isBlank() || scored.authorMatched)
            }
            if (hasStrongMatch) break

            usedQueries += query
            val webResults = runCatching { searchWebAdv(query, fromPage = 1) }.getOrNull()
            if (webResults != null) {
                webResults.books.forEach { book -> found.putIfAbsent(book.id, book) }
                // If page 1 is full (50) and still no author match, fetch page 2 once
                if (webResults.totalReturned >= 50 && authorHint.isNotBlank() &&
                    found.values.none { scoreBook(it, title, authorHint).authorMatched }
                ) {
                    runCatching { searchWebAdv(query, fromPage = 2) }.getOrNull()?.books?.forEach { book ->
                        found.putIfAbsent(book.id, book)
                    }
                }
            } else {
                val form = listOf(
                    "name" to query,
                    "is_books" to "1",
                    "search_original" to "1",
                )
                val response = api("/Search/FindByName/", form = form)
                if (status(response) == "OK") {
                    booksArray(response.optJSONObject("search_results"))?.forEach { book ->
                        found.putIfAbsent(book.id, book)
                    }
                }
            }
        }

        val scored = found.values
            .map { scoreBook(it, title, authorHint) }
            .sortedWith(
                compareByDescending<BooxyBook> { it.isbnMatched }
                    .thenByDescending { it.strongAuthorMatch && it.matchScore >= 90 }
                    .thenByDescending { it.matchScore }
                    .thenByDescending { it.authorMatched }
                    .thenBy { it.title.lowercase(Locale.ROOT) },
            )

        BooxySearchOutcome(books = scored, executedQueries = usedQueries)
    }

    private data class WebSearchBatch(
        val books: List<BooxyBook>,
        val totalReturned: Int,
    )

    private fun searchWebAdv(query: String, fromPage: Int = 1, isbn: String = ""): WebSearchBatch {
        val url = "https://www.cbdb.cz/ajax_server/adv_search.php".toHttpUrl().newBuilder()
            .addQueryParameter("action", "adv_search")
            .addQueryParameter("from", fromPage.toString())
            .addQueryParameter("name", query)
            .addQueryParameter("orig", "1")
            .addQueryParameter("category_1", "")
            .addQueryParameter("category_2", "")
            .addQueryParameter("category_3", "")
            .addQueryParameter("tag_1", "")
            .addQueryParameter("tag_2", "")
            .addQueryParameter("tag_3", "")
            .addQueryParameter("publisher", "")
            .addQueryParameter("rating", "")
            .addQueryParameter("isbn", isbn)
            .addQueryParameter("readed", "")
            .addQueryParameter("in_serie", "")
            .addQueryParameter("lang", "")
            .addQueryParameter("is_audiobook", "0")
            .addQueryParameter("is_ebook", "0")
            .build()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "DReader/1.0 (Android)")
            .header("X-Requested-With", "XMLHttpRequest")
            .header("Referer", "https://www.cbdb.cz/")
            .get()
            .build()

        val xml = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("CBDB Web HTTP ${response.code}.")
            response.body?.string().orEmpty()
        }
        if (xml.isBlank()) return WebSearchBatch(emptyList(), 0)

        val doc = Jsoup.parse(xml, "", Parser.xmlParser())
        val totalNum = doc.selectFirst("num")?.text()?.trim()?.toIntOrNull() ?: 0
        val books = doc.select("item").mapNotNull { item ->
            val bookUrl = item.selectFirst("url")?.text()?.trim().orEmpty()
            val id = Regex("""kniha-(\d+)""").find(bookUrl)?.groupValues?.get(1)?.toIntOrNull()
                ?: return@mapNotNull null
            val rawName = item.selectFirst("name")?.text().orEmpty()
            val rawOrig = item.selectFirst("orig_name")?.text().orEmpty()
            val rawAuthors = item.selectFirst("authors")?.text().orEmpty()

            val cleanName = Jsoup.parse(rawName).text().trim()
            val cleanOrig = Jsoup.parse(rawOrig).text().trim()
            // <authors> contains <a> tags separated by whitespace/newlines
            val authorLinks = Jsoup.parse(rawAuthors).select("a")
                .map { it.text().trim() }
                .filter(String::isNotBlank)
            val cleanAuthors = if (authorLinks.isNotEmpty()) {
                authorLinks.joinToString(", ")
            } else {
                Jsoup.parse(rawAuthors).text().replace(Regex("\\s+"), " ").trim()
            }

            BooxyBook(
                id = id,
                title = cleanName.ifBlank { cleanOrig },
                originalTitle = cleanOrig,
                authors = cleanAuthors,
                rating = null,
            )
        }
        return WebSearchBatch(books = books, totalReturned = totalNum.coerceAtLeast(books.size))
    }

    suspend fun bookDetails(bookId: Int): BooxyBook = withContext(Dispatchers.IO) {
        require(bookId > 0) { "Neplatné ID knihy CBDB." }
        val response = api("/Book/GetById/$bookId")
        requireStatus(response, "OK")
        parseBook(
            response.optJSONObject("book")
                ?: throw IOException("Odpověď CBDB neobsahuje detail knihy."),
        ).also {
            if (it.id <= 0) throw IOException("Detail CBDB neobsahuje platné ID knihy.")
        }
    }

    suspend fun fetchUserBookState(bookId: Int): BooxyBookUserState = withContext(Dispatchers.IO) {
        val account = runCatching { authenticatedAccount() }.getOrNull()
            ?: return@withContext BooxyBookUserState()

        val stars = runCatching {
            val res = api("/BookItems/HasRating/$bookId", account.token)
            if (status(res) == "OK") {
                val r = res.optJSONObject("rating")
                r?.optInt("star", r.optInt("rating", 0))?.coerceIn(0, 5) ?: 0
            } else 0
        }.getOrDefault(0)

        var remotePercent: Int? = null
        var remotePage: Int? = null
        var remoteTotalPages: Int? = null
        runCatching {
            val res = api("/Book/GetAllProgresses", account.token)
            if (status(res) == "OK") {
                val booksArr = res.optJSONObject("progress_info")?.optJSONArray("books")
                if (booksArr != null) {
                    for (i in 0 until booksArr.length()) {
                        val item = booksArr.optJSONObject(i) ?: continue
                        val id = item.optInt("id", item.optInt("book_id", 0))
                        if (id == bookId) {
                            val prog = item.optJSONObject("progress") ?: item
                            val type = prog.optString("progress_type")
                            val actual = prog.optInt("actual_page", -1)
                            val pages = prog.optInt("pages", -1)
                            if (type == "percent" && actual in 0..100) {
                                remotePercent = actual
                            } else if (type == "pages" && actual >= 0 && pages > 0) {
                                remotePage = actual
                                remoteTotalPages = pages
                            }
                            break
                        }
                    }
                }
            }
        }

        BooxyBookUserState(
            userStars = stars,
            remotePercent = remotePercent,
            remotePage = remotePage,
            remoteTotalPages = remoteTotalPages,
        )
    }

    suspend fun syncProgress(
        bookId: Int,
        percent: Int,
        currentPage: Int?,
        totalPages: Int?,
        finished: Boolean,
    ) = withContext(Dispatchers.IO) {
        require(bookId > 0) { "Neplatné ID knihy CBDB." }
        val account = authenticatedAccount()
        val lists = api("/Booklist/GetUserBooklists/${account.userId}", account.token)
        requireStatus(lists, "OK")
        val booklists = jsonArray(lists, "booklists").mapNotNull(::parseBooklist)
        val targetList = booklists.firstOrNull {
            if (finished) isReadList(it.name) else isReadingList(it.name)
        } ?: throw IOException(
            if (finished) "V účtu CBDB nebyl nalezen seznam přečtených knih."
            else "V účtu CBDB nebyl nalezen seznam právě čtu.",
        )

        val listBooks = api(
            "/Booklist/GetBooksFromBooklist/${targetList.id}",
            account.token,
            listOf("user" to account.userId.toString(), "sort" to "bookname"),
        )
        requireStatus(listBooks, "OK")
        val alreadyAdded = jsonArray(listBooks, "books").any { entry ->
            val book = entry.optJSONObject("book") ?: entry
            book.optInt("id", entry.optInt("book_id", 0)) == bookId
        }
        if (!alreadyAdded) {
            val added = api(
                "/Booklist/AddBookToBooklist",
                account.token,
                listOf("booklist_id" to targetList.id.toString(), "book_id" to bookId.toString()),
            )
            requireStatus(added, "OK", "ACCEPT_OK", "DIRECT_OK")
        }

        val form = if (!finished && currentPage != null && totalPages != null && totalPages > 0 && currentPage in 0..totalPages) {
            listOf(
                "progress_type" to "pages",
                "actual_page" to currentPage.toString(),
                "pages" to totalPages.toString(),
            )
        } else {
            val actualPercent = if (finished) 100 else percent.coerceIn(0, 100)
            listOf(
                "progress_type" to "percent",
                "actual_page" to actualPercent.toString(),
            )
        }
        val updated = api("/Book/SetProgress/$bookId", account.token, form)
        requireStatus(updated, "OK")
    }

    suspend fun rateBook(bookId: Int, stars: Int) = withContext(Dispatchers.IO) {
        require(bookId > 0) { "Neplatné ID knihy CBDB." }
        require(stars in 1..5) { "Hodnocení musí být v rozsahu 1 až 5." }
        val account = authenticatedAccount()
        val existing = api("/BookItems/HasRating/$bookId", account.token)
        requireStatus(existing, "OK")
        val rating = existing.optJSONObject("rating")
        val response = if (rating != null && rating.optInt("id", 0) > 0) {
            api(
                "/BookItems/UpdateRating/${rating.getInt("id")}",
                account.token,
                listOf("star" to stars.toString()),
            )
        } else {
            api("/BookItems/AddRating/$bookId", account.token, listOf("star" to stars.toString()))
        }
        requireStatus(response, "OK", "ACCEPT_OK", "DIRECT_OK")
    }

    private fun authenticatedAccount(): BooxyAccount {
        val saved = credentialStore.read()
            ?: throw IOException("Nejprve se přihlaste k účtu CBDB / Booxy.")
        val refreshed = api("/Account/RefreshToken", saved.token)
        return when (status(refreshed)) {
            "OK" -> {
                val token = refreshed.optJSONObject("user")?.optString("user_token").orEmpty()
                if (token.isNotBlank()) {
                    saved.copy(token = token).also(credentialStore::write)
                } else {
                    throw IOException("CBDB nevrátilo nový přihlašovací token.")
                }
            }
            "NOT_AUTHORIZED" -> {
                credentialStore.clear()
                throw IOException("Přihlášení k CBDB vypršela. Přihlaste se prosím znovu.")
            }
            else -> throw apiFailure(status(refreshed))
        }
    }

    private fun api(
        path: String,
        token: String? = null,
        form: List<Pair<String, String>>? = null,
    ): JSONObject {
        val headers = okhttp3.Headers.Builder()
            .add("App-Version", "4755")
            .add("App-Platform", "android")
            .add("User-Lang", "cs")
            .add("User-Lang-Ui", "cs")
            .add("Accept-Charset", "UTF-8")
        if (!token.isNullOrBlank()) {
            headers.add("User-Token", token)
            headers.add("Cookie", "PHPSESSID=$token")
        }
        val body = form?.let { fields ->
            MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .apply { fields.forEach { (name, value) -> addFormDataPart(name, value) } }
                .build()
        }
        val request = Request.Builder()
            .url("$API$path")
            .headers(headers.build())
            .apply { if (body != null) post(body) }
            .build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("CBDB HTTP ${response.code}.")
            val text = response.body?.string().orEmpty()
            try {
                JSONObject(text)
            } catch (_: JSONException) {
                throw IOException("CBDB vrátilo neplatnou odpověď.")
            }
        }
    }

    private fun parseBook(json: JSONObject): BooxyBook {
        val authors = json.optJSONArray("authors")?.let { array ->
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index)
                item?.optString("full_name")?.takeIf(String::isNotBlank)
                    ?: item?.let {
                        listOf(it.optString("name"), it.optString("surname"))
                            .filter(String::isNotBlank)
                            .joinToString(" ")
                            .takeIf(String::isNotBlank)
                    }
            }.joinToString(", ")
        } ?: json.optString("authorsAsString").takeIf(String::isNotBlank)
            ?: json.optString("author")
        val release = json.optJSONArray("releases")?.optJSONObject(0)
        val languageValue = json.opt("language")
        val language = when (languageValue) {
            is JSONObject -> languageValue.optString("lang", languageValue.optString("name"))
            is String -> languageValue
            else -> ""
        }
        return BooxyBook(
            id = json.optInt("id", 0),
            title = json.optString("name"),
            originalTitle = json.optString("orig_name"),
            authors = authors,
            description = json.optString("description", json.optString("story")),
            year = release?.optString("year").orEmpty().ifBlank { json.optString("orig_year") },
            isbn = release?.optString("isbn").orEmpty(),
            pages = release?.optInt("pages")?.takeIf { it > 0 },
            language = language,
            rating = json.optDouble("rating", Double.NaN).takeIf(Double::isFinite)?.toFloat(),
        )
    }

    private fun booksArray(results: JSONObject?): List<BooxyBook>? =
        results?.optJSONArray("books")?.let { array ->
            (0 until array.length()).mapNotNull { index ->
                array.optJSONObject(index)?.let(::parseBook)?.takeIf { it.id > 0 }
            }
        }

    private fun parseBooklist(json: JSONObject): BooxyBooklist? =
        json.optInt("id", 0).takeIf { it > 0 }?.let { BooxyBooklist(it, json.optString("name")) }

    private fun jsonArray(json: JSONObject, key: String): List<JSONObject> {
        val array = json.optJSONArray(key) ?: return emptyList()
        return (0 until array.length()).mapNotNull(array::optJSONObject)
    }

    private fun status(json: JSONObject): String =
        json.optJSONObject("info")?.optString("status").orEmpty()

    private fun requireStatus(json: JSONObject, vararg accepted: String) {
        val actual = status(json)
        if (actual !in accepted) throw apiFailure(actual)
    }

    private fun apiFailure(code: String): IOException = when (code) {
        "WRONG_NICK_OR_PASSWORD", "WRONG_EMAIL_OR_PASSWORD" ->
            IOException("Nesprávná přezdívka nebo heslo CBDB / Booxy.")
        "EMPTY_NICK_OR_PASSWORD" -> IOException("Zadejte přezdívku a heslo.")
        "NOT_AUTHORIZED" -> IOException("Přihlášení k CBDB vypršelo. Přihlaste se znovu.")
        "FORBIDDEN" -> IOException("CBDB tuto operaci nepovolilo.")
        "NONEXISTENT_BOOK" -> IOException("Kniha v katalogu CBDB nebyla nalezena.")
        "NO_RESULT" -> IOException("CBDB nenašlo žádný výsledek.")
        "" -> IOException("CBDB nevrátilo stav operace.")
        else -> IOException("CBDB vrátilo chybu: $code")
    }

    private fun isReadList(name: String): Boolean {
        val value = normalized(name)
        if ("reading" in value || "prave ctu" in value || "ctu" in value) return false
        return listOf("precteno", "prectene", "precitane", "przeczytane", "read").any(value::contains)
    }

    private fun isReadingList(name: String): Boolean {
        val value = normalized(name)
        return listOf("prave ctu", "ctu", "reading").any(value::contains)
    }

    private fun doubleMd5(password: String): String {
        fun md5Hex(value: String): String = MessageDigest.getInstance("MD5")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return md5Hex(md5Hex(password))
    }

    internal fun buildTitleSearchQueries(rawTitle: String, rawAuthor: String): List<String> {
        val cleaned = rawTitle
            .replace(Regex("""\([^)]*\)"""), " ")
            .replace(Regex("""\[[^\]]*]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (cleaned.isBlank()) return emptyList()

        val candidates = LinkedHashSet<String>()
        candidates += cleaned

        // Subtitle split (e.g. "El Sendador: Am Rio de la Plata")
        val splitParts = cleaned.split(Regex("""\s*[:–—-]\s*"""))
            .map(String::trim)
            .filter { it.length >= 4 }
        splitParts.maxByOrNull { it.length }?.let { candidates += it }

        // Strip leading prepositions / articles (e.g. "Na Rio de la Plata" -> "Rio de la Plata")
        val withoutLeadingStopWords = cleaned.split(Regex("""\s+"""))
            .dropWhile { normalized(it) in LEADING_STOP_WORDS }
            .joinToString(" ")
            .trim()
        if (withoutLeadingStopWords.length >= 4) {
            candidates += withoutLeadingStopWords
        }

        // Distinctive keywords (e.g. "Rio Plata") and single strongest keyword fallback ("Plata")
        val contentWords = normalized(cleaned).split(' ')
            .filter { it.length >= 3 && it !in ALL_STOP_WORDS }
            .distinct()
        if (contentWords.size >= 2) {
            candidates += contentWords.sortedByDescending { it.length }.take(3).joinToString(" ")
        }
        contentWords.maxByOrNull { it.length }?.takeIf { it.length >= 4 }?.let { strongest ->
            candidates += strongest
        }

        return candidates.filter { it.length >= 3 }.take(MAX_SEARCH_VARIANTS)
    }

    internal fun scoreBook(book: BooxyBook, queryTitle: String, queryAuthor: String): BooxyBook {
        val normQueryTitle = normalized(queryTitle)
        val normTitle = normalized(book.title)
        val normOrig = normalized(book.originalTitle)

        var score = if (book.isbnMatched) 200 else 0
        val authorMatch = scoreAuthorMatch(queryAuthor, book.authors)
        score += authorMatch.points

        fun titleSimilarity(candidate: String): Int {
            if (candidate.isBlank() || normQueryTitle.isBlank()) return 0
            if (candidate == normQueryTitle) return 100
            var pts = 0
            if (candidate.contains(normQueryTitle) || normQueryTitle.contains(candidate)) {
                pts += 55
            }
            val qTokens = normQueryTitle.split(' ').filter { it.length >= 3 && it !in ALL_STOP_WORDS }.distinct()
            val cTokens = candidate.split(' ').filter { it.length >= 2 }.toSet()
            if (qTokens.isNotEmpty()) {
                val hits = qTokens.count { qt -> qt in cTokens || candidate.contains(qt) }
                pts = maxOf(pts, (hits * 50) / qTokens.size)
            }
            return pts
        }

        score += maxOf(titleSimilarity(normTitle), titleSimilarity(normOrig))
        return book.copy(
            matchScore = score,
            authorMatched = authorMatch.matched,
            strongAuthorMatch = authorMatch.strong,
        )
    }

    private data class AuthorMatchResult(
        val points: Int,
        val matched: Boolean,
        val strong: Boolean,
    )

    /**
     * Resiliently matches author names regardless of order ("Karl May" vs "May, Karl"),
     * middle names ("Karl Friedrich May"), initials ("K. May", "Uwe H. Wilken"),
     * or localized first names ("Karel May" vs "Karl May").
     */
    private fun scoreAuthorMatch(queryAuthorRaw: String, bookAuthorsRaw: String): AuthorMatchResult {
        val qNorm = normalized(queryAuthorRaw)
        val bNorm = normalized(bookAuthorsRaw)
        if (qNorm.isBlank() || bNorm.isBlank()) return AuthorMatchResult(0, matched = false, strong = false)

        val queryCandidates = splitAuthorCandidates(queryAuthorRaw)
        val bookCandidates = splitAuthorCandidates(bookAuthorsRaw)

        var best = AuthorMatchResult(-40, matched = false, strong = false)
        for (q in queryCandidates) {
            for (b in bookCandidates) {
                val candidate = compareSingleAuthor(q, b)
                if (candidate.points > best.points) best = candidate
            }
        }
        return best
    }

    private fun splitAuthorCandidates(raw: String): List<List<String>> {
        // Split multiple authors on ';', '&', '/', ' a ', and ',' only when both sides have >= 2 words
        // so "May, Karl" stays one author while "Karl May, Jules Verne" splits into two.
        val primaryParts = raw.split(Regex("""\s*[;/&]\s*|\s+a\s+""", RegexOption.IGNORE_CASE))
        val out = ArrayList<List<String>>()
        for (part in primaryParts) {
            val commaSplit = part.split(',').map { normalized(it) }.filter { it.isNotBlank() }
            if (commaSplit.size > 1 && commaSplit.all { it.split(' ').size >= 2 }) {
                commaSplit.forEach { sub ->
                    val tokens = authorTokens(sub)
                    if (tokens.isNotEmpty()) out += tokens
                }
            } else {
                val tokens = authorTokens(normalized(part))
                if (tokens.isNotEmpty()) out += tokens
            }
        }
        return out
    }

    private fun authorTokens(norm: String): List<String> =
        norm.split(' ')
            .filter { it.isNotBlank() && it !in AUTHOR_NOISE_WORDS }

    private fun compareSingleAuthor(qTokens: List<String>, bTokens: List<String>): AuthorMatchResult {
        if (qTokens.isEmpty() || bTokens.isEmpty()) return AuthorMatchResult(0, matched = false, strong = false)

        val qSet = qTokens.toSet()
        val bSet = bTokens.toSet()
        if (qSet == bSet) {
            return AuthorMatchResult(points = 100, matched = true, strong = true)
        }

        fun tokenCompatible(a: String, b: String): Boolean {
            if (a == b) return true
            if (a.length == 1 && b.startsWith(a)) return true
            if (b.length == 1 && a.startsWith(b)) return true
            // Handles localized given names like "karel" vs "karl" or "alexander" vs "alexandr"
            if (a.length >= 4 && b.length >= 4 && a.take(3) == b.take(3)) return true
            return false
        }

        // Check if every token of the shorter author name matches a distinct token in the longer name
        val (shorter, longer) = if (qTokens.size <= bTokens.size) qTokens to bTokens else bTokens to qTokens
        val usedLonger = BooleanArray(longer.size)
        var exactMultiCharHits = 0
        var compatibleHits = 0

        for (sTok in shorter) {
            var matchedIdx = -1
            // Prefer exact match first
            for (i in longer.indices) {
                if (!usedLonger[i] && longer[i] == sTok) {
                    matchedIdx = i
                    if (sTok.length >= 2) exactMultiCharHits++
                    break
                }
            }
            if (matchedIdx < 0) {
                for (i in longer.indices) {
                    if (!usedLonger[i] && tokenCompatible(sTok, longer[i])) {
                        matchedIdx = i
                        break
                    }
                }
            }
            if (matchedIdx >= 0) {
                usedLonger[matchedIdx] = true
                compatibleHits++
            }
        }

        if (compatibleHits == shorter.size && exactMultiCharHits >= 1) {
            val points = if (exactMultiCharHits >= 2 || shorter.size == 1 && exactMultiCharHits == 1 && longer.size == 1) 95 else 85
            return AuthorMatchResult(points = points, matched = true, strong = true)
        }

        // Check surname-only match (e.g. different/abbreviated first name, or localized first name)
        val significantExactMatches = qTokens.count { qt -> qt.length >= 3 && qt in bSet }
        if (significantExactMatches >= 1) {
            val points = if (significantExactMatches >= 2) 80 else 50
            return AuthorMatchResult(points = points, matched = true, strong = significantExactMatches >= 2)
        }

        return AuthorMatchResult(points = -40, matched = false, strong = false)
    }

    private fun normalized(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^\\p{Alnum}]+"), " ")
            .trim()

    private companion object {
        const val API = "https://ms.cbdb.cz/v2"
        const val MAX_SEARCH_VARIANTS = 5
        const val STRONG_MATCH_THRESHOLD = 120
        val LEADING_STOP_WORDS = setOf(
            "na", "v", "ve", "u", "o", "k", "ke", "s", "se", "z", "ze", "za", "po", "pod", "nad", "do", "od", "pro",
            "the", "a", "an", "am", "im", "in", "on", "of", "der", "die", "das", "ein", "eine", "le", "la", "les", "el",
        )
        val ALL_STOP_WORDS = LEADING_STOP_WORDS + setOf("and", "und", "et", "de", "del", "di", "du", "von")
        val AUTHOR_NOISE_WORDS = setOf("dr", "prof", "ing", "mgr", "phdr", "mudr", "judr", "jr", "sr")
    }
}

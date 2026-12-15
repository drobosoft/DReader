package com.drobosoft.DReader.data.booxy

import android.content.Context
import android.net.Uri
import android.util.Log
import com.drobosoft.DReader.BuildConfig
import com.drobosoft.DReader.data.api.HttpClientProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener
import org.jsoup.Jsoup
import java.io.IOException
import java.security.MessageDigest
import java.text.Normalizer
import java.util.Locale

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
    val inReadingList: Boolean = false,
    val inReadList: Boolean = false,
) {
    val isInAnyList: Boolean get() = inReadingList || inReadList
}

data class BooxySearchOutcome(
    val books: List<BooxyBook>,
    val executedQueries: List<String>,
)

data class BooxyBooklist(val id: Int, val name: String)

class BooxyRepository(context: Context) {
    private val appContext = context.applicationContext
    private val credentialStore = BooxyCredentialStore(appContext)
    private val client: OkHttpClient = HttpClientProvider.booxyClient
    private val linkPrefs by lazy {
        appContext.getSharedPreferences("booxy_book_links", Context.MODE_PRIVATE)
    }

    fun getLinkedBookId(bookKey: String): Int? =
        linkPrefs.getInt(bookKey, -1).takeIf { it > 0 }

    fun saveLinkedBookId(bookKey: String, cbdbBookId: Int) {
        if (bookKey.isNotBlank() && cbdbBookId > 0) {
            linkPrefs.edit().putInt(bookKey, cbdbBookId).apply()
        }
    }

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
     * Searches by ISBN, the standard and original-title APIs, then CBDB fulltext as a fallback.
     * Results are scored by author, title, and ISBN across smart title variants.
     */
    suspend fun searchBooksSmart(
        title: String,
        authorHint: String,
        isbn: String?,
        preferOriginalTitles: Boolean = false,
    ): BooxySearchOutcome = withContext(Dispatchers.IO) {
        val found = linkedMapOf<Int, BooxyBook>()
        val usedQueries = ArrayList<String>()

        val cleanIsbn = isbn.orEmpty().filter(Char::isLetterOrDigit)
        if (cleanIsbn.length in 10..13) {
            val response = runCatching { api("/Search/FindByISBNExtended/${Uri.encode(cleanIsbn)}") }
                .onFailure { debugLog("ISBN lookup failed: ${it.message}") }
                .getOrNull()
            if (response != null && status(response) == "OK") {
                usedQueries += "ISBN $cleanIsbn"
                booksArray(response.optJSONObject("search_results"))?.forEach { book ->
                    found[book.id] = book.copy(isbnMatched = true)
                }
            }
        }

        val variants = buildTitleSearchQueries(title, authorHint).toMutableList()
        val authorSurname = normalizeAuthorForInput(authorHint)
            .split(Regex("\\s+"))
            .lastOrNull { it.length >= 3 }
            .orEmpty()
        if (variants.isNotEmpty() && authorSurname.isNotBlank()) {
            val withAuthor = "${variants.first()} $authorSurname"
            if (withAuthor !in variants) variants += withAuthor
        }

        for (query in variants) {
            if (found.values.any { it.isbnMatched }) break
            usedQueries += query

            if (!preferOriginalTitles) {
                searchBooxyApi(query, searchOriginal = false)
                    .forEach { found.putIfAbsent(it.id, it) }
            }

            var hasStrongHit = found.values.any {
                val scored = scoreBook(it, title, authorHint)
                scored.matchScore >= STRONG_MATCH_THRESHOLD &&
                    (authorHint.isBlank() || scored.authorMatched)
            }
            if (preferOriginalTitles || !hasStrongHit) {
                searchBooxyApi(query, searchOriginal = true)
                    .forEach { found.putIfAbsent(it.id, it) }
            }

            hasStrongHit = found.values.any {
                val scored = scoreBook(it, title, authorHint)
                scored.matchScore >= STRONG_MATCH_THRESHOLD &&
                    (authorHint.isBlank() || scored.authorMatched)
            }

            if (!hasStrongHit) {
                runCatching { searchCbdbFulltext(query) }
                    .onFailure { debugLog("CBDB fulltext failed for '$query': ${it.message}") }
                    .getOrDefault(emptyList())
                    .forEach { found.putIfAbsent(it.id, it) }
            }

            val done = found.values.any {
                val scored = scoreBook(it, title, authorHint)
                scored.matchScore >= STRONG_MATCH_THRESHOLD &&
                    (authorHint.isBlank() || scored.authorMatched)
            }
            if (done) break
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

        debugLog("searchBooksSmart('$title', author='$authorHint') -> ${scored.size} books")
        BooxySearchOutcome(
            books = scored,
            executedQueries = usedQueries,
        )
    }

    private fun searchBooxyApi(query: String, searchOriginal: Boolean): List<BooxyBook> {
        val form = buildList {
            add("name" to query)
            add("is_books" to "1")
            if (searchOriginal) add("search_original" to "1")
        }
        val response = runCatching { api("/Search/FindByName", form = form) }
            .onFailure {
                debugLog(
                    "Booxy API Search/FindByName(orig=$searchOriginal) failed for '$query': ${it.message}",
                )
            }
            .getOrNull() ?: return emptyList()

        val responseStatus = status(response)
        if (responseStatus != "OK") {
            debugLog(
                "Booxy API Search/FindByName(orig=$searchOriginal) status='$responseStatus' for '$query'",
            )
            return emptyList()
        }
        val books = booksArray(response.optJSONObject("search_results")).orEmpty()
        debugLog("Booxy API Search/FindByName(orig=$searchOriginal) '$query' -> ${books.size} books")
        return books
    }

    private fun searchCbdbFulltext(query: String): List<BooxyBook> {
        val url = "https://www.cbdb.cz/hledat".toHttpUrl().newBuilder()
            .addQueryParameter("text", query)
            .build()
        val request = Request.Builder()
            .url(url)
            .header(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36",
            )
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "cs-CZ,cs;q=0.9,en;q=0.5")
            .get()
            .build()
        val (finalUrl, html) = client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            debugLog(
                "FULLTEXT GET $url -> HTTP ${response.code}, finalUrl=${response.request.url}, len=${body.length}",
            )
            if (!response.isSuccessful) {
                debugLog("FULLTEXT error snippet: ${body.take(400)}")
                throw IOException("CBDB fulltext HTTP ${response.code}.")
            }
            response.request.url.toString() to body
        }
        if (html.isBlank()) return emptyList()
        val doc = Jsoup.parse(html, "https://www.cbdb.cz")

        val directId = Regex("""kniha-(\d+)-""").find(finalUrl)?.groupValues?.get(1)?.toIntOrNull()
        if (directId != null) {
            val title = doc.selectFirst("h1")?.text()?.trim().orEmpty()
            val authors = doc.select("a[href*='autor-']")
                .map { it.text().trim() }
                .filter(String::isNotBlank)
                .distinct()
                .joinToString(", ")
            if (title.isNotBlank()) {
                debugLog("FULLTEXT direct redirect -> id=$directId, title='$title', authors='$authors'")
                return listOf(BooxyBook(id = directId, title = title, authors = authors))
            }
        }

        val parsed = doc.select("a[href*='kniha-']")
            .mapNotNull { link ->
                val href = link.attr("href")
                val id = Regex("""kniha-(\d+)-""").find(href)?.groupValues?.get(1)?.toIntOrNull()
                    ?: return@mapNotNull null
                val row = link.closest("div, li, tr") ?: link.parent() ?: return@mapNotNull null
                val title = link.text().trim()
                if (title.isBlank()) return@mapNotNull null
                val authors = row.select("a[href*='autor-']")
                    .map { it.text().trim() }
                    .filter(String::isNotBlank)
                    .distinct()
                    .joinToString(", ")
                val year = Regex("""\b(1[5-9]\d{2}|20\d{2})\b""")
                    .find(row.text())?.value.orEmpty()
                BooxyBook(id = id, title = title, authors = authors, year = year)
            }
            .distinctBy(BooxyBook::id)
        debugLog("FULLTEXT parsed ${parsed.size} books for '$query'")
        return parsed
    }

    private fun debugLog(message: String) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, message)
        }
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

        var inReadingList = false
        var inReadList = false
        runCatching {
            val lists = api("/Booklist/GetUserBooklists/${account.userId}", account.token)
            if (status(lists) == "OK") {
                val booklists = jsonArray(lists, "booklists").mapNotNull(::parseBooklist)
                val readingList = booklists.firstOrNull { isReadingList(it.name) }
                val readList = booklists.firstOrNull { isReadList(it.name) }

                fun listContainsBook(listId: Int): Boolean {
                    val response = api(
                        "/Booklist/GetBooksFromBooklist/$listId",
                        account.token,
                        listOf(
                            "user" to account.userId.toString(),
                            "sort" to "book_name",
                        ),
                    )
                    if (status(response) != "OK") return false
                    return jsonArray(response, "books").any { entry ->
                        val book = entry.optJSONObject("book") ?: entry
                        book.optInt("id", book.optInt("book_id", 0)) == bookId
                    }
                }

                if (readingList != null) {
                    inReadingList = runCatching { listContainsBook(readingList.id) }.getOrDefault(false)
                }
                if (readList != null) {
                    inReadList = runCatching { listContainsBook(readList.id) }.getOrDefault(false)
                }
            }
        }.onFailure { debugLog("Failed to fetch user booklists: ${it.message}") }

        BooxyBookUserState(
            userStars = stars,
            remotePercent = remotePercent,
            remotePage = remotePage,
            remoteTotalPages = remoteTotalPages,
            inReadingList = inReadingList,
            inReadList = inReadList,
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
        val endpoint = "$API/${path.trimStart('/')}"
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
            .url(endpoint)
            .headers(headers.build())
            .apply { if (body != null) post(body) }
            .build()
        val safeFormSummary = form?.joinToString(", ") { (key, value) ->
            if (isSensitiveLogField(key)) "$key=***" else "$key=$value"
        }.orEmpty()
        debugLog(
            "API -> $endpoint${if (safeFormSummary.isNotBlank()) " [$safeFormSummary]" else ""}",
        )
        return client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            val containsSensitiveData = !token.isNullOrBlank() ||
                path.contains("login", ignoreCase = true) ||
                form.orEmpty().any { (key, _) -> isSensitiveLogField(key) }
            val responseSnippet = if (containsSensitiveData) {
                "[redacted]"
            } else {
                safeResponseForLog(text).take(500)
            }
            debugLog("API <- $path HTTP ${response.code} (${text.length} chars): $responseSnippet")
            if (!response.isSuccessful) throw IOException("CBDB HTTP ${response.code}.")
            try {
                JSONObject(text)
            } catch (_: JSONException) {
                throw IOException("CBDB vrátilo neplatnou odpověď.")
            }
        }
    }

    private fun safeResponseForLog(text: String): String =
        try {
            when (val value = JSONTokener(text).nextValue()) {
                is JSONObject -> redactJsonForLog(value).toString()
                is JSONArray -> redactJsonForLog(value).toString()
                else -> "[non-JSON response omitted]"
            }
        } catch (_: Exception) {
            "[unparseable response omitted]"
        }

    private fun redactJsonForLog(value: JSONObject): JSONObject = JSONObject().apply {
        val keys = value.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val item = value.opt(key)
            put(
                key,
                if (isSensitiveLogField(key)) "[redacted]" else redactJsonValueForLog(item),
            )
        }
    }

    private fun redactJsonForLog(value: JSONArray): JSONArray = JSONArray().apply {
        for (index in 0 until value.length()) {
            put(redactJsonValueForLog(value.opt(index)))
        }
    }

    private fun redactJsonValueForLog(value: Any?): Any? = when (value) {
        is JSONObject -> redactJsonForLog(value)
        is JSONArray -> redactJsonForLog(value)
        else -> value
    }

    private fun isSensitiveLogField(name: String): Boolean {
        val normalizedName = name.lowercase(Locale.ROOT)
        return listOf(
            "password",
            "token",
            "secret",
            "authorization",
            "cookie",
            "username",
            "nick",
            "email",
            "apikey",
            "api_key",
        ).any(normalizedName::contains)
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
        var cleaned = rawTitle
            .replace(Regex("""\.(epub|pdf|mobi|azw3)$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\([^)]*\)"""), " ")
            .replace(Regex("""\[[^\]]*]"""), " ")
            .replace(Regex("""^\s*\d+\s*[-–—.:]\s*"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (cleaned.isBlank()) return emptyList()

        val seriesNumber = Regex("""\b(?:\d{1,3}|(?:vol|volume|book|part)\s*\d+)\b""", RegexOption.IGNORE_CASE)
        cleaned = cleaned.replace(seriesNumber, " ").replace(Regex("""\s+"""), " ").trim()
        if (cleaned.isBlank()) return emptyList()

        val segments = cleaned.split(Regex("""\s*[:–—-]\s*"""))
            .map { part ->
                part.replace(seriesNumber, " ").replace(Regex("""\s+"""), " ").trim()
            }
            .filter { it.length >= 4 }
        val candidates = LinkedHashSet<String>()
        segments.maxByOrNull(String::length)?.let { candidates += it }
        candidates += segments.joinToString(" ")
        candidates += segments.filterNot { it.matches(Regex("""\d+""")) }.joinToString(" ")
        candidates += cleaned
        val withoutLeadingStopWords = candidates.firstOrNull().orEmpty().split(Regex("""\s+"""))
            .dropWhile { normalized(it) in LEADING_STOP_WORDS }
            .joinToString(" ")
            .trim()
        if (withoutLeadingStopWords.length >= 4) candidates += withoutLeadingStopWords

        return candidates.map { it.trim() }
            .filter { it.length >= 3 }
            .distinct()
            .take(MAX_SEARCH_VARIANTS)
    }

    fun normalizeAuthorForInput(rawAuthor: String): String {
        val value = rawAuthor.trim()
            .takeUnless { it.equals("Unknown Author", ignoreCase = true) }
            .orEmpty()
        if (!value.contains(',')) return value
        val parts = value.split(',').map(String::trim).filter(String::isNotBlank)
        return if (parts.size == 2) "${parts[1]} ${parts[0]}" else value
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
        private const val TAG = "BooxyRepository"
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

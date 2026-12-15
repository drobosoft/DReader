package com.drobosoft.DReader.ui.reader

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.drobosoft.DReader.data.booxy.BooxyBook
import com.drobosoft.DReader.data.booxy.BooxyBookUserState
import com.drobosoft.DReader.data.booxy.BooxyRepository
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.ui.settings.SettingHeader
import com.drobosoft.DReader.ui.settings.SettingsGroupContainer
import kotlinx.coroutines.launch
import org.jsoup.Jsoup
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BooxyBookActionsDialog(
    book: EpubBook,
    progress: BookProgress,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val repository = remember(context) { BooxyRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()

    val defaultAuthorHint = remember(book.author, repository) {
        repository.normalizeAuthorForInput(book.author)
    }
    val suggestedTitleQueries = remember(book.title, defaultAuthorHint, repository) {
        repository.buildTitleSearchQueries(book.title, defaultAuthorHint)
    }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var hasSavedAccount by remember { mutableStateOf(false) }
    var showLoginBox by remember { mutableStateOf(false) }

    var query by remember { mutableStateOf(suggestedTitleQueries.firstOrNull() ?: book.title) }
    var authorFilter by remember { mutableStateOf(defaultAuthorHint) }
    var onlyAuthorMatches by remember { mutableStateOf(true) }
    var preferOriginalTitles by remember { mutableStateOf(false) }

    var results by remember { mutableStateOf<List<BooxyBook>>(emptyList()) }
    var executedQueries by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedBook by remember { mutableStateOf<BooxyBook?>(null) }
    var userBookState by remember { mutableStateOf<BooxyBookUserState?>(null) }
    var ratingChoice by remember { mutableIntStateOf(0) }

    var busy by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun runAction(action: suspend () -> Unit) {
        if (busy) return
        scope.launch {
            busy = true
            statusMessage = null
            errorMessage = null
            try {
                action()
            } catch (failure: Exception) {
                errorMessage = failure.message ?: "Operaci CBDB se nepodařilo dokončit."
            } finally {
                busy = false
            }
        }
    }

    fun performSearch() {
        runAction {
            selectedBook = null
            userBookState = null
            val outcome = repository.searchBooksSmart(
                title = query,
                authorHint = authorFilter,
                isbn = book.identifier,
                preferOriginalTitles = preferOriginalTitles,
            )
            results = outcome.books
            executedQueries = outcome.executedQueries
            if (outcome.books.isEmpty()) {
                statusMessage = "Na CBDB nebyla nalezena žádná kniha."
            }
        }
    }

    fun selectResult(item: BooxyBook) {
        runAction {
            val detail = repository.bookDetails(item.id)
            val bookKey = book.identifier?.takeIf(String::isNotBlank) ?: book.title
            repository.saveLinkedBookId(bookKey, item.id)
            selectedBook = detail.copy(
                matchScore = item.matchScore,
                authorMatched = item.authorMatched,
                strongAuthorMatch = item.strongAuthorMatch,
                isbnMatched = item.isbnMatched,
            )
            val state = repository.fetchUserBookState(detail.id)
            userBookState = state
            ratingChoice = state.userStars
        }
    }

    LaunchedEffect(repository) {
        val saved = repository.savedUsername()
        if (saved != null) {
            username = saved
            hasSavedAccount = true
        }
        performSearch()
    }

    val authorMatchedResults = remember(results) {
        results.filter { it.authorMatched || it.isbnMatched }
    }
    val displayedResults = if (onlyAuthorMatches && authorFilter.isNotBlank() && authorMatchedResults.isNotEmpty()) {
        authorMatchedResults
    } else {
        results
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CompositionLocalProvider(LocalOverscrollFactory provides null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.88f)
                        .align(Alignment.BottomCenter)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                    color = Color.White,
                    contentColor = Color.Black,
                    border = BorderStroke(1.dp, Color.Black),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top bar unified with SettingsScreenFrame / ReaderTOC
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .height(46.dp)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = {
                                    if (selectedBook != null) {
                                        selectedBook = null
                                        statusMessage = null
                                        errorMessage = null
                                    } else {
                                        onDismiss()
                                    }
                                },
                                modifier = Modifier.size(42.dp),
                            ) {
                                Icon(
                                    imageVector = if (selectedBook != null) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Close,
                                    contentDescription = if (selectedBook != null) "Zpět na výsledky" else "Zavřít",
                                    tint = Color.Black,
                                )
                            }
                            Text(
                                text = if (selectedBook != null) "CBDB · DETAIL" else "CBDB / BOOXY",
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = Color.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .height(30.dp)
                                    .clickable { showLoginBox = !showLoginBox },
                                shape = RoundedCornerShape(4.dp),
                                color = if (showLoginBox) Color.Black else Color.White,
                                border = BorderStroke(1.dp, Color.Black),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (hasSavedAccount) username.uppercase() else "ÚČET",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = if (showLoginBox) Color.White else Color.Black,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = Color.Black, thickness = 1.dp)

                        // Collapsible login panel
                        if (showLoginBox || (!hasSavedAccount && selectedBook != null)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (hasSavedAccount) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "PŘIHLÁŠEN: $username",
                                            modifier = Modifier.weight(1f),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                runAction {
                                                    repository.signOut()
                                                    hasSavedAccount = false
                                                    username = ""
                                                    password = ""
                                                    userBookState = null
                                                    showLoginBox = false
                                                    statusMessage = "Účet CBDB byl odhlášen."
                                                }
                                            },
                                            border = BorderStroke(1.dp, Color.Black),
                                            shape = RoundedCornerShape(4.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black),
                                        ) {
                                            Text("ODHLÁSIT", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                        }
                                    }
                                } else {
                                    Text("PŘIHLÁŠENÍ K CBDB", fontWeight = FontWeight.Black, fontSize = 12.sp)
                                    OutlinedTextField(
                                        value = username,
                                        onValueChange = { username = it },
                                        label = { Text("Přezdívka CBDB") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        colors = eInkTextFieldColors(),
                                    )
                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = { password = it },
                                        label = { Text("Heslo") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        trailingIcon = {
                                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                                Icon(
                                                    if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                    contentDescription = "Zobrazit heslo",
                                                    tint = Color.Black,
                                                )
                                            }
                                        },
                                        colors = eInkTextFieldColors(),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            runAction {
                                                repository.signIn(username, password)
                                                password = ""
                                                hasSavedAccount = true
                                                showLoginBox = false
                                                statusMessage = "Přihlášení uloženo."
                                                selectedBook?.let {
                                                    val st = repository.fetchUserBookState(it.id)
                                                    userBookState = st
                                                    ratingChoice = st.userStars
                                                }
                                            }
                                        },
                                        enabled = !busy && username.isNotBlank() && password.isNotBlank(),
                                        modifier = Modifier.fillMaxWidth(),
                                        border = BorderStroke(1.dp, Color.Black),
                                        shape = RoundedCornerShape(4.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = Color.Black,
                                            contentColor = Color.White,
                                        ),
                                    ) {
                                        Text("PŘIHLÁSIT SE", fontWeight = FontWeight.Black, fontSize = 12.sp)
                                    }
                                }
                            }
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
                        }

                        // Status / Error banner
                        if (busy || statusMessage != null || errorMessage != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (busy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.Black,
                                    )
                                }
                                val msg = statusMessage
                                Text(
                                    text = when {
                                        errorMessage != null -> "CHYBA: $errorMessage"
                                        msg != null -> msg
                                        else -> "Načítám z CBDB..."
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                )
                            }
                        }

                        val detail = selectedBook
                        if (detail != null) {
                            // Book detail screen styled like BookInfoContent + SettingsGroupContainer
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                item {
                                    Text(
                                        text = detail.title.uppercase(),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 20.sp,
                                        color = Color.Black,
                                    )
                                    if (detail.originalTitle.isNotBlank() &&
                                        !detail.originalTitle.equals(detail.title, ignoreCase = true)
                                    ) {
                                        Text(
                                            text = detail.originalTitle,
                                            fontSize = 13.sp,
                                            fontStyle = FontStyle.Italic,
                                            color = Color.Black,
                                            modifier = Modifier.padding(top = 2.dp),
                                        )
                                    }
                                    if (detail.authors.isNotBlank()) {
                                        Text(
                                            text = detail.authors,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black,
                                            modifier = Modifier.padding(top = 4.dp),
                                        )
                                    }
                                }

                                item {
                                    SettingHeader("METADATA")
                                    SettingsGroupContainer {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(Modifier.fillMaxWidth()) {
                                                Box(Modifier.weight(1f)) { MetadataItem("ROK", detail.year) }
                                                Box(Modifier.weight(1f)) { MetadataItem("STRAN", detail.pages?.toString().orEmpty()) }
                                            }
                                            Row(Modifier.fillMaxWidth()) {
                                                Box(Modifier.weight(1f)) { MetadataItem("ISBN", detail.isbn) }
                                                Box(Modifier.weight(1f)) {
                                                    MetadataItem(
                                                        "HODNOCENÍ CBDB",
                                                        detail.rating?.let { "${it.roundToInt()} %" }.orEmpty(),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    SettingHeader("MOJE HODNOCENÍ")
                                    SettingsGroupContainer {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row {
                                                (1..5).forEach { stars ->
                                                    IconButton(
                                                        onClick = { ratingChoice = stars },
                                                        modifier = Modifier.size(40.dp),
                                                    ) {
                                                        Icon(
                                                            imageVector = if (ratingChoice >= stars) Icons.Default.Star else Icons.Default.StarBorder,
                                                            contentDescription = "$stars z 5",
                                                            tint = Color.Black,
                                                            modifier = Modifier.size(26.dp),
                                                        )
                                                    }
                                                }
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    runAction {
                                                        repository.rateBook(detail.id, ratingChoice)
                                                        userBookState = (userBookState ?: BooxyBookUserState())
                                                            .copy(userStars = ratingChoice)
                                                        statusMessage = "Hodnocení $ratingChoice/5 uloženo."
                                                    }
                                                },
                                                enabled = !busy && ratingChoice in 1..5,
                                                border = BorderStroke(1.dp, Color.Black),
                                                shape = RoundedCornerShape(4.dp),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = Color.Black,
                                                    contentColor = Color.White,
                                                ),
                                            ) {
                                                Text("ULOŽIT", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }

                                item {
                                    val localPercent = (progress.totalProgression * 100.0)
                                        .roundToInt()
                                        .coerceIn(0, 100)
                                    SettingHeader("POKROK VE ČTENÍ")
                                    SettingsGroupContainer {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = "Čtečka: str. ${progress.estimatedCurrentBookPage}/${progress.estimatedTotalBookPages} ($localPercent %)",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            userBookState?.let { st ->
                                                val remote = when {
                                                    st.remotePage != null && st.remoteTotalPages != null ->
                                                        "CBDB: str. ${st.remotePage}/${st.remoteTotalPages}"
                                                    st.remotePercent != null ->
                                                        "CBDB: ${st.remotePercent} %"
                                                    else -> null
                                                }
                                                if (remote != null) {
                                                    Text(text = remote, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        runAction {
                                                            repository.syncProgress(
                                                                bookId = detail.id,
                                                                percent = localPercent,
                                                                currentPage = progress.estimatedCurrentBookPage,
                                                                totalPages = progress.estimatedTotalBookPages,
                                                                finished = false,
                                                            )
                                                            userBookState = repository.fetchUserBookState(detail.id)
                                                            statusMessage = "Uloženo do Právě čtu ($localPercent %)."
                                                        }
                                                    },
                                                    enabled = !busy,
                                                    modifier = Modifier.weight(1f),
                                                    border = BorderStroke(1.dp, Color.Black),
                                                    shape = RoundedCornerShape(4.dp),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        containerColor = Color.White,
                                                        contentColor = Color.Black,
                                                    ),
                                                ) {
                                                    Text("PRÁVĚ ČTU", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        runAction {
                                                            repository.syncProgress(
                                                                bookId = detail.id,
                                                                percent = 100,
                                                                currentPage = null,
                                                                totalPages = null,
                                                                finished = true,
                                                            )
                                                            userBookState = repository.fetchUserBookState(detail.id)
                                                            statusMessage = "Kniha označena jako přečtená."
                                                        }
                                                    },
                                                    enabled = !busy,
                                                    modifier = Modifier.weight(1f),
                                                    border = BorderStroke(1.dp, Color.Black),
                                                    shape = RoundedCornerShape(4.dp),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        containerColor = Color.Black,
                                                        contentColor = Color.White,
                                                    ),
                                                ) {
                                                    Text("PŘEČTENO", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }

                                if (detail.description.isNotBlank()) {
                                    item {
                                        val cleanDesc = remember(detail.description) {
                                            Jsoup.parse(detail.description).text()
                                        }
                                        SettingHeader("ANOTACE")
                                        Text(
                                            text = cleanDesc,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = Color.Black,
                                        )
                                    }
                                }

                                item { Spacer(Modifier.height(16.dp)) }
                            }
                        } else {
                            // Compact search header + dense e-ink list matching ReaderTOC
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    OutlinedTextField(
                                        value = query,
                                        onValueChange = { query = it },
                                        label = { Text("Název knihy") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        colors = eInkTextFieldColors(),
                                    )
                                    IconButton(
                                        onClick = { performSearch() },
                                        enabled = !busy && query.isNotBlank(),
                                        modifier = Modifier
                                            .size(52.dp)
                                            .border(1.dp, Color.Black, RoundedCornerShape(4.dp)),
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = "Hledat", tint = Color.Black)
                                    }
                                }

                                if (suggestedTitleQueries.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        suggestedTitleQueries.forEach { suggestion ->
                                            Surface(
                                                modifier = Modifier.clickable(enabled = !busy) {
                                                    query = suggestion
                                                    performSearch()
                                                },
                                                shape = RoundedCornerShape(16.dp),
                                                color = if (query == suggestion) Color.Black else Color.White,
                                                border = BorderStroke(1.dp, Color.Black),
                                            ) {
                                                Text(
                                                    text = suggestion,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    color = if (query == suggestion) Color.White else Color.Black,
                                                    fontSize = 11.sp,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedTextField(
                                        value = authorFilter,
                                        onValueChange = { authorFilter = it },
                                        label = { Text("Autor (pro řazení / filtr)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        colors = eInkTextFieldColors(),
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(
                                            checked = onlyAuthorMatches,
                                            onCheckedChange = { onlyAuthorMatches = it },
                                            enabled = authorFilter.isNotBlank(),
                                        )
                                        Text(
                                            "Pouze shoda autora",
                                            modifier = Modifier.clickable(enabled = authorFilter.isNotBlank()) {
                                                onlyAuthorMatches = !onlyAuthorMatches
                                            },
                                            fontSize = 12.sp,
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(
                                            checked = preferOriginalTitles,
                                            onCheckedChange = {
                                                preferOriginalTitles = it
                                                performSearch()
                                            },
                                            enabled = !busy,
                                        )
                                        Text(
                                            "Originální názvy",
                                            modifier = Modifier.clickable(enabled = !busy) {
                                                preferOriginalTitles = !preferOriginalTitles
                                                performSearch()
                                            },
                                            fontSize = 12.sp,
                                        )
                                    }
                                }

                                if (onlyAuthorMatches && authorFilter.isNotBlank() && authorMatchedResults.isEmpty() && results.isNotEmpty()) {
                                    Text(
                                        text = "Shoda autora nenalezena; zobrazuji všechny výsledky.",
                                        fontSize = 11.sp,
                                        fontStyle = FontStyle.Italic,
                                    )
                                }

                                if (results.isNotEmpty() || executedQueries.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "NALEZENO: ${displayedResults.size} / ${results.size}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                        )
                                        if (executedQueries.size > 1) {
                                            Text(
                                                text = executedQueries.last(),
                                                fontSize = 11.sp,
                                                fontStyle = FontStyle.Italic,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = Color.Black, thickness = 1.dp)

                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                items(displayedResults, key = { it.id }) { item ->
                                    BooxyResultRow(
                                        item = item,
                                        enabled = !busy,
                                        onClick = { selectResult(item) },
                                    )
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }

                                if (!busy) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    val searchUrl = "https://www.cbdb.cz/vyhledavani?text=${Uri.encode(query.trim())}"
                                                    runCatching {
                                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl)))
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                border = BorderStroke(1.dp, Color.Black),
                                                shape = RoundedCornerShape(4.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black),
                                            ) {
                                                Icon(
                                                    Icons.Default.OpenInBrowser,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text("OTEVŘÍT HLEDÁNÍ NA CBDB.CZ", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BooxyResultRow(
    item: BooxyBook,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val isTopMatch = item.isbnMatched || item.strongAuthorMatch
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isTopMatch) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .background(Color.Black),
            )
            Spacer(Modifier.width(8.dp))
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = item.title,
                    modifier = Modifier.weight(1f),
                    fontWeight = if (isTopMatch) FontWeight.Black else FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.isbnMatched || item.authorMatched) {
                    Text(
                        text = when {
                            item.isbnMatched -> "ISBN"
                            item.strongAuthorMatch -> "SHODA"
                            else -> "AUTOR"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.Black, RoundedCornerShape(2.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }

            if (item.originalTitle.isNotBlank() &&
                !item.originalTitle.equals(item.title, ignoreCase = true)
            ) {
                Text(
                    text = item.originalTitle,
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val subLine = listOfNotNull(
                item.authors.takeIf { it.isNotBlank() },
                item.year.takeIf { it.isNotBlank() },
                item.pages?.let { "$it s." },
            ).joinToString(" · ")
            if (subLine.isNotBlank()) {
                Text(
                    text = subLine,
                    fontSize = 12.sp,
                    fontWeight = if (item.authorMatched) FontWeight.Bold else FontWeight.Normal,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun eInkTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color.Black,
    unfocusedBorderColor = Color.Black,
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    focusedLabelColor = Color.Black,
    unfocusedLabelColor = Color.Black,
    cursorColor = Color.Black,
)

package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.io.File
import android.view.View
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.pdf.PdfBook
import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.*
import java.util.Locale
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import androidx.lifecycle.Lifecycle
import com.drobosoft.DReader.data.booxy.BooxyBook
import com.drobosoft.DReader.data.booxy.BooxyBookUserState
import com.drobosoft.DReader.data.booxy.BooxyRepository
import kotlin.math.roundToInt

@Composable
private fun EditableBookTitle(
    title: String,
    onSaveTitle: suspend (String) -> Result<Unit>,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var isEditing by remember { mutableStateOf(false) }
    var titleDraft by remember(title) { mutableStateOf(title) }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    if (isEditing) {
        Column(modifier = modifier) {
            OutlinedTextField(
                value = titleDraft,
                onValueChange = {
                    titleDraft = it
                    saveError = null
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black),
                label = { Text("Book title") },
                singleLine = true,
                enabled = !isSaving,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Black,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    cursorColor = Color.Black,
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = {
                        titleDraft = title
                        saveError = null
                        isEditing = false
                    },
                    enabled = !isSaving,
                ) {
                    Text("CANCEL", color = Color.Black)
                }
                Button(
                    onClick = {
                        val normalizedTitle = titleDraft.trim()
                        isSaving = true
                        saveError = null
                        scope.launch {
                            val result = onSaveTitle(normalizedTitle)
                            result.onSuccess {
                                titleDraft = normalizedTitle
                                isEditing = false
                            }.onFailure { error ->
                                saveError = error.message ?: "Unable to save title."
                            }
                            isSaving = false
                        }
                    },
                    enabled = titleDraft.isNotBlank() && !isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(if (isSaving) "SAVING..." else "SAVE")
                }
            }
            saveError?.let { error ->
                Text(
                    text = error,
                    color = Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title.uppercase(),
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 20.sp,
                color = Color.Black,
            )
            IconButton(
                onClick = {
                    titleDraft = title
                    saveError = null
                    isEditing = true
                },
                modifier = Modifier.size(36.dp),
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit title", tint = Color.Black)
            }
        }
    }
}

@Composable
private fun BooxyBookStatusCard(
    book: EpubBook,
    progress: BookProgress,
    refreshKey: Int,
    onOpenFullDialog: () -> Unit,
) {
    val context = LocalContext.current
    val repository = remember(context) { BooxyRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val bookKey = remember(book.identifier, book.title) {
        book.identifier?.ifBlank { null } ?: book.title
    }

    var isSignedIn by remember { mutableStateOf(false) }
    var linkedBook by remember(bookKey) { mutableStateOf<BooxyBook?>(null) }
    var userState by remember(bookKey) { mutableStateOf<BooxyBookUserState?>(null) }
    var loading by remember(bookKey) { mutableStateOf(false) }
    var actionBusy by remember(bookKey) { mutableStateOf(false) }
    var statusNote by remember(bookKey) { mutableStateOf<String?>(null) }

    LaunchedEffect(bookKey, refreshKey) {
        isSignedIn = repository.savedUsername() != null
        val savedId = repository.getLinkedBookId(bookKey)
        if (savedId == null) {
            linkedBook = null
            userState = null
            loading = false
            statusNote = null
            return@LaunchedEffect
        }

        loading = true
        linkedBook = null
        userState = null
        statusNote = null
        try {
            val details = repository.bookDetails(savedId)
            val state = if (isSignedIn) {
                repository.fetchUserBookState(savedId)
            } else {
                BooxyBookUserState()
            }
            linkedBook = details
            userState = state
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            statusNote = error.message ?: "Nepodařilo se načíst stav CBDB."
        } finally {
            loading = false
        }
    }

    val currentLinkedBook = linkedBook
    val currentUserState = userState
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Black, RoundedCornerShape(6.dp))
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "CBDB / BOOXY",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = Color.Black,
            )
            Text(
                text = if (currentLinkedBook != null) "SPÁROVÁNO" else "NESPÁROVÁNO",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        when {
            loading -> {
                Text("Načítám stav na CBDB…", fontSize = 13.sp, color = Color.Black)
            }
            currentLinkedBook != null && currentUserState != null -> {
                val linked = currentLinkedBook
                val state = currentUserState
                Text(
                    text = linked.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                val statusLabel = when {
                    state.inReadList -> "Stav: PŘEČTENO"
                    state.inReadingList -> {
                        val progressText = state.remotePercent?.let { " ($it %)" }
                            ?: state.remotePage?.let { page ->
                                " (str. $page/${state.remoteTotalPages ?: "?"})"
                            }
                            ?: ""
                        "Stav: PRÁVĚ ČTU$progressText"
                    }
                    else -> "Stav: Zatím nepřidáno do knihovny"
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = statusLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                )

                if (state.userStars > 0) {
                    val starsText = "★".repeat(state.userStars) + "☆".repeat(5 - state.userStars)
                    Text(
                        text = "Moje hodnocení: $starsText (${state.userStars}/5)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                    )
                }

                statusNote?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = it,
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color.Black,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isSignedIn && !state.isInAnyList) {
                        OutlinedButton(
                            enabled = !actionBusy,
                            onClick = {
                                scope.launch {
                                    actionBusy = true
                                    statusNote = null
                                    try {
                                        val percent = (progress.totalProgression * 100.0)
                                            .roundToInt()
                                            .coerceIn(0, 100)
                                        repository.syncProgress(
                                            bookId = linked.id,
                                            percent = percent,
                                            currentPage = progress.estimatedCurrentBookPage,
                                            totalPages = progress.estimatedTotalBookPages,
                                            finished = false,
                                        )
                                        userState = repository.fetchUserBookState(linked.id)
                                        statusNote = "Přidáno do „Právě čtu“."
                                    } catch (error: CancellationException) {
                                        throw error
                                    } catch (error: Exception) {
                                        statusNote = error.message ?: "Přidání selhalo."
                                    } finally {
                                        actionBusy = false
                                    }
                                }
                            },
                            border = BorderStroke(1.dp, Color.Black),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                "PŘIDAT DO ČTENÍ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenFullDialog,
                        border = BorderStroke(1.dp, Color.Black),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            "HODNOTIT / UPRAVIT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black,
                        )
                    }
                }
            }
            else -> {
                Text(
                    text = "Kniha zatím není spárovaná s CBDB.",
                    fontSize = 13.sp,
                    color = Color.Black,
                )
                statusNote?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(it, fontSize = 12.sp, fontStyle = FontStyle.Italic, color = Color.Black)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenFullDialog,
                    border = BorderStroke(1.dp, Color.Black),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "VYHLEDAT A PŘIDAT NA CBDB",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black,
                    )
                }
            }
        }
    }
}

@Composable
fun BookInfoContent(
    book: EpubBook,
    progress: BookProgress,
    listState: LazyListState? = null,
    onSaveBookTitle: suspend (String) -> Result<Unit>,
) {
    val activeListState = listState ?: rememberLazyListState()
    var isBooxyDialogOpen by remember { mutableStateOf(false) }
    var booxyStatusRefresh by remember(book.identifier, book.title) { mutableIntStateOf(0) }
    LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Cover
                val coverFile = book.coverPath?.let { File(book.extractedRoot, it) }
                if (coverFile?.exists() == true) {
                    AsyncImage(
                        model = coverFile,
                        contentDescription = "Cover",
                        modifier = Modifier
                            .width(100.dp)
                            .height(150.dp)
                            .border(1.dp, Color.Black),
                        contentScale = ContentScale.FillBounds
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(150.dp)
                            .background(Color.White)
                            .border(1.dp, Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("NO COVER", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.Black)
                    }

                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ) {
                    EditableBookTitle(book.title, onSaveBookTitle, Modifier.fillMaxWidth())
                    Text(
                        text = book.author,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { isBooxyDialogOpen = true },
                        border = BorderStroke(1.5.dp, Color.Black),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("CBDB / BOOXY", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            BooxyBookStatusCard(
                book = book,
                progress = progress,
                refreshKey = booxyStatusRefresh,
                onOpenFullDialog = { isBooxyDialogOpen = true },
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Metadata Section
            InfoSectionHeader("METADATA")

            Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f)) { MetadataItem("PUBLISHER", book.publisher) }
                    Box(Modifier.weight(1f)) { MetadataItem("PUBLISHED", book.date) }
                }

                val lastModified = book.archiveFile?.lastModified() ?: 0L
                val df = SimpleDateFormat("MMMM d, yyyy", Locale.US)
                val updatedStr = if (lastModified > 0) df.format(Date(lastModified)) else "UNKNOWN"

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("UPDATED", updatedStr) }
                    Box(Modifier.weight(1f)) { MetadataItem("ADDED", updatedStr) }
                }

                val languageName = try {
                    if (book.language.isNotBlank()) {
                        Locale(book.language).getDisplayLanguage(Locale.US).uppercase()
                    } else "UNKNOWN"
                } catch (e: Exception) {
                    book.language.uppercase()
                }

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("LANGUAGE", languageName) }
                    Box(Modifier.weight(1f)) { MetadataItem("FORMAT", "EPUB") }
                }

                val fileSize = book.archiveFile?.length()?.let {
                    if (it > 1024 * 1024) "${it / (1024 * 1024)} MB"
                    else "${it / 1024} KB"
                } ?: "UNKNOWN"

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("FILE SIZE", fileSize) }
                    Box(Modifier.weight(1f)) { MetadataItem("PAGES", progress.estimatedTotalBookPages.toString()) }
                }

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("IDENTIFIER", book.identifier ?: "UNKNOWN") }
                    Box(Modifier.weight(1f)) { MetadataItem("SUBJECTS", if (book.tags.isEmpty()) "UNKNOWN" else book.tags.take(3).joinToString(", ").uppercase()) }
                }

                if (book.tags.size > 3) {
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        Box(Modifier.weight(1f)) { MetadataItem("TAGS", book.tags.drop(3).joinToString(", ").uppercase()) }
                    }
                } else if (book.tags.isEmpty()) {
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                         Box(Modifier.weight(1f)) { MetadataItem("TAGS", "UNKNOWN") }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!book.series.isNullOrBlank()) {
                InfoSectionHeader("SERIES")
                Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("SERIES", book.series.uppercase()) }
                    Box(Modifier.weight(1f)) { MetadataItem("INDEX", book.seriesIndex ?: "") }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            InfoSectionHeader("DESCRIPTION")
            Spacer(modifier = Modifier.height(8.dp))
            if (book.description.isNotBlank()) {
                val cleanDesc = Jsoup.parse(book.description).text()
                Text(
                    text = cleanDesc,
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Start,
                    lineHeight = 18.sp
                )
            } else {
                Text("NO DESCRIPTION AVAILABLE", fontSize = 13.sp, color = Color.Black, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
    if (isBooxyDialogOpen) {
        BooxyBookActionsDialog(
            book = book,
            progress = progress,
            onDismiss = {
                isBooxyDialogOpen = false
                booxyStatusRefresh++
            },
        )
    }
}

@Composable
internal fun PdfInfoContent(
    book: PdfBook,
    listState: LazyListState,
    onSaveBookTitle: suspend (String) -> Result<Unit>,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(150.dp)
                        .background(Color.White)
                        .border(1.dp, Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PictureAsPdf,
                        contentDescription = "PDF",
                        modifier = Modifier.size(48.dp),
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    EditableBookTitle(book.title, onSaveBookTitle, Modifier.fillMaxWidth())
                    Text(
                        text = "PDF DOCUMENT",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            InfoSectionHeader("DOCUMENT")
            Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f)) { MetadataItem("FORMAT", "PDF") }
                    Box(Modifier.weight(1f)) { MetadataItem("PAGES", book.totalPages.toString()) }
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun InfoSectionHeader(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            color = Color.Black
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowUp,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun MetadataItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = label,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            color = Color.Black
        )
        Text(
            text = value.ifBlank { "UNKNOWN" },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

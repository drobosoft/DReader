package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.io.File
import android.view.View
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.pdf.PdfBook
import com.drobosoft.DReader.reader.pdf.PdfOutlineEntry
import com.drobosoft.DReader.reader.epub.EpubChapter
import java.util.*
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle

@Composable
fun ReaderTOC(
    book: EpubBook? = null,
    chapters: List<EpubChapter> = emptyList(),
    pdfBook: PdfBook? = null,
    pdfOutlines: List<PdfOutlineEntry> = emptyList(),
    currentChapterIndex: Int,
    progress: BookProgress,
    bookmarks: List<Bookmark>,
    getEstimatedPage: (Bookmark) -> Int = { it.estimatedPage },
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onBookmarkClicked: (Bookmark) -> Unit,
    onDeleteBookmark: (Bookmark) -> Unit,
    searchQuery: String,
    searchResults: List<BookSearchResult>,
    isSearching: Boolean,
    onSearchQueryChanged: (String) -> Unit,
    onSearchResultClicked: (BookSearchResult) -> Unit,
    onChapterSelected: (Int) -> Unit,
    onPdfPageSelected: (Int) -> Unit = {},
    onSaveBookTitle: suspend (String) -> Result<Unit>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState? = null
) {
    val isPdf = pdfBook != null
    val activeListState = listState ?: rememberLazyListState()
    var showingBookInfo by remember { mutableStateOf(false) }
    var showingSearch by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: TOC, 1: Bookmarks
    var bookmarkWithDeleteIcon by remember { mutableStateOf<Bookmark?>(null) }

    val namedChapters = remember(chapters) {
        chapters.mapIndexed { index, chapter -> index to chapter }
            .filter { it.second.hasExplicitTitle || it.first == 0 }
    }

    val highlightedOriginalIndex = remember(currentChapterIndex, namedChapters) {
        namedChapters.lastOrNull { it.first <= currentChapterIndex }?.first ?: 0
    }

    val highlightedPdfOutlineIndex = remember(currentChapterIndex, pdfOutlines) {
        pdfOutlines.indexOfLast { entry ->
            entry.targetPageIndex?.let { it <= currentChapterIndex } == true
        }.takeIf { it >= 0 }
            ?: pdfOutlines.indexOfFirst { it.targetPageIndex != null }.takeIf { it >= 0 }
            ?: pdfOutlines.indices.firstOrNull()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose)
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.9f)
                .align(Alignment.CenterStart)
                .clickable(enabled = false) {},
            color = Color.White,
            contentColor = Color.Black,
            border = BorderStroke(1.dp, Color.Black)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showingBookInfo || showingSearch) {
                        IconButton(onClick = { showingBookInfo = false; showingSearch = false }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                        }
                        Text(
                            text = if (showingBookInfo) "BOOK DETAILS" else "SEARCH",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = Color.Black
                        )
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black, modifier = Modifier.border(1.5.dp, Color.Black, CircleShape).padding(2.dp).size(16.dp))
                        }
                    } else {
                        val coverFile = book?.coverPath?.let { File(book.extractedRoot, it) }
                        if (coverFile?.exists() == true) {
                            AsyncImage(
                                model = coverFile,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp, 60.dp).border(1.dp, Color.Black),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                Modifier.size(40.dp, 60.dp).background(Color.LightGray).border(1.dp, Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color.Black)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = (book?.title ?: pdfBook?.title.orEmpty()).uppercase(),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = Color.Black
                            )
                            Text(
                                text = book?.author ?: "PDF DOCUMENT",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row {
                            if (!isPdf) {
                                IconButton(onClick = { showingSearch = true }) {
                                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Black)
                                }
                            }
                            IconButton(onClick = { showingBookInfo = true }) {
                                Icon(Icons.Default.Info, contentDescription = "Book Info", tint = Color.Black)
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color.Black, thickness = 1.dp)

                Box(modifier = Modifier.weight(1f)) {
                    if (showingBookInfo) {
                        if (book != null) {
                            BookInfoContent(book, progress, activeListState, onSaveBookTitle)
                        } else {
                            pdfBook?.let { PdfInfoContent(it, activeListState, onSaveBookTitle) }
                        }
                    } else if (showingSearch) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChanged,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                placeholder = { Text("Search in book...") },
                                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Black) },
                                trailingIcon = {
                                    if (isSearching) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = Color.Black)
                                    } else if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { onSearchQueryChanged("") }) {
                                            Icon(Icons.Default.Clear, null, tint = Color.Black)
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Black,
                                    unfocusedBorderColor = Color.Black,
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black,
                                    cursorColor = Color.Black
                                )
                            )

                            if (searchResults.isEmpty() && searchQuery.length >= 2 && !isSearching) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No results found", fontWeight = FontWeight.Bold)
                                }
                            }

                            LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(searchResults) { _, result ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSearchResultClicked(result) }
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = result.chapterTitle.uppercase(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.Black
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Context with highlighting
                                        val context = result.context
                                        val match = result.queryMatch
                                        val matchIndex = context.indexOf(match, ignoreCase = true)

                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = buildAnnotatedString {
                                                    if (matchIndex != -1) {
                                                        append(context.substring(0, matchIndex))
                                                        withStyle(style = SpanStyle(fontWeight = FontWeight.Black, background = Color.Black, color = Color.White)) {
                                                            append(context.substring(matchIndex, matchIndex + match.length))
                                                        }
                                                        append(context.substring(matchIndex + match.length))
                                                    } else {
                                                        append(context)
                                                    }
                                                },
                                                fontSize = 14.sp,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                                color = Color.Black
                                            )

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Text(
                                                text = "p. ${result.estimatedPage}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else if (activeTab == 0 && !isPdf) {
                        LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                            itemsIndexed(namedChapters) { _, (originalIndex, chapter) ->
                                val isCurrent = originalIndex == highlightedOriginalIndex
                                val startPage = if (progress.estimatedTotalBookPages > 1) {
                                    (progress.chapterMarkers.getOrNull(originalIndex) ?: 0f) * (progress.estimatedTotalBookPages - 1)
                                } else 0f
                                val displayPage = startPage.roundToInt() + 1

                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onChapterSelected(originalIndex) }
                                            .padding(
                                                start = (16 + chapter.depth.coerceAtMost(4) * 14).dp,
                                                end = 16.dp,
                                                top = 14.dp,
                                                bottom = 14.dp,
                                            ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = chapter.title,
                                            modifier = Modifier.weight(1f),
                                            fontSize = 15.sp,
                                            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Text("$displayPage", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }

                                    if (isCurrent) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black)
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Default.MenuBook, null, Modifier.size(18.dp), tint = Color.White)
                                            Spacer(Modifier.width(12.dp))
                                            Text("CURRENT POSITION", fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), color = Color.White)
                                            Text("${progress.estimatedCurrentBookPage}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else if (activeTab == 0 && isPdf && pdfOutlines.isNotEmpty()) {
                        LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                            itemsIndexed(pdfOutlines) { index, entry ->
                                val pageNumber = entry.targetPageIndex?.plus(1)
                                val isCurrent = index == highlightedPdfOutlineIndex
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = pageNumber != null) {
                                                pageNumber?.let { onPdfPageSelected(it) }
                                            }
                                            .padding(
                                                start = (16 + entry.level.coerceAtMost(5) * 16).dp,
                                                end = 16.dp,
                                                top = 14.dp,
                                                bottom = 14.dp
                                            ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = entry.title,
                                            modifier = Modifier.weight(1f),
                                            fontSize = 15.sp,
                                            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        pageNumber?.let {
                                            Text("$it", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        }
                                    }
                                    if (isCurrent) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black)
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Default.MenuBook, null, Modifier.size(18.dp), tint = Color.White)
                                            Spacer(Modifier.width(12.dp))
                                            Text("CURRENT POSITION", fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), color = Color.White)
                                            Text("${currentChapterIndex + 1}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else if (activeTab == 0) {
                        LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                            items(pdfBook?.totalPages?.coerceAtLeast(0) ?: 0) { pageIndex ->
                                val pageNumber = pageIndex + 1
                                val isCurrent = pageIndex == currentChapterIndex
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onPdfPageSelected(pageNumber) }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Page $pageNumber",
                                            modifier = Modifier.weight(1f),
                                            fontSize = 15.sp,
                                            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Text("$pageNumber", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }
                                    if (isCurrent) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black)
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Default.MenuBook, null, Modifier.size(18.dp), tint = Color.White)
                                            Spacer(Modifier.width(12.dp))
                                            Text("CURRENT POSITION", fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), color = Color.White)
                                            Text("$pageNumber", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else {
                        // Bookmarks Tab
                        if (bookmarks.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("NO BOOKMARKS YET", fontWeight = FontWeight.Black, color = Color.Black)
                            }
                        } else {
                            LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(bookmarks) { _, bookmark ->
                                    val isShowingDelete = bookmarkWithDeleteIcon == bookmark
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .pointerInput(bookmark) {
                                                detectTapGestures(
                                                    onTap = { onBookmarkClicked(bookmark) },
                                                    onLongPress = { bookmarkWithDeleteIcon = bookmark }
                                                )
                                            }
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = bookmark.chapterTitle.uppercase(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.Black,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (bookmark.snippet.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "\"${bookmark.snippet}\"",
                                                    fontSize = 12.sp,
                                                    fontStyle = FontStyle.Italic,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color.Black,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        val dynamicPage = getEstimatedPage(bookmark)
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "p. $dynamicPage",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.Black
                                            )
                                            Text(
                                                text = "${(bookmark.scrollFraction * 100).roundToInt()}%",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }

                                        if (isShowingDelete) {
                                            Spacer(Modifier.width(16.dp))
                                            IconButton(
                                                onClick = {
                                                    onDeleteBookmark(bookmark)
                                                    bookmarkWithDeleteIcon = null
                                                },
                                                modifier = Modifier.size(32.dp).border(1.dp, Color.Black, CircleShape)
                                            ) {
                                                Icon(Icons.Default.Delete, "Delete", tint = Color.Black, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    }
                }

                // Bottom Tab Bar
                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { activeTab = 0; showingBookInfo = false; showingSearch = false; bookmarkWithDeleteIcon = null },
                        modifier = Modifier.weight(2f).fillMaxHeight()
                            .drawWithContent {
                                drawContent()
                                if (activeTab == 0) {
                                    drawLine(Color.Black, Offset(0f, size.height), Offset(size.width, size.height), 4.dp.toPx())
                                }
                            }
                    ) {
                        Icon(Icons.AutoMirrored.Default.List, "Contents", tint = Color.Black)
                    }
                    IconButton(
                        onClick = { activeTab = 1; showingBookInfo = false; showingSearch = false; bookmarkWithDeleteIcon = null },
                        modifier = Modifier.weight(2f).fillMaxHeight()
                            .drawWithContent {
                                drawContent()
                                if (activeTab == 1) {
                                    drawLine(Color.Black, Offset(0f, size.height), Offset(size.width, size.height), 4.dp.toPx())
                                }
                            }
                    ) {
                        Icon(Icons.Default.Bookmark, "Bookmarks", tint = Color.Black)
                    }

                    // Vertical Divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .padding(vertical = 12.dp)
                            .background(Color.Black.copy(alpha = 0.3f))
                    )

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.BookmarkAdd else Icons.Outlined.BookmarkAdd,
                            contentDescription = "Toggle Bookmark",
                            tint = Color.Black
                        )
                    }
                }
            }
        }
    }
}

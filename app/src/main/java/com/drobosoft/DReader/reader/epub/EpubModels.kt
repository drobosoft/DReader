package com.drobosoft.DReader.reader.epub

import java.io.File

data class EpubTarget(
    val entryPath: String?,
    val fragment: String?,
    val externalUri: String? = null,
)

data class EpubTocEntry(
    val label: String,
    val target: EpubTarget?,
    val children: List<EpubTocEntry> = emptyList(),
)

data class EpubManifestItem(
    val id: String,
    val entryPath: String,
    val mediaType: String,
    val properties: Set<String>,
)

data class EpubSpineItem(
    val id: String,
    val entryPath: String,
    val mediaType: String,
    val linear: Boolean,
    val fixedLayout: Boolean,
)

data class EpubChapterSegment(
    val segmentIndex: Int,
    val spineIndex: Int,
    val archivePath: String,
    val mediaType: String,
    val fixedLayout: Boolean,
    val startFragment: String? = null,
    val endFragment: String? = null,
    val charCount: Int = 0,
)

data class EpubAsset(
    val entryPath: String,
    val mediaType: String,
    val bytes: ByteArray,
)

data class EpubBook(
    val title: String,
    val author: String = "Unknown Author",
    val description: String = "",
    val publisher: String = "",
    val language: String = "",
    val date: String = "",
    val extractedRoot: File,
    val chapters: List<EpubChapter>,
    val archiveFile: File? = null,
    val coverPath: String? = null,
    val tags: List<String> = emptyList(),
    val series: String? = null,
    val seriesIndex: String? = null,
    val identifier: String? = null,
    val bookId: String = "",
    val toc: List<EpubTocEntry> = emptyList(),
    val pageProgressionDirection: String = "default",
    val fixedLayout: Boolean = false,
) {
    internal var archive: EpubArchive? = null
}

data class EpubChapter(
    val title: String,
    val file: File,
    val archivePath: String = "",
    val charCount: Int = 0,
    val hasExplicitTitle: Boolean = false,
    val chapterIndex: Int = 0,
    val depth: Int = 0,
    val fragment: String? = null,
    val segments: List<EpubChapterSegment> = emptyList(),
)

data class RenderedChapter(
    val title: String,
    val baseUrl: String,
    val html: String,
    val chapterIndex: Int = 0,
    val segmentIndex: Int = 0,
    val archivePath: String = "",
    val mediaType: String = "text/html",
    val fixedLayout: Boolean = false,
    val startFragment: String? = null,
    val endFragment: String? = null,
)

data class ChapterPageInfo(
    val currentPage: Int,
    val totalPages: Int,
)

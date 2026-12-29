package com.chronicle.demo.model

data class BlogPost(
    val id: String,
    val title: String,
    val htmlContent: String,
    val snippet: String,
    val author: String,
    val publishedIso: String,
    val updatedIso: String,
    val publishedDisplay: String,
    val monthYearDisplay: String,
    val labels: List<String>,
    val thumbnailUrl: String?,
    val permalink: String,
    val readTimeMinutes: Int,
    val commentCount: Int = 0
) {
    val isFeatured: Boolean
        get() = labels.any { it.equals("FP", ignoreCase = true) }
}

data class BlogPage(
    val id: String,
    val title: String,
    val htmlContent: String,
    val updatedIso: String,
    val updatedDisplay: String,
    val permalink: String
)

data class SocialLink(
    val name: String,
    val url: String
)

data class SiteMetadata(
    val kicker: String = "THE DAILY CHRONICLE & JOURNAL",
    val welcomeTitle: String = "",
    val welcomeBody: String = "",
    val editorialNoteTitle: String = "EDITORIAL NOTE",
    val editorialNoteBody: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val authorProfileUrl: String? = null,
    val customCategoryThumbs: Map<String, String> = emptyMap(),
    val socialLinks: List<SocialLink> = emptyList()
)

data class BlogFeedSnapshot(
    val blogTitle: String,
    val blogSubtitle: String,
    val posts: List<BlogPost>,
    val pages: List<BlogPage>,
    val siteMetadata: SiteMetadata = SiteMetadata(),
    val syncedAtMillis: Long
)

data class CategoryCardItem(
    val name: String,
    val count: Int,
    val thumbnailUrl: String?
)

data class ArchiveGroup(
    val monthYear: String,
    val count: Int,
    val posts: List<BlogPost>
)

sealed interface ContentBlock {
    data class Paragraph(val html: String, val isFirstBodyParagraph: Boolean = false) : ContentBlock
    data class Heading(val level: Int, val text: String) : ContentBlock
    data class BlockQuote(val html: String) : ContentBlock
    data class BulletList(val items: List<String>, val ordered: Boolean = false) : ContentBlock
    data class ImageBlock(val url: String, val caption: String? = null) : ContentBlock
    data class CodeBlock(val code: String) : ContentBlock
    data object Divider : ContentBlock
}

enum class ReaderFontSize(val label: String, val bodySp: Float, val lineHeightSp: Float) {
    SMALL("Small", 16.5f, 25f),
    MEDIUM("Medium", 18.5f, 28.5f),
    LARGE("Large", 21f, 32f)
}

enum class SortOrder(val label: String) {
    NEWEST("Newest"),
    POPULARITY("Popularity")
}

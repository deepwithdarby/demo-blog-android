package com.chronicle.demo.data

import android.content.Context
import com.chronicle.demo.model.BlogFeedSnapshot
import com.chronicle.demo.model.BlogPage
import com.chronicle.demo.model.BlogPost
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class BloggerFeedRepository(
    context: Context,
    private val blogBaseUrl: String = BLOG_BASE_URL
) {
    private val cacheDir = File(context.filesDir, "blogger_cache").apply { mkdirs() }
    private val postsCacheFile = File(cacheDir, "posts.json")
    private val pagesCacheFile = File(cacheDir, "pages.json")
    private val metaCacheFile = File(cacheDir, "meta.json")

    fun loadCachedSnapshot(): BlogFeedSnapshot? {
        if (!postsCacheFile.exists()) return null
        return runCatching {
            val postsJson = postsCacheFile.readText()
            val pagesJson = if (pagesCacheFile.exists()) pagesCacheFile.readText() else null
            val syncedAt = if (metaCacheFile.exists()) {
                JSONObject(metaCacheFile.readText()).optLong("syncedAt", 0L)
            } else 0L
            parseSnapshot(postsJson, pagesJson, syncedAt)
        }.getOrNull()
    }

    suspend fun fetchFreshSnapshot(): Result<BlogFeedSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val postsUrl = "$blogBaseUrl/feeds/posts/default?alt=json&max-results=100"
            val pagesUrl = "$blogBaseUrl/feeds/pages/default?alt=json&max-results=50"

            val postsRaw = httpGet(postsUrl)
            val pagesRaw = runCatching { httpGet(pagesUrl) }.getOrNull()
            val now = System.currentTimeMillis()

            // Persist for instant offline startup
            postsCacheFile.writeText(postsRaw)
            if (pagesRaw != null) pagesCacheFile.writeText(pagesRaw)
            metaCacheFile.writeText(JSONObject().put("syncedAt", now).toString())

            parseSnapshot(postsRaw, pagesRaw, now)
        }
    }

    private fun parseSnapshot(
        postsRaw: String,
        pagesRaw: String?,
        syncedAtMillis: Long
    ): BlogFeedSnapshot {
        val postsRoot = JSONObject(postsRaw).getJSONObject("feed")
        val blogTitle = postsRoot.optJSONObject("title")?.optString("\$t")?.trim()
            ?.takeIf { it.isNotEmpty() } ?: "Demo"
        val blogSubtitle = postsRoot.optJSONObject("subtitle")?.optString("\$t")?.trim().orEmpty()

        val posts = mutableListOf<BlogPost>()
        val postEntries = postsRoot.optJSONArray("entry")
        if (postEntries != null) {
            for (i in 0 until postEntries.length()) {
                val entry = postEntries.getJSONObject(i)
                val id = entry.optJSONObject("id")?.optString("\$t") ?: continue
                val title = entry.optJSONObject("title")?.optString("\$t")?.trim() ?: "Untitled"
                val htmlContent = entry.optJSONObject("content")?.optString("\$t")
                    ?: entry.optJSONObject("summary")?.optString("\$t")
                    ?: ""
                val publishedIso = entry.optJSONObject("published")?.optString("\$t").orEmpty()
                val updatedIso = entry.optJSONObject("updated")?.optString("\$t").orEmpty()
                val author = entry.optJSONArray("author")
                    ?.optJSONObject(0)
                    ?.optJSONObject("name")
                    ?.optString("\$t")
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() } ?: "Editorial Desk"

                val labels = mutableListOf<String>()
                val categories = entry.optJSONArray("category")
                if (categories != null) {
                    for (c in 0 until categories.length()) {
                        val term = categories.optJSONObject(c)?.optString("term")?.trim()
                        if (!term.isNullOrEmpty()) labels.add(term)
                    }
                }

                val mediaThumb = entry.optJSONObject("media\$thumbnail")?.optString("url")
                    ?.let { upgradeBloggerThumbnail(it) }
                val thumbnail = mediaThumb ?: RichContentParser.extractFirstImageUrl(htmlContent)

                val permalink = extractAlternateLink(entry)

                posts.add(
                    BlogPost(
                        id = id,
                        title = title,
                        htmlContent = htmlContent,
                        snippet = RichContentParser.extractPlainSnippet(htmlContent, 190),
                        author = author,
                        publishedIso = publishedIso,
                        updatedIso = updatedIso,
                        publishedDisplay = formatBloggerDate(publishedIso),
                        labels = labels,
                        thumbnailUrl = thumbnail,
                        permalink = permalink,
                        readTimeMinutes = RichContentParser.estimateReadTimeMinutes(htmlContent)
                    )
                )
            }
        }

        val pages = mutableListOf<BlogPage>()
        if (!pagesRaw.isNullOrBlank()) {
            val pagesRoot = JSONObject(pagesRaw).optJSONObject("feed")
            val pageEntries = pagesRoot?.optJSONArray("entry")
            if (pageEntries != null) {
                for (i in 0 until pageEntries.length()) {
                    val entry = pageEntries.getJSONObject(i)
                    val id = entry.optJSONObject("id")?.optString("\$t") ?: continue
                    val title = entry.optJSONObject("title")?.optString("\$t")?.trim() ?: "Page"
                    val htmlContent = entry.optJSONObject("content")?.optString("\$t").orEmpty()
                    val updatedIso = entry.optJSONObject("updated")?.optString("\$t").orEmpty()
                    pages.add(
                        BlogPage(
                            id = id,
                            title = title,
                            htmlContent = htmlContent,
                            updatedIso = updatedIso,
                            updatedDisplay = formatBloggerDate(updatedIso),
                            permalink = extractAlternateLink(entry)
                        )
                    )
                }
            }
        }

        return BlogFeedSnapshot(
            blogTitle = blogTitle,
            blogSubtitle = blogSubtitle,
            posts = posts,
            pages = pages,
            syncedAtMillis = syncedAtMillis
        )
    }

    private fun extractAlternateLink(entry: JSONObject): String {
        val links = entry.optJSONArray("link") ?: return blogBaseUrl
        for (i in 0 until links.length()) {
            val l = links.optJSONObject(i) ?: continue
            if (l.optString("rel") == "alternate") {
                val href = l.optString("href").trim()
                if (href.isNotEmpty()) return href
            }
        }
        return blogBaseUrl
    }

    private fun upgradeBloggerThumbnail(url: String): String {
        return url.replace(Regex("/s\\d+-c/"), "/s1200/")
            .replace(Regex("=s\\d+-c$"), "=s1200")
            .let { if (it.startsWith("//")) "https:$it" else it }
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "DemoBlogAndroid/1.0")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Feed request failed with HTTP $code")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun formatBloggerDate(iso: String): String {
        if (iso.isBlank()) return ""
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd"
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(iso)
            }.getOrNull()
            if (parsed != null) {
                return SimpleDateFormat("MMMM d, yyyy", Locale.US).format(parsed).uppercase(Locale.US)
            }
        }
        return iso.take(10)
    }

    companion object {
        const val BLOG_BASE_URL = "https://cjcjchchccu.blogspot.com"
    }
}

package com.chronicle.demo.data

import android.content.Context
import com.chronicle.demo.model.BlogFeedSnapshot
import com.chronicle.demo.model.BlogPage
import com.chronicle.demo.model.BlogPost
import com.chronicle.demo.model.SiteMetadata
import com.chronicle.demo.model.SocialLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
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
    private val siteMetaCacheFile = File(cacheDir, "site_meta.json")

    fun loadCachedSnapshot(): BlogFeedSnapshot? {
        if (!postsCacheFile.exists()) return null
        return runCatching {
            val postsJson = postsCacheFile.readText()
            val pagesJson = if (pagesCacheFile.exists()) pagesCacheFile.readText() else null
            val syncedAt = if (metaCacheFile.exists()) {
                JSONObject(metaCacheFile.readText()).optLong("syncedAt", 0L)
            } else 0L
            val siteMeta = if (siteMetaCacheFile.exists()) {
                decodeSiteMetadata(siteMetaCacheFile.readText())
            } else SiteMetadata()
            parseSnapshot(postsJson, pagesJson, siteMeta, syncedAt)
        }.getOrNull()
    }

    suspend fun fetchFreshSnapshot(): Result<BlogFeedSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val postsUrl = "$blogBaseUrl/feeds/posts/default?alt=json&max-results=100"
            val pagesUrl = "$blogBaseUrl/feeds/pages/default?alt=json&max-results=50"

            val postsRaw = httpGet(postsUrl, accept = "application/json")
            val pagesRaw = runCatching { httpGet(pagesUrl, accept = "application/json") }.getOrNull()
            val siteMeta = runCatching {
                val homeHtml = httpGet(blogBaseUrl, accept = "text/html")
                parseSiteMetadata(homeHtml)
            }.getOrElse {
                if (siteMetaCacheFile.exists()) {
                    runCatching { decodeSiteMetadata(siteMetaCacheFile.readText()) }.getOrDefault(SiteMetadata())
                } else SiteMetadata()
            }
            val now = System.currentTimeMillis()

            postsCacheFile.writeText(postsRaw)
            if (pagesRaw != null) pagesCacheFile.writeText(pagesRaw)
            siteMetaCacheFile.writeText(encodeSiteMetadata(siteMeta))
            metaCacheFile.writeText(JSONObject().put("syncedAt", now).toString())

            parseSnapshot(postsRaw, pagesRaw, siteMeta, now)
        }
    }

    private fun parseSiteMetadata(html: String): SiteMetadata {
        val doc = Jsoup.parse(html, blogBaseUrl)

        val kicker = doc.selectFirst("#Text1 .widget-content, .masthead-kicker .widget-content")
            ?.text()?.trim()?.takeIf { it.isNotEmpty() }
            ?: "THE DAILY CHRONICLE & JOURNAL"

        val welcomeTitle = doc.selectFirst("#Text2 h3.title, .col-left .Text h3.title")
            ?.text()?.trim().orEmpty()
        val welcomeBody = doc.selectFirst("#Text2 .widget-content, .col-left .Text .widget-content")
            ?.text()?.trim().orEmpty()

        val editorialEl = doc.select(".col-right .Text").firstOrNull()
        val editorialTitle = editorialEl?.selectFirst("h3.title")?.text()?.trim()
            ?.takeIf { it.isNotEmpty() } ?: "EDITORIAL NOTE"
        val editorialBody = editorialEl?.selectFirst(".widget-content")?.text()?.trim().orEmpty()

        val profileWidget = doc.selectFirst("#Profile1, .widget.Profile")
        val authorName = profileWidget?.selectFirst(".profile-link.g-profile, .profile-name-link, a[rel~=author]")
            ?.text()?.trim().orEmpty()
        val authorProfileUrl = profileWidget?.selectFirst(".profile-link.g-profile, .profile-name-link, a[rel~=author]")
            ?.attr("abs:href")?.trim()?.takeIf { it.isNotEmpty() }
        // Author Photo widget is an Image widget in right sidebar (fallback to Profile img)
        val authorPhotoUrl = doc.selectFirst(".col-right .Image img[src], .widget.Image img[src], #Profile1 img[src]")
            ?.attr("src")
            ?.trim()
            ?.let { if (it.startsWith("//")) "https:$it" else it }
            ?.takeIf { it.startsWith("http") }

        val customThumbs = linkedMapOf<String, String>()
        doc.select("#LinkList3 a[data-cat]").forEach { a ->
            val cat = a.attr("data-cat").trim().lowercase(Locale.US)
            val href = a.attr("href").trim()
            if (cat.isNotEmpty() && href.startsWith("http")) {
                customThumbs[cat] = href
            }
        }

        val socials = mutableListOf<SocialLink>()
        doc.select(".footer-social a[href], #LinkList2 a[href], .social-links a[href]").forEach { a ->
            val href = a.attr("href").trim()
            if (href.startsWith("http")) {
                val label = a.attr("aria-label").trim()
                    .ifEmpty { a.attr("title").trim() }
                    .ifEmpty { a.text().trim() }
                    .ifEmpty { inferSocialName(href) }
                if (socials.none { it.url.equals(href, ignoreCase = true) }) {
                    socials.add(SocialLink(label, href))
                }
            }
        }

        return SiteMetadata(
            kicker = kicker,
            welcomeTitle = welcomeTitle,
            welcomeBody = welcomeBody,
            editorialNoteTitle = editorialTitle,
            editorialNoteBody = editorialBody,
            authorName = authorName,
            authorPhotoUrl = authorPhotoUrl,
            authorProfileUrl = authorProfileUrl,
            customCategoryThumbs = customThumbs,
            socialLinks = socials
        )
    }

    private fun inferSocialName(url: String): String {
        val low = url.lowercase(Locale.US)
        return when {
            "facebook" in low -> "Facebook"
            "x.com" in low || "twitter" in low -> "X / Twitter"
            "instagram" in low -> "Instagram"
            "youtube" in low -> "YouTube"
            "linkedin" in low -> "LinkedIn"
            else -> "Link"
        }
    }

    private fun encodeSiteMetadata(meta: SiteMetadata): String {
        val obj = JSONObject()
        obj.put("kicker", meta.kicker)
        obj.put("welcomeTitle", meta.welcomeTitle)
        obj.put("welcomeBody", meta.welcomeBody)
        obj.put("editorialNoteTitle", meta.editorialNoteTitle)
        obj.put("editorialNoteBody", meta.editorialNoteBody)
        obj.put("authorName", meta.authorName)
        obj.put("authorPhotoUrl", meta.authorPhotoUrl ?: JSONObject.NULL)
        obj.put("authorProfileUrl", meta.authorProfileUrl ?: JSONObject.NULL)

        val thumbsObj = JSONObject()
        meta.customCategoryThumbs.forEach { (k, v) -> thumbsObj.put(k, v) }
        obj.put("customCategoryThumbs", thumbsObj)

        val socialsArr = JSONArray()
        meta.socialLinks.forEach { s ->
            socialsArr.put(JSONObject().put("name", s.name).put("url", s.url))
        }
        obj.put("socialLinks", socialsArr)
        return obj.toString()
    }

    private fun decodeSiteMetadata(raw: String): SiteMetadata {
        val obj = JSONObject(raw)
        val thumbs = linkedMapOf<String, String>()
        obj.optJSONObject("customCategoryThumbs")?.let { t ->
            val keys = t.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = t.optString(k)
                if (v.isNotEmpty()) thumbs[k] = v
            }
        }
        val socials = mutableListOf<SocialLink>()
        obj.optJSONArray("socialLinks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                val url = s.optString("url")
                if (url.isNotEmpty()) {
                    socials.add(SocialLink(s.optString("name", inferSocialName(url)), url))
                }
            }
        }
        return SiteMetadata(
            kicker = obj.optString("kicker", "THE DAILY CHRONICLE & JOURNAL"),
            welcomeTitle = obj.optString("welcomeTitle"),
            welcomeBody = obj.optString("welcomeBody"),
            editorialNoteTitle = obj.optString("editorialNoteTitle", "EDITORIAL NOTE"),
            editorialNoteBody = obj.optString("editorialNoteBody"),
            authorName = obj.optString("authorName"),
            authorPhotoUrl = obj.optString("authorPhotoUrl").takeIf { it.isNotEmpty() && it != "null" },
            authorProfileUrl = obj.optString("authorProfileUrl").takeIf { it.isNotEmpty() && it != "null" },
            customCategoryThumbs = thumbs,
            socialLinks = socials
        )
    }

    private fun parseSnapshot(
        postsRaw: String,
        pagesRaw: String?,
        siteMetadata: SiteMetadata,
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
                val commentCount = entry.optJSONObject("thr\$total")?.optString("\$t")?.toIntOrNull() ?: 0

                posts.add(
                    BlogPost(
                        id = id,
                        title = title,
                        htmlContent = htmlContent,
                        snippet = RichContentParser.extractPlainSnippet(htmlContent, 200),
                        author = author,
                        publishedIso = publishedIso,
                        updatedIso = updatedIso,
                        publishedDisplay = formatBloggerDate(publishedIso, "MMMM d, yyyy"),
                        monthYearDisplay = formatBloggerDate(publishedIso, "MMMM yyyy"),
                        labels = labels,
                        thumbnailUrl = thumbnail,
                        permalink = permalink,
                        readTimeMinutes = RichContentParser.estimateReadTimeMinutes(htmlContent),
                        commentCount = commentCount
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
                            updatedDisplay = formatBloggerDate(updatedIso, "MMMM d, yyyy"),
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
            siteMetadata = siteMetadata,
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

    private fun httpGet(urlString: String, accept: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Accept", accept)
            setRequestProperty("User-Agent", "DemoBlogAndroid/1.0")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Request failed with HTTP $code")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun formatBloggerDate(iso: String, outputPattern: String): String {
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
                return SimpleDateFormat(outputPattern, Locale.US).format(parsed).uppercase(Locale.US)
            }
        }
        return iso.take(10)
    }

    companion object {
        const val BLOG_BASE_URL = "https://cjcjchchccu.blogspot.com"
    }
}

package com.chronicle.demo.data

import com.chronicle.demo.model.ContentBlock
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode

object RichContentParser {

    fun extractFirstImageUrl(html: String): String? {
        val doc = Jsoup.parseBodyFragment(html)
        val img = doc.selectFirst("img[src]") ?: return null
        val src = img.attr("src").trim()
        return src.takeIf { it.isNotEmpty() }?.let(::normalizeImageUrl)
    }

    fun extractPlainSnippet(html: String, maxChars: Int = 180): String {
        val text = Jsoup.parseBodyFragment(html)
            .text()
            .replace("\u00A0", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return if (text.length <= maxChars) text else text.take(maxChars).trimEnd() + "…"
    }

    fun estimateReadTimeMinutes(html: String): Int {
        val words = Jsoup.parseBodyFragment(html).text().split(Regex("\\s+")).count { it.isNotBlank() }
        return maxOf(1, (words + 199) / 200)
    }

    fun parseToBlocks(html: String): List<ContentBlock> {
        val doc = Jsoup.parseBodyFragment(html)
        val blocks = mutableListOf<ContentBlock>()
        var seenBodyParagraph = false

        fun handleElement(el: Element) {
            when (el.tagName().lowercase()) {
                "h1", "h2", "h3", "h4", "h5", "h6" -> {
                    val level = el.tagName().drop(1).toIntOrNull() ?: 2
                    val text = el.text().replace("\u00A0", " ").trim()
                    if (text.isNotEmpty()) blocks.add(ContentBlock.Heading(level, text))
                }
                "blockquote" -> {
                    val inner = el.html().trim()
                    if (inner.isNotEmpty()) blocks.add(ContentBlock.BlockQuote(inner))
                }
                "pre" -> {
                    val code = el.text().trimEnd()
                    if (code.isNotEmpty()) blocks.add(ContentBlock.CodeBlock(code))
                }
                "ul", "ol" -> {
                    val items = el.select("> li").map { it.html().trim() }.filter { it.isNotEmpty() }
                    if (items.isNotEmpty()) {
                        blocks.add(ContentBlock.BulletList(items, ordered = el.tagName().equals("ol", true)))
                    }
                }
                "hr" -> blocks.add(ContentBlock.Divider)
                "figure" -> {
                    val img = el.selectFirst("img[src]")
                    val cap = el.selectFirst("figcaption")?.text()?.trim()?.takeIf { it.isNotEmpty() }
                    if (img != null) {
                        blocks.add(ContentBlock.ImageBlock(normalizeImageUrl(img.attr("src")), cap))
                    } else {
                        el.children().forEach(::handleElement)
                    }
                }
                "img" -> {
                    val src = el.attr("src").trim()
                    if (src.isNotEmpty()) {
                        val alt = el.attr("alt").trim().takeIf { it.isNotEmpty() }
                        blocks.add(ContentBlock.ImageBlock(normalizeImageUrl(src), alt))
                    }
                }
                "table" -> {
                    val tableText = el.select("tr").mapNotNull { row ->
                        val cells = row.select("th, td").map { it.text().trim() }.filter { it.isNotEmpty() }
                        if (cells.isEmpty()) null else cells.joinToString("  |  ")
                    }
                    if (tableText.isNotEmpty()) {
                        blocks.add(ContentBlock.BulletList(tableText, ordered = false))
                    }
                }
                "p", "div" -> {
                    // Skip Blogger image separator wrappers to extract images directly
                    val directImages = el.select("img[src]")
                    val hasBlockChildren = el.children().any {
                        it.tagName().lowercase() in setOf("p", "div", "h1", "h2", "h3", "h4", "ul", "ol", "blockquote", "pre", "figure", "table", "hr")
                    }
                    if (hasBlockChildren) {
                        for (child in el.childNodes()) {
                            when (child) {
                                is Element -> handleElement(child)
                                is TextNode -> {
                                    val t = child.text().replace("\u00A0", " ").trim()
                                    if (t.isNotEmpty()) {
                                        blocks.add(
                                            ContentBlock.Paragraph(
                                                html = t,
                                                isFirstBodyParagraph = !seenBodyParagraph && t.length > 40
                                            )
                                        )
                                        if (t.length > 40) seenBodyParagraph = true
                                    }
                                }
                            }
                        }
                    } else if (directImages.isNotEmpty()) {
                        directImages.forEach { img ->
                            val src = img.attr("src").trim()
                            if (src.isNotEmpty()) {
                                val caption = img.attr("alt").trim().takeIf { it.isNotEmpty() }
                                    ?: el.text().replace("\u00A0", " ").trim().takeIf { it.isNotEmpty() && it.length < 180 }
                                blocks.add(ContentBlock.ImageBlock(normalizeImageUrl(src), caption))
                            }
                        }
                        val remaining = el.clone()
                        remaining.select("img, a:has(img)").remove()
                        val text = remaining.text().replace("\u00A0", " ").trim()
                        if (text.isNotEmpty() && text.length >= 180) {
                            blocks.add(
                                ContentBlock.Paragraph(
                                    html = remaining.html().trim(),
                                    isFirstBodyParagraph = !seenBodyParagraph && text.length > 40
                                )
                            )
                            if (text.length > 40) seenBodyParagraph = true
                        }
                    } else {
                        val plain = el.text().replace("\u00A0", " ").trim()
                        if (plain.isNotEmpty()) {
                            blocks.add(
                                ContentBlock.Paragraph(
                                    html = el.html().trim(),
                                    isFirstBodyParagraph = !seenBodyParagraph && plain.length > 40
                                )
                            )
                            if (plain.length > 40) seenBodyParagraph = true
                        }
                    }
                }
                else -> {
                    val plain = el.text().replace("\u00A0", " ").trim()
                    if (plain.isNotEmpty()) {
                        blocks.add(
                            ContentBlock.Paragraph(
                                html = el.outerHtml().trim(),
                                isFirstBodyParagraph = !seenBodyParagraph && plain.length > 40
                            )
                        )
                        if (plain.length > 40) seenBodyParagraph = true
                    }
                }
            }
        }

        val body: Node = doc.body()
        for (child in body.childNodes()) {
            when (child) {
                is Element -> handleElement(child)
                is TextNode -> {
                    val t = child.text().replace("\u00A0", " ").trim()
                    if (t.isNotEmpty()) {
                        blocks.add(
                            ContentBlock.Paragraph(
                                html = t,
                                isFirstBodyParagraph = !seenBodyParagraph && t.length > 40
                            )
                        )
                        if (t.length > 40) seenBodyParagraph = true
                    }
                }
            }
        }
        return blocks
    }

    private fun normalizeImageUrl(raw: String): String {
        val cleaned = raw.trim().replace("&amp;", "&")
        return when {
            cleaned.startsWith("//") -> "https:$cleaned"
            else -> cleaned
        }
    }
}

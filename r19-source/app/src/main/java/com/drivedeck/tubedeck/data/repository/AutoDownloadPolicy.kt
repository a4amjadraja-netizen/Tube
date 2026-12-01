package com.drivedeck.tubedeck.data.repository

import java.util.Locale

/**
 * Suppress automatic saves of news bulletins/headlines. This policy is invoked
 * only by completed-playback auto-save; user-initiated downloads never call it.
 * Match specific news formats instead of an unqualified "news" word, which
 * appears in normal titles such as "good news about my garden".
 */
internal object AutoDownloadPolicy {
    private val newsTitle = Regex(
        """\b(breaking(?:\s+news)?|latest\s+(?:news|headlines|updates)|""" +
            """(?:news|headlines)\s+(?:bulletin|roundup|update|today|live)|""" +
            """news\s+headlines|headline(?:s)?\s+(?:today|news|bulletin)|""" +
            """daily\s+news|live\s+news|world\s+news|national\s+news|""" +
            """current\s+affairs|political\s+news|""" +
            """evening\s+news|morning\s+news|""" +
            """top\s+stories\s+today|""" +
            """(?:aaj|aj)\s+ki\s+(?:taza|taaza|ahm|khabrain|khabrein)|""" +
            """(?:taza|taaza)\s+(?:khabrain|khabrein)|""" +
            """(?:khabrain|khabrein)\s+(?:today|bulletin))\b""",
        RegexOption.IGNORE_CASE
    )
    private val urduHeadline = Regex(
        """(بریکنگ\s*نیوز|تازہ\s*خبریں|اہم\s*خبریں|""" +
            """آج\s*کی\s*خبریں|ہیڈ\s*لائنز|خبرنامہ|سیاسی\s*خبریں)"""
    )
    private val newsChannel = Regex(
        """\b(news|headlines|current\s+affairs|newsroom|bulletin)\b""",
        RegexOption.IGNORE_CASE
    )

    fun isNews(
        title: String,
        channelTitle: String = "",
        category: String = "",
        description: String = ""
    ): Boolean {
        val normalizedCategory = category.lowercase(Locale.ROOT)
        if (normalizedCategory.contains("news") || normalizedCategory.contains("politics")) {
            return true
        }
        if (newsChannel.containsMatchIn(channelTitle) ||
            urduHeadline.containsMatchIn(channelTitle)
        ) return true
        if (newsTitle.containsMatchIn(title) || urduHeadline.containsMatchIn(title)) {
            return true
        }
        // Metadata can be partial; use only explicit bulletin phrases in a
        // short description prefix to reduce unrelated false positives.
        val summary = description.take(240)
        return newsTitle.containsMatchIn(summary) || urduHeadline.containsMatchIn(summary)
    }
}

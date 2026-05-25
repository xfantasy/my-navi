package com.xi.mynavi.share.parser

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DianpingShareParser @Inject constructor() {

    private val coordInUrl = Regex("""[?&](?:lat|latitude)=(\d+\.\d+).*[?&](?:lng|longitude|lon)=(\d+\.\d+)""")

    suspend fun tryParse(text: String): ParseResult? {
        if (!text.contains("dianping.com") && !text.contains("dpurl.cn") && !text.contains("meituan.com")) {
            return null
        }

        val shopName = extractShopName(text)
        if (shopName.isNotBlank()) {
            return ParseResult.NeedsSearch(shopName)
        }

        return null
    }

    private fun extractShopName(text: String): String {
        val bracketMatch = Regex("""[「『【](.+?)[」』】]""").find(text)
        if (bracketMatch != null) return bracketMatch.groupValues[1]

        return text.lines()
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() && !it.startsWith("http") && it.length <= 40 }
            ?: ""
    }
}

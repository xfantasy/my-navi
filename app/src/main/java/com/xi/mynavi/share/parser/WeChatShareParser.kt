package com.xi.mynavi.share.parser

import com.xi.mynavi.domain.model.NaviPoint
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeChatShareParser @Inject constructor() {

    private val coordPattern = Regex("""(\d{1,3}\.\d{4,})\s*[,，]\s*(\d{1,3}\.\d{4,})""")

    suspend fun tryParse(text: String): ParseResult? {
        if (text.contains("amap.com") || text.contains("gaode.com")) return null
        if (text.contains("dianping.com") || text.contains("meituan.com")) return null

        coordPattern.find(text)?.let { match ->
            val first = match.groupValues[1].toDoubleOrNull() ?: return@let
            val second = match.groupValues[2].toDoubleOrNull() ?: return@let
            // Determine lat/lng order (China: lat 3-54, lng 73-136)
            val (lat, lng) = if (first in 3.0..54.0 && second in 73.0..136.0) {
                first to second
            } else if (second in 3.0..54.0 && first in 73.0..136.0) {
                second to first
            } else return@let

            val name = text.lines().firstOrNull { it.isNotBlank() && !it.contains(match.value) }?.take(30) ?: ""
            return ParseResult.DirectLocation(NaviPoint(lat, lng, name))
        }

        val firstLine = text.lines().firstOrNull { it.isNotBlank() && !it.startsWith("http") }?.trim()
        if (firstLine != null && firstLine.length in 2..50) {
            return ParseResult.NeedsSearch(firstLine)
        }

        return null
    }
}

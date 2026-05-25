package com.xi.mynavi.share.parser

import com.xi.mynavi.domain.model.NaviPoint
import java.net.URLDecoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AmapShareParser @Inject constructor() {

    private val markerPattern = Regex("""uri\.amap\.com/marker\?.*position=(\d+\.\d+),(\d+\.\d+)""")
    private val naviPattern = Regex("""m\.amap\.com/navi/?\?.*dest=(\d+\.\d+),(\d+\.\d+)""")
    private val namePattern = Regex("""(?:name|destName)=([^&]+)""")
    private val shortUrlPattern = Regex("""https?://surl\.amap\.com/\w+""")

    suspend fun tryParse(text: String): ParseResult? {
        if (!text.contains("amap.com") && !text.contains("gaode.com")) return null

        markerPattern.find(text)?.let { match ->
            val lng = match.groupValues[1].toDoubleOrNull() ?: return null
            val lat = match.groupValues[2].toDoubleOrNull() ?: return null
            val name = extractName(text)
            return ParseResult.DirectLocation(NaviPoint(lat, lng, name))
        }

        naviPattern.find(text)?.let { match ->
            val lng = match.groupValues[1].toDoubleOrNull() ?: return null
            val lat = match.groupValues[2].toDoubleOrNull() ?: return null
            val name = extractName(text)
            return ParseResult.DirectLocation(NaviPoint(lat, lng, name))
        }

        if (shortUrlPattern.containsMatchIn(text)) {
            val cleanName = text.replace(Regex("""https?://\S+"""), "")
                .replace(Regex("""[【】\[\]「」]"""), "")
                .replace("我在这里:", "")
                .replace("分享给你一个地点", "")
                .trim()
            if (cleanName.isNotBlank() && cleanName.length <= 50) {
                return ParseResult.NeedsSearch(cleanName)
            }
        }

        return null
    }

    private fun extractName(text: String): String {
        return namePattern.find(text)?.groupValues?.get(1)?.let {
            try { URLDecoder.decode(it, "UTF-8") } catch (_: Exception) { it }
        } ?: text.lines().firstOrNull { it.isNotBlank() && !it.contains("http") }?.take(30) ?: ""
    }
}

package com.xi.mynavi.service

import com.xi.mynavi.domain.model.VoiceMode

class NaviVoiceFilter {

    private val turnKeywords = listOf(
        "左转", "右转", "直行", "调头", "掉头",
        "进入", "驶入", "驶出",
        "靠左", "靠右",
        "环岛", "匝道",
        "到达目的地", "到达途经点",
        "请注意", "前方施工", "前方事故"
    )

    private val skipKeywords = listOf(
        "超速拍照", "闯红灯拍照",
        "限速", "当前速度",
        "服务区"
    )

    fun shouldSpeak(text: String, mode: VoiceMode): Boolean = when (mode) {
        VoiceMode.SILENT -> false
        VoiceMode.FULL -> true
        VoiceMode.MINIMAL -> {
            if (skipKeywords.any { text.contains(it) }) false
            else turnKeywords.any { text.contains(it) }
        }
    }

    fun simplifyText(text: String, mode: VoiceMode): String {
        if (mode != VoiceMode.MINIMAL) return text
        return text
            .replace(Regex("""前方\d+(?:公里|米)[，,]?"""), "")
            .replace(Regex("""继续行驶\d+(?:公里|米)[，,]?"""), "")
            .trim()
            .ifBlank { text }
    }
}

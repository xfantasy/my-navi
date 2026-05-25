package com.xi.mynavi.share

import com.xi.mynavi.share.parser.AmapShareParser
import com.xi.mynavi.share.parser.DianpingShareParser
import com.xi.mynavi.share.parser.ParseResult
import com.xi.mynavi.share.parser.WeChatShareParser
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShareIntentParser @Inject constructor(
    private val amapParser: AmapShareParser,
    private val dianpingParser: DianpingShareParser,
    private val wechatParser: WeChatShareParser
) {
    suspend fun parse(text: String): ParseResult {
        return amapParser.tryParse(text)
            ?: dianpingParser.tryParse(text)
            ?: wechatParser.tryParse(text)
            ?: ParseResult.Failure
    }
}

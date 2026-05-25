package com.xi.mynavi.share.parser

import com.xi.mynavi.domain.model.NaviPoint

sealed class ParseResult {
    data class DirectLocation(val point: NaviPoint) : ParseResult()
    data class NeedsSearch(val query: String) : ParseResult()
    data object Failure : ParseResult()
}

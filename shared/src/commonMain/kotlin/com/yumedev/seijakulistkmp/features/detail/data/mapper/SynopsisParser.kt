package com.yumedev.seijakulistkmp.features.detail.data.mapper

import com.yumedev.seijakulistkmp.features.detail.domain.model.SynopsisSegment

object SynopsisParser {

    private const val SPOILER_START = "~!"
    private const val SPOILER_END = "!~"

    private val lineBreakTag = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)
    private val spoilerSpan = Regex(
        "<span[^>]*markdown_spoiler[^>]*>\\s*(?:<span[^>]*>)?([\\s\\S]*?)(?:</span>)?\\s*</span>",
        RegexOption.IGNORE_CASE
    )
    private val anyTag = Regex("<[^>]*>")
    private val spoilerMarker = Regex("~!([\\s\\S]*?)!~")
    private val numericEntity = Regex("&#(x[0-9a-fA-F]+|[0-9]+);")
    private val namedEntity = Regex("&([a-zA-Z]+);")
    private val extraBlankLines = Regex("\\n{3,}")
    private val trailingSpaces = Regex("[ \\t]+\\n")

    private val namedEntities = mapOf(
        "amp" to "&",
        "quot" to "\"",
        "apos" to "'",
        "lt" to "<",
        "gt" to ">",
        "nbsp" to " ",
        "mdash" to "—",
        "ndash" to "–",
        "hellip" to "…",
        "lsquo" to "‘",
        "rsquo" to "’",
        "ldquo" to "“",
        "rdquo" to "”",
        "laquo" to "«",
        "raquo" to "»",
        "middot" to "·",
        "times" to "×",
        "eacute" to "é",
        "aacute" to "á",
        "iacute" to "í",
        "oacute" to "ó",
        "uacute" to "ú",
        "ntilde" to "ñ",
        "uuml" to "ü",
        "ouml" to "ö",
        "auml" to "ä"
    )

    fun parse(raw: String?): List<SynopsisSegment> {
        if (raw.isNullOrBlank()) return emptyList()

        val withoutMarkup = raw
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .replace(lineBreakTag, "\n")
            .replace(spoilerSpan) { SPOILER_START + it.groupValues[1] + SPOILER_END }
            .replace(anyTag, "")

        val segments = mutableListOf<SynopsisSegment>()
        var cursor = 0
        spoilerMarker.findAll(withoutMarkup).forEach { match ->
            addPlain(segments, withoutMarkup.substring(cursor, match.range.first))
            val spoiler = normalize(decodeEntities(match.groupValues[1])).trim()
            if (spoiler.isNotEmpty()) segments.add(SynopsisSegment.Spoiler(spoiler))
            cursor = match.range.last + 1
        }
        addPlain(segments, withoutMarkup.substring(cursor))

        return trimEdges(segments)
    }

    fun plainText(segments: List<SynopsisSegment>): String =
        segments.joinToString(separator = "") { it.text }

    private fun addPlain(segments: MutableList<SynopsisSegment>, value: String) {
        val text = normalize(decodeEntities(value))
        if (text.isNotEmpty()) segments.add(SynopsisSegment.Plain(text))
    }

    private fun normalize(value: String): String =
        value
            .replace(trailingSpaces, "\n")
            .replace(extraBlankLines, "\n\n")

    private fun trimEdges(segments: List<SynopsisSegment>): List<SynopsisSegment> {
        if (segments.isEmpty()) return segments
        val result = segments.toMutableList()
        val first = result.first()
        if (first is SynopsisSegment.Plain) {
            val trimmed = first.text.trimStart()
            if (trimmed.isEmpty()) result.removeAt(0) else result[0] = SynopsisSegment.Plain(trimmed)
        }
        if (result.isEmpty()) return result
        val last = result.last()
        if (last is SynopsisSegment.Plain) {
            val trimmed = last.text.trimEnd()
            if (trimmed.isEmpty()) result.removeAt(result.lastIndex) else result[result.lastIndex] = SynopsisSegment.Plain(trimmed)
        }
        return result
    }

    private fun decodeEntities(value: String): String {
        val numericDecoded = value.replace(numericEntity) { match ->
            val code = match.groupValues[1]
            val codePoint = if (code.startsWith("x") || code.startsWith("X")) {
                code.substring(1).toIntOrNull(16)
            } else {
                code.toIntOrNull()
            }
            codePoint?.let { codePointToString(it) } ?: match.value
        }
        return numericDecoded.replace(namedEntity) { match ->
            namedEntities[match.groupValues[1].lowercase()] ?: match.value
        }
    }

    private fun codePointToString(codePoint: Int): String? {
        if (codePoint < 0 || codePoint > 0x10FFFF) return null
        if (codePoint <= 0xFFFF) return codePoint.toChar().toString()
        val offset = codePoint - 0x10000
        val high = (0xD800 + (offset shr 10)).toChar()
        val low = (0xDC00 + (offset and 0x3FF)).toChar()
        return charArrayOf(high, low).concatToString()
    }
}

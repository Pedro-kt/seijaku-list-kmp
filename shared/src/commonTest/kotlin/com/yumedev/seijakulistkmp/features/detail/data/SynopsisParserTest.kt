package com.yumedev.seijakulistkmp.features.detail.data

import com.yumedev.seijakulistkmp.features.detail.data.mapper.SynopsisParser
import com.yumedev.seijakulistkmp.features.detail.domain.model.SynopsisSegment
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SynopsisParserTest {

    @Test
    fun emptyInputGivesNoSegments() {
        assertTrue(SynopsisParser.parse(null).isEmpty())
        assertTrue(SynopsisParser.parse("   ").isEmpty())
    }

    @Test
    fun lineBreaksAndTagsAreCleaned() {
        val result = SynopsisParser.parse("First line<br>Second <i>line</i><br/><br /><br>Third")
        assertEquals(listOf(SynopsisSegment.Plain("First line\nSecond line\n\nThird")), result)
    }

    @Test
    fun namedAndNumericEntitiesAreDecoded() {
        val result = SynopsisParser.parse("&quot;Hi&quot; &amp; bye&#039;s &#x2014; &mdash; &unknown;")
        assertEquals(listOf(SynopsisSegment.Plain("\"Hi\" & bye's — — &unknown;")), result)
    }

    @Test
    fun markdownSpoilersAreSplit() {
        val result = SynopsisParser.parse("Before ~!the twist!~ after")
        assertEquals(
            listOf(
                SynopsisSegment.Plain("Before "),
                SynopsisSegment.Spoiler("the twist"),
                SynopsisSegment.Plain(" after")
            ),
            result
        )
    }

    @Test
    fun htmlSpoilerSpansAreSplit() {
        val result = SynopsisParser.parse("Intro <span class='markdown_spoiler'><span>secret</span></span>")
        assertEquals(
            listOf(SynopsisSegment.Plain("Intro "), SynopsisSegment.Spoiler("secret")),
            result
        )
    }

    @Test
    fun multilineSpoilerIsKept() {
        val result = SynopsisParser.parse("~!line one<br>line two!~")
        assertEquals(listOf(SynopsisSegment.Spoiler("line one\nline two")), result)
    }

    @Test
    fun edgesAreTrimmed() {
        val result = SynopsisParser.parse("<br>  Text  <br>")
        assertEquals(listOf(SynopsisSegment.Plain("Text")), result)
    }

    @Test
    fun plainTextJoinsSegments() {
        val segments = SynopsisParser.parse("A ~!B!~ C")
        assertEquals("A B C", SynopsisParser.plainText(segments))
    }
}

package com.yumedev.seijakulistkmp.features.detail.data

import com.yumedev.seijakulistkmp.features.detail.data.mapper.EpisodeNumberParser
import com.yumedev.seijakulistkmp.features.detail.domain.model.Episode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EpisodeNumberParserTest {

    @Test
    fun parsesCommonPrefixes() {
        assertEquals(12, EpisodeNumberParser.parse("Episode 12 - The Return"))
        assertEquals(3, EpisodeNumberParser.parse("episodio 3: Inicio"))
        assertEquals(7, EpisodeNumberParser.parse("Ep. 7"))
        assertEquals(1, EpisodeNumberParser.parse("  EP1 Pilot"))
    }

    @Test
    fun returnsNullWithoutNumber() {
        assertNull(EpisodeNumberParser.parse(null))
        assertNull(EpisodeNumberParser.parse("Special: Recap"))
        assertNull(EpisodeNumberParser.parse("The 2nd Episode"))
    }

    @Test
    fun ordersWhenAllNumbered() {
        val episodes = listOf(Episode(number = 3), Episode(number = 1), Episode(number = 2))
        assertEquals(listOf(1, 2, 3), EpisodeNumberParser.order(episodes).map { it.number })
    }

    @Test
    fun keepsOriginalOrderWhenSomeAreUnnumbered() {
        val episodes = listOf(Episode(number = 2, title = "b"), Episode(title = "x"), Episode(number = 1, title = "a"))
        assertEquals(listOf("b", "x", "a"), EpisodeNumberParser.order(episodes).map { it.title })
    }
}

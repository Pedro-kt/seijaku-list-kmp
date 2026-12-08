package com.yumedev.seijakulistkmp.features.achievements.data

import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsSeed
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomainList
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomainOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class AchievementMapperTest {

    private val valid = AchievementsSeed.achievements.first()

    @Test
    fun `valid entity maps`() {
        assertNotNull(valid.toDomainOrNull())
    }

    @Test
    fun `unknown tier maps to null`() {
        assertNull(valid.copy(tier = "MYTHIC").toDomainOrNull())
    }

    @Test
    fun `unknown metric maps to null`() {
        val entity = valid.copy(requirementJson = """{"type":"counter","metric":"franchise_completion","target":1}""")
        assertNull(entity.toDomainOrNull())
    }

    @Test
    fun `unknown requirement type maps to null`() {
        assertNull(valid.copy(requirementJson = """{"type":"streak"}""").toDomainOrNull())
    }

    @Test
    fun `list mapping skips broken rows`() {
        val list = listOf(valid, valid.copy(id = "broken", tier = "MYTHIC"))
        assertEquals(listOf(valid.id), list.toDomainList().map { it.id })
    }
}

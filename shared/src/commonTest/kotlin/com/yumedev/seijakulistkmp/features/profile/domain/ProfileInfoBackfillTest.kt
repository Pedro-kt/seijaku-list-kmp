package com.yumedev.seijakulistkmp.features.profile.domain

import com.yumedev.seijakulistkmp.features.profile.domain.usecase.ProfileInfoBackfill
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.ProfileInfoBackfill.ProfileInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProfileInfoBackfillTest {

    @Test
    fun `edited local name replaces the default remote name`() {
        val result = ProfileInfoBackfill.resolveUpload(
            local = ProfileInfo("Pedro", "Hola", updatedAt = 200),
            remote = ProfileInfo("Usuario Local", null, updatedAt = 100)
        )
        assertEquals(ProfileInfo("Pedro", "Hola", updatedAt = 200), result)
    }

    @Test
    fun `same write time still uploads when the remote never got the name`() {
        val result = ProfileInfoBackfill.resolveUpload(
            local = ProfileInfo("Pedro", null, updatedAt = 100),
            remote = ProfileInfo("Usuario Local", null, updatedAt = 100)
        )
        assertEquals("Pedro", result?.name)
    }

    @Test
    fun `newer remote is never overwritten`() {
        val result = ProfileInfoBackfill.resolveUpload(
            local = ProfileInfo("Old name", "Old bio", updatedAt = 100),
            remote = ProfileInfo("New name", "New bio", updatedAt = 200)
        )
        assertNull(result)
    }

    @Test
    fun `default local name never replaces a real remote name`() {
        val result = ProfileInfoBackfill.resolveUpload(
            local = ProfileInfo("Local User", "Bio", updatedAt = 200),
            remote = ProfileInfo("Pedro", null, updatedAt = 100)
        )
        assertEquals(ProfileInfo("Pedro", "Bio", updatedAt = 200), result)
    }

    @Test
    fun `empty local bio keeps the remote bio`() {
        val result = ProfileInfoBackfill.resolveUpload(
            local = ProfileInfo("Pedro", "", updatedAt = 200),
            remote = ProfileInfo("Pedro", "Remote bio", updatedAt = 100)
        )
        assertNull(result)
    }

    @Test
    fun `nothing to upload when both sides already match`() {
        val result = ProfileInfoBackfill.resolveUpload(
            local = ProfileInfo("Pedro", "Bio", updatedAt = 300),
            remote = ProfileInfo("Pedro", "Bio", updatedAt = 100)
        )
        assertNull(result)
    }
}

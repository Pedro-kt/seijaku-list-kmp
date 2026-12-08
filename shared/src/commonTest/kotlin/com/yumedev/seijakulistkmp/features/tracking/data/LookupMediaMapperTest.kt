package com.yumedev.seijakulistkmp.features.tracking.data

import com.yumedev.seijakulistkmp.data.remote.graphql.GetMediaBatchQuery
import com.yumedev.seijakulistkmp.features.tracking.data.remote.mainStudioNames
import kotlin.test.Test
import kotlin.test.assertEquals

class LookupMediaMapperTest {

    private fun edge(name: String, isMain: Boolean) =
        GetMediaBatchQuery.Edge(node = GetMediaBatchQuery.Node(name = name), isMain = isMain)

    @Test
    fun `only main studios are kept`() {
        val edges = listOf(
            edge("Madhouse", isMain = true),
            edge("Aniplex", isMain = false),
            edge("VAP", isMain = false)
        )
        assertEquals(listOf("Madhouse"), mainStudioNames(edges))
    }

    @Test
    fun `repeated and missing studios are ignored`() {
        val edges = listOf(
            edge("Bones", isMain = true),
            null,
            GetMediaBatchQuery.Edge(node = null, isMain = true),
            edge("Bones", isMain = true)
        )
        assertEquals(listOf("Bones"), mainStudioNames(edges))
    }

    @Test
    fun `no edges gives an empty list`() {
        assertEquals(emptyList(), mainStudioNames(null))
    }
}

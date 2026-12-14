package com.yumedev.seijakulistkmp.features.search

import com.yumedev.seijakulistkmp.features.search.presentation.common.PagedMerge
import kotlin.test.Test
import kotlin.test.assertEquals

class PagedMergeTest {

    @Test
    fun overlappingPagesDoNotDuplicateItems() {
        val merged = PagedMerge.merge(listOf(1, 2, 3), listOf(3, 4, 4, 5), key = { it })

        assertEquals(listOf(1, 2, 3, 4, 5), merged)
    }
}

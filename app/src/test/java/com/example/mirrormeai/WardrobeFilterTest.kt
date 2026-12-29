package com.example.mirrormeai

import com.example.mirrormeai.data.WardrobeItem
import com.example.mirrormeai.presentation.WardrobeFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class WardrobeFilterTest {
    private val blazer = WardrobeItem("1", "Relaxed blazer", "Formal", "Black", favorite = true)
    private val shirt = WardrobeItem("2", "Silk shirt", "Formal", "Ivory")
    private val jeans = WardrobeItem("3", "Jeans", "Casual", "Black")
    private val items = listOf(blazer, shirt, jeans)

    @Test
    fun searchMatchesNameCategoryAndColor() {
        assertEquals(listOf(blazer), items.filter(WardrobeFilter("  BLAZ  ")::matches))
        assertEquals(listOf(blazer, shirt), items.filter(WardrobeFilter("formal")::matches))
        assertEquals(listOf(blazer, jeans), items.filter(WardrobeFilter("black")::matches))
    }

    @Test
    fun filtersCombineAndReset() {
        val filter = WardrobeFilter(category = "Formal", color = "Black")
        assertEquals(listOf(blazer), items.filter(filter::matches))
        assertEquals(emptyList<WardrobeItem>(), items.filter(filter.copy(query = "shirt")::matches))
        assertEquals(listOf(blazer), items.filter(WardrobeFilter(favoritesOnly = true)::matches))
        assertEquals(emptyList<WardrobeItem>(), items.filter(filter.copy(color = "Ivory", favoritesOnly = true)::matches))
        assertEquals(items, items.filter(WardrobeFilter()::matches))
    }
}

package com.example.mirrormeai.presentation

import com.example.mirrormeai.data.WardrobeItem

data class WardrobeFilter(
    val query: String = "",
    val category: String? = null,
    val color: String? = null,
    val favoritesOnly: Boolean = false
) {
    private val term = query.trim()

    fun matches(item: WardrobeItem): Boolean {
        if (favoritesOnly && !item.favorite) return false
        if (category != null && category != item.category) return false
        if (color != null && color != item.color) return false
        return term.isEmpty() || item.name.contains(term, ignoreCase = true) ||
            item.category.contains(term, ignoreCase = true) || item.color.contains(term, ignoreCase = true)
    }
}

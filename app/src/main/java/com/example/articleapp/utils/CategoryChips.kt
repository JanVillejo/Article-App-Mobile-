package com.example.articleapp.utils

import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import com.example.articleapp.R
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

// null = "All"
fun categoryOfChip(chipId: Int): String? = when (chipId) {
    R.id.categoryTechChip -> "Tech"
    R.id.categoryNewsChip -> "News"
    R.id.categoryLifestyleChip -> "Lifestyle"
    R.id.categoryScienceChip -> "Science"
    R.id.categoryDesignChip -> "Design"
    R.id.categoryFoodChip -> "Food"
    else -> null
}

fun styleCategoryChips(group: ChipGroup, selectedId: Int) {
    val context = group.context
    val selectedBackground = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.indicator))
    val selectedText = ContextCompat.getColor(context, R.color.text_tab)
    val normalBackground = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.card_background))
    val normalText = ContextCompat.getColor(context, R.color.text_secondary)

    for (i in 0 until group.childCount) {
        val chip = group.getChildAt(i) as? Chip ?: continue
        val selected = chip.id == selectedId
        chip.chipBackgroundColor = if (selected) selectedBackground else normalBackground
        chip.setTextColor(if (selected) selectedText else normalText)
    }
}

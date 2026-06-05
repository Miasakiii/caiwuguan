package com.caiwuguan.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.caiwuguan.domain.model.Category

@Composable
fun CategoryIcon(
    category: Category,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) {
        CategoryColors.getDarkBackground(category)
    } else {
        CategoryColors.getBackground(category)
    }
    val fgColor = if (isDark) {
        CategoryColors.getDarkForeground(category)
    } else {
        CategoryColors.getForeground(category)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Category.getMaterialIcon(category),
            contentDescription = category.displayName,
            tint = fgColor,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

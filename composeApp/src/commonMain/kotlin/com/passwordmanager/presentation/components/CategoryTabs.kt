package com.passwordmanager.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.LocalAppSkin

data class CategoryItem(
    val id: String,
    val label: String,
    val count: Int = 0,
    val color: Color? = null
)

@Composable
fun CategoryTabs(
    categories: List<CategoryItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val isAnimal = LocalAppSkin.current.effects.buttonStackShadow != null

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        categories.forEach { cat ->
            val isSelected = cat.id == selectedId
            val bgColor: Color
            val textColor: Color
            if (isAnimal && isSelected) {
                // 动森：选中项实心 pill（分类色/主色底 + 白字）
                bgColor = cat.color ?: colors.accent
                textColor = Color.White
            } else {
                bgColor = when {
                    isSelected && cat.color != null -> cat.color.copy(alpha = 0.15f)
                    isSelected -> colors.accentSubtle
                    else -> Color.Transparent
                }
                textColor = when {
                    isSelected && cat.color != null -> cat.color
                    isSelected -> colors.accent
                    else -> colors.fg3
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(bgColor)
                    .clickable { onSelect(cat.id) }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (cat.count > 0 && cat.id != "all") "${cat.label} ${cat.count}" else cat.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor
                )
            }
        }
    }
}

package com.passwordmanager.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.CategoryDefinition
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.toComposeColor

data class PasswordCardData(
    val id: String,
    val name: String,
    val platform: String,
    val url: String,
    val username: String,
    val categoryId: String,
    val category: CategoryDefinition?,
    val strength: Int, // 1-5
    val starred: Boolean = false
)

@Composable
fun PasswordCard(
    data: PasswordCardData,
    onClick: () -> Unit,
    onCopyUsername: () -> Unit,
    onCopyPassword: () -> Unit,
    onToggleStar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val catColor = data.category?.colorHex?.toComposeColor() ?: colors.fg3

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Category icon
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(catColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = data.name.first().uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Info
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = data.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (data.starred) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("★", color = colors.warning, style = MaterialTheme.typography.labelSmall)
                }
            }
            Text(
                text = data.username,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = colors.fg3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = data.url,
                style = MaterialTheme.typography.labelSmall,
                color = colors.fg3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StrengthBar(strength = data.strength)
                Text(
                    text = data.platform,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.fg3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Actions
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCopyUsername, modifier = Modifier.size(36.dp)) {
                Icon(
                    AppIcons.Copy,
                    contentDescription = "复制用户名",
                    tint = colors.fg3,
                    modifier = Modifier.size(15.dp)
                )
            }
            IconButton(onClick = onCopyPassword, modifier = Modifier.size(36.dp)) {
                Icon(
                    AppIcons.Lock,
                    contentDescription = "复制密码",
                    tint = colors.fg3,
                    modifier = Modifier.size(15.dp)
                )
            }
            IconButton(onClick = onToggleStar, modifier = Modifier.size(36.dp)) {
                Icon(
                    AppIcons.Star,
                    contentDescription = if (data.starred) "取消收藏" else "收藏",
                    tint = if (data.starred) colors.warning else colors.fg3,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

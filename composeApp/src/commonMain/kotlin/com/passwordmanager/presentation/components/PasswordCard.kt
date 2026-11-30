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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.CategoryDefinition
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.LocalAppSkin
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
    onShowPasswordQr: () -> Unit,
    onToggleStar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val skin = LocalAppSkin.current
    val isAnimal = skin.effects.buttonStackShadow != null
    val catColor = data.category?.colorHex?.toComposeColor() ?: colors.fg3

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(if (isAnimal) skin.shapes.card else RoundedCornerShape(16.dp))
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
                .clip(if (isAnimal) RoundedCornerShape(14.dp) else RoundedCornerShape(12.dp))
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

        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                PasswordCardAction(AppIcons.Copy, "复制用户名", colors.fg3, onCopyUsername)
                PasswordCardAction(AppIcons.Lock, "复制密码", colors.fg3, onCopyPassword)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                PasswordCardAction(Icons.Default.QrCode, "生成密码二维码", colors.fg3, onShowPasswordQr)
                PasswordCardAction(
                    icon = AppIcons.Star,
                    description = if (data.starred) "取消收藏" else "收藏",
                    tint = if (data.starred) colors.warning else colors.fg3,
                    onClick = onToggleStar
                )
            }
        }
    }
}

@Composable
private fun PasswordCardAction(icon: ImageVector, description: String, tint: Color, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(36.dp)) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(17.dp))
    }
}

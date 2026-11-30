package com.passwordmanager.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.LocalAppSkin
import kotlinx.coroutines.delay

@Composable
fun AppToast(
    message: String,
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val skin = LocalAppSkin.current
    val isAnimal = skin.effects.buttonStackShadow != null

    LaunchedEffect(visible) {
        if (visible) {
            delay(2000)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(tween(300)) { it } + fadeIn(tween(300)),
        exit = slideOutVertically(tween(300)) { it } + fadeOut(tween(300)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (isAnimal) colors.fg2 else colors.bg,
                modifier = Modifier
                    .clip(if (isAnimal) RoundedCornerShape(18.dp) else RoundedCornerShape(999.dp))
                    .background(if (isAnimal) colors.surface else colors.fg)
                    .then(
                        if (isAnimal) {
                            Modifier.border(
                                width = 2.dp,
                                color = colors.accent,
                                shape = RoundedCornerShape(18.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }
    }
}

package com.passwordmanager.platform

import androidx.compose.runtime.Composable

/**
 * 平台外壳效果：当前皮肤变化时同步系统栏样式（如 Android 状态栏图标明暗）。
 * 在 AppTheme 内容内部调用，保证能读取到当前皮肤。
 */
@Composable
expect fun PlatformChromeEffect()

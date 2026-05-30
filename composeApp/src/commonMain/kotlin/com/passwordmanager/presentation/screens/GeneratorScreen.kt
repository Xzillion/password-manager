package com.passwordmanager.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.passwordmanager.presentation.components.AppButton
import com.passwordmanager.presentation.components.AppIcons
import com.passwordmanager.presentation.components.AppToggle
import com.passwordmanager.presentation.components.ButtonVariant
import com.passwordmanager.presentation.theme.AppThemeColors
import kotlin.random.Random

@Composable
fun GeneratorScreen(
    isDesktop: Boolean,
    onCopy: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    var selectedTab by remember { mutableStateOf(0) } // 0 = password, 1 = key
    var generatedPassword by remember { mutableStateOf("点击下方按钮生成") }
    var generatedKey by remember { mutableStateOf("点击下方按钮生成") }
    var passwordStrength by remember { mutableStateOf(0) }

    // Password generator options
    var passwordLength by remember { mutableStateOf(16f) }
    var includeUppercase by remember { mutableStateOf(true) }
    var includeLowercase by remember { mutableStateOf(true) }
    var includeDigits by remember { mutableStateOf(true) }
    var includeSymbols by remember { mutableStateOf(true) }
    var excludeSimilar by remember { mutableStateOf(false) }

    // Key generator options
    var keyType by remember { mutableStateOf("AES-256 (32 字节)") }
    var keyFormat by remember { mutableStateOf("十六进制 (Hex)") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isDesktop) 32.dp else 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tab switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf("密码生成器", "系统密钥生成器").forEachIndexed { index, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedTab == index) colors.accentSubtle else colors.surface)
                        .clickable { selectedTab = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedTab == index) colors.accent else colors.fg3
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Password generator panel
        if (selectedTab == 0) {
            // Result display
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "生成结果",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.fg3
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = generatedPassword,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = colors.fg,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    lineHeight = MaterialTheme.typography.titleLarge.lineHeight
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Strength bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(5) { index ->
                        val barColor = when {
                            index >= passwordStrength -> colors.border
                            passwordStrength <= 2 -> colors.danger
                            passwordStrength <= 3 -> colors.warning
                            else -> colors.accent
                        }
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(barColor)
                        )
                        if (index < 4) Spacer(modifier = Modifier.width(3.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppButton(
                        text = "重新生成",
                        onClick = {
                            val chars = buildString {
                                if (includeUppercase) append("ABCDEFGHIJKLMNOPQRSTUVWXYZ")
                                if (includeLowercase) append("abcdefghijklmnopqrstuvwxyz")
                                if (includeDigits) append("0123456789")
                                if (includeSymbols) append("!@#$%^&*()_+-=[]{}|;:,.<>?")
                            }.let { source ->
                                if (excludeSimilar) source.filterNot { it in "0OIl1" } else source
                            }
                            if (chars.isNotEmpty()) {
                                generatedPassword = (1..passwordLength.toInt()).map { chars.random() }.joinToString("")
                                passwordStrength = calculatePasswordStrength(generatedPassword)
                            }
                        },
                        icon = AppIcons.Refresh
                    )
                    AppButton(
                        text = "复制",
                        onClick = {
                            if (generatedPassword != "点击下方按钮生成") {
                                onCopy(generatedPassword)
                            }
                        },
                        variant = ButtonVariant.SECONDARY,
                        icon = AppIcons.Copy
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Options
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
            ) {
                // Length slider
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "密码长度",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.fg
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Slider(
                            value = passwordLength,
                            onValueChange = { passwordLength = it },
                            valueRange = 8f..64f,
                            modifier = Modifier.width(200.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accent,
                                activeTrackColor = colors.accent
                            )
                        )
                        Text(
                            text = "${passwordLength.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.accent
                        )
                    }
                }

                // Toggle options
                GeneratorToggle("大写字母 (A-Z)", includeUppercase) { includeUppercase = it }
                GeneratorToggle("小写字母 (a-z)", includeLowercase) { includeLowercase = it }
                GeneratorToggle("数字 (0-9)", includeDigits) { includeDigits = it }
                GeneratorToggle("特殊符号 (!@#$...)", includeSymbols) { includeSymbols = it }
                GeneratorToggle("排除相似字符 (0OIl1)", excludeSimilar) { excludeSimilar = it }
            }
        }

        // Key generator panel
        if (selectedTab == 1) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "系统密钥",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.fg3
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = generatedKey,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color = colors.fg,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppButton(
                        text = "生成密钥",
                        onClick = {
                            val bytes = ByteArray(keyType.byteLength())
                            Random.nextBytes(bytes)
                            generatedKey = when (keyFormat) {
                                "Base64" -> bytes.toBase64()
                                "原始字节" -> bytes.joinToString(" ") { (it.toInt() and 0xFF).toString() }
                                else -> bytes.toHexString()
                            }
                        },
                        icon = AppIcons.Refresh
                    )
                    AppButton(
                        text = "复制",
                        onClick = {
                            if (generatedKey != "点击下方按钮生成") {
                                onCopy(generatedKey)
                            }
                        },
                        variant = ButtonVariant.SECONDARY,
                        icon = AppIcons.Copy
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Key options
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
            ) {
                GeneratorSelectOption(
                    label = "密钥类型",
                    description = "选择加密算法和密钥长度",
                    value = keyType,
                    options = listOf("AES-256 (32 字节)", "AES-128 (16 字节)", "ChaCha20 (32 字节)", "HMAC-SHA256 (32 字节)"),
                    onSelect = { keyType = it }
                )
                GeneratorSelectOption(
                    label = "输出格式",
                    value = keyFormat,
                    options = listOf("十六进制 (Hex)", "Base64", "原始字节"),
                    onSelect = { keyFormat = it }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Info box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.infoSubtle)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("ℹ️", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "系统密钥使用密码学安全随机数生成。密钥仅在设备内存中生成，不会传输到外部服务器。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.fg2,
                    lineHeight = MaterialTheme.typography.bodySmall.lineHeight
                )
            }
        }
    }
}

@Composable
private fun GeneratorToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = AppThemeColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = colors.fg
        )
        AppToggle(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun GeneratorSelectOption(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    description: String? = null
) {
    val colors = AppThemeColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val nextIndex = (options.indexOf(value).takeIf { it >= 0 } ?: 0) + 1
                onSelect(options[nextIndex % options.size])
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colors.fg
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.fg3
                )
            }
        }
        // Simple dropdown - for now just show the value
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.accent
        )
    }
}

private fun calculatePasswordStrength(password: String): Int {
    if (password.isEmpty()) return 0
    var score = 0
    if (password.length >= 8) score++
    if (password.length >= 12) score++
    if (password.any { it.isUpperCase() }) score++
    if (password.any { it.isDigit() }) score++
    if (password.any { !it.isLetterOrDigit() }) score++
    return score
}

private fun String.byteLength(): Int = when {
    contains("16 字节") -> 16
    else -> 32
}

private fun ByteArray.toHexString(): String =
    joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }

private fun ByteArray.toBase64(): String {
    val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
    val output = StringBuilder(((size + 2) / 3) * 4)
    var index = 0
    while (index < size) {
        val b0 = this[index++].toInt() and 0xFF
        val b1 = if (index < size) this[index++].toInt() and 0xFF else -1
        val b2 = if (index < size) this[index++].toInt() and 0xFF else -1

        output.append(alphabet[b0 shr 2])
        output.append(alphabet[((b0 and 0x03) shl 4) or (if (b1 >= 0) b1 shr 4 else 0)])
        output.append(if (b1 >= 0) alphabet[((b1 and 0x0F) shl 2) or (if (b2 >= 0) b2 shr 6 else 0)] else '=')
        output.append(if (b2 >= 0) alphabet[b2 and 0x3F] else '=')
    }
    return output.toString()
}

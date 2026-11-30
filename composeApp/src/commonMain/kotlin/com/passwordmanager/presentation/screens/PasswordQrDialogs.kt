package com.passwordmanager.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.passwordmanager.domain.usecase.PasswordQrPayload
import com.passwordmanager.platform.PasswordQrScanner
import com.passwordmanager.platform.passwordQrDialogProperties
import com.passwordmanager.presentation.components.AppButton
import com.passwordmanager.presentation.components.ButtonVariant
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.LocalAppSkin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import qrcode.raw.QRCodeProcessor
import qrcode.raw.QRCodeRawData
import kotlin.math.floor

@Composable
internal fun ShowPasswordQrDialog(
    loadPassword: suspend () -> String?,
    onDismiss: () -> Unit
) {
    var confirmed by remember { mutableStateOf(false) }
    var matrix by remember { mutableStateOf<QRCodeRawData?>(null) }
    var message by remember { mutableStateOf("二维码包含可还原的密码，请只向接收设备展示。") }
    val currentDismiss by rememberUpdatedState(onDismiss)

    DismissQrOnStop(onDismiss)
    LaunchedEffect(confirmed) {
        if (!confirmed) return@LaunchedEffect
        val password = try {
            loadPassword()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            null
        }
        val payload = password?.let(PasswordQrPayload::encode)
        if (payload == null) {
            message = if (password.isNullOrBlank()) "无法读取这条密码" else "这条密码无法编码为二维码"
            return@LaunchedEffect
        }
        matrix = runCatching { QRCodeProcessor(payload).encode() }.getOrNull()
        if (matrix == null) {
            message = "无法生成二维码。"
            return@LaunchedEffect
        }
        message = "请用另一台设备扫码，二维码将在 60 秒后关闭。"
        delay(60_000)
        currentDismiss()
    }

    PasswordQrDialog("密码二维码", onDismiss) {
        Text(message, color = AppThemeColors.current.fg2)
        matrix?.let { PasswordQrImage(it, Modifier.weight(1f, fill = false)) }
        if (!confirmed) {
            AppButton("显示二维码", { confirmed = true }, Modifier.fillMaxWidth())
        }
        AppButton(
            text = if (confirmed) "关闭" else "取消",
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            variant = ButtonVariant.SECONDARY
        )
    }
}

@Composable
internal fun ScanPasswordQrDialog(
    onPassword: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var message by remember { mutableStateOf("将相机对准另一台设备上的密码二维码。") }
    var cameraFailed by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    DismissQrOnStop(onDismiss)
    PasswordQrDialog("扫描密码二维码", onDismiss) {
        if (!cameraFailed && !finished) {
            PasswordQrScanner(
                modifier = Modifier.weight(1f, fill = false).fillMaxWidth()
                    .heightIn(min = 160.dp, max = 240.dp).aspectRatio(4f / 3f),
                onCode = { value ->
                    val password = PasswordQrPayload.decode(value)
                    when {
                        finished -> true
                        password == null -> {
                            message = "请扫描本应用生成的密码二维码。"
                            false
                        }
                        else -> {
                            finished = true
                            onPassword(password)
                            true
                        }
                    }
                },
                onError = {
                    cameraFailed = true
                    message = it
                }
            )
        }
        Text(message, color = AppThemeColors.current.fg2)
        AppButton("关闭", onDismiss, Modifier.fillMaxWidth(), variant = ButtonVariant.SECONDARY)
    }
}

@Composable
private fun DismissQrOnStop(onDismiss: () -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentDismiss by rememberUpdatedState(onDismiss)
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, currentEvent ->
            if (currentEvent == Lifecycle.Event.ON_STOP) currentDismiss()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
}

@Composable
private fun PasswordQrDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = passwordQrDialogProperties()) {
        Surface(
            shape = LocalAppSkin.current.shapes.dialog,
            color = AppThemeColors.current.bgElevated
        ) {
            Column(
                modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = AppThemeColors.current.fg)
                content()
            }
        }
    }
}

@Composable
private fun PasswordQrImage(matrix: QRCodeRawData, modifier: Modifier) {
    Canvas(
        modifier.widthIn(max = 280.dp).aspectRatio(1f)
            .semantics { contentDescription = "用于离线传输的密码二维码" }
    ) {
        val quietZone = 4
        val module = floor(size.minDimension / (matrix.size + quietZone * 2))
        val origin = floor((size.minDimension - matrix.size * module) / 2)
        drawRect(Color.White)
        matrix.forEachIndexed { row, cells ->
            cells.forEachIndexed { col, cell ->
                if (cell.dark) {
                    drawRect(Color.Black, Offset(origin + col * module, origin + row * module), Size(module, module))
                }
            }
        }
    }
}

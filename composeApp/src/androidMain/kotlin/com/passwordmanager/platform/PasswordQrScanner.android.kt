package com.passwordmanager.platform

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.passwordmanager.MainActivity
import com.journeyapps.barcodescanner.BarcodeView
import com.journeyapps.barcodescanner.CameraPreview
import com.journeyapps.barcodescanner.DefaultDecoderFactory

internal actual fun passwordQrDialogProperties() = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn)

@Composable
internal actual fun PasswordQrScanner(
    modifier: Modifier,
    onCode: (String) -> Boolean,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.mainActivity() }
    val currentError by rememberUpdatedState(onError)
    var granted by remember(context) {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        activity?.requestingQrCameraPermission = false
        granted = allowed
        if (!allowed) currentError("未获得相机权限，请在系统设置中允许后重新扫码。")
    }

    LaunchedEffect(Unit) {
        if (!granted) {
            activity?.requestingQrCameraPermission = true
            permission.launch(Manifest.permission.CAMERA)
        }
    }

    if (!granted) return

    val currentCode by rememberUpdatedState(onCode)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val scanner = remember(context) {
        BarcodeView(context).apply {
            decoderFactory = DefaultDecoderFactory(listOf(BarcodeFormat.QR_CODE))
            addStateListener(object : CameraPreview.StateListener {
                override fun previewSized() {}
                override fun previewStarted() {}
                override fun previewStopped() {}
                override fun cameraClosed() {}
                override fun cameraError(error: Exception) {
                    currentError("无法打开相机，请检查权限或相机是否被占用。")
                }
            })
            decodeContinuous { result ->
                result.text?.let { if (currentCode(it)) stopDecoding() }
            }
        }
    }

    AndroidView(factory = { scanner }, modifier = modifier)
    DisposableEffect(scanner, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> scanner.resume()
                Lifecycle.Event.ON_PAUSE -> scanner.pause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            scanner.stopDecoding()
            scanner.pause()
        }
    }
}

private tailrec fun Context.mainActivity(): MainActivity? = when (this) {
    is MainActivity -> this
    is ContextWrapper -> baseContext.mainActivity()
    else -> null
}

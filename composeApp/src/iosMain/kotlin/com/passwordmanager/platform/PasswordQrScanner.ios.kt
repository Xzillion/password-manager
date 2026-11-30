@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.passwordmanager.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import androidx.compose.ui.window.DialogProperties
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureConnection
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureDeviceInput
import platform.AVFoundation.AVCaptureMetadataOutput
import platform.AVFoundation.AVCaptureMetadataOutputObjectsDelegateProtocol
import platform.AVFoundation.AVCaptureOutput
import platform.AVFoundation.AVCaptureSession
import platform.AVFoundation.AVCaptureVideoPreviewLayer
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.AVMetadataMachineReadableCodeObject
import platform.AVFoundation.AVMetadataObjectTypeQRCode
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.CoreGraphics.CGRectMake
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_queue_create

internal actual fun passwordQrDialogProperties() = DialogProperties()

@Composable
internal actual fun PasswordQrScanner(
    modifier: Modifier,
    onCode: (String) -> Boolean,
    onError: (String) -> Unit
) {
    val currentError by rememberUpdatedState(onError)
    val currentCode by rememberUpdatedState(onCode)
    var granted by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        var active = true
        fun applyPermission(allowed: Boolean) {
            if (!active) return
            granted = allowed
            if (!allowed) currentError("未获得相机权限，请在系统设置中允许后重新扫码。")
        }
        when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
            AVAuthorizationStatusAuthorized -> applyPermission(true)
            AVAuthorizationStatusNotDetermined -> {
                AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { allowed ->
                    dispatch_async(dispatch_get_main_queue()) { applyPermission(allowed) }
                }
            }
            else -> applyPermission(false)
        }
        onDispose { active = false }
    }

    if (!granted) return

    val camera = remember { QrCamera() }
    DisposableEffect(camera) {
        camera.start(
            onCode = { currentCode(it) },
            onError = { currentError("无法打开相机，请检查权限或相机是否被占用。") }
        )
        onDispose { camera.stop() }
    }
    UIKitView(factory = { camera.makePreview() }, modifier = modifier)
}

private class QrCamera {
    private val session = AVCaptureSession()
    private val queue = dispatch_queue_create("com.passwordmanager.qr-camera", null)
    private var onCode: ((String) -> Boolean)? = null
    private var active = false
    private val delegate = object : NSObject(), AVCaptureMetadataOutputObjectsDelegateProtocol {
        override fun captureOutput(
            output: AVCaptureOutput,
            didOutputMetadataObjects: List<*>,
            fromConnection: AVCaptureConnection
        ) {
            for (metadata in didOutputMetadataObjects) {
                val value = (metadata as? AVMetadataMachineReadableCodeObject)?.stringValue ?: continue
                if (onCode?.invoke(value) == true) {
                    onCode = null
                    break
                }
            }
        }
    }

    fun makePreview(): UIView {
        val preview = AVCaptureVideoPreviewLayer(session = session).apply {
            videoGravity = AVLayerVideoGravityResizeAspectFill
        }
        return object : UIView(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
            init {
                layer.addSublayer(preview)
            }

            override fun layoutSubviews() {
                super.layoutSubviews()
                preview.frame = bounds
            }
        }
    }

    fun start(onCode: (String) -> Boolean, onError: () -> Unit) {
        this.onCode = onCode
        active = true
        dispatch_async(queue) {
            if (configure()) {
                session.startRunning()
                if (session.running) return@dispatch_async
            }
            dispatch_async(dispatch_get_main_queue()) { if (active) onError() }
        }
    }

    private fun configure(): Boolean {
        val device = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo) ?: return false
        val input = AVCaptureDeviceInput.deviceInputWithDevice(device, error = null) as? AVCaptureDeviceInput
            ?: return false
        val output = AVCaptureMetadataOutput()
        session.beginConfiguration()
        try {
            if (!session.canAddInput(input) || !session.canAddOutput(output)) return false
            session.addInput(input)
            session.addOutput(output)
            if (AVMetadataObjectTypeQRCode !in output.availableMetadataObjectTypes) return false
            output.setMetadataObjectsDelegate(delegate, queue = dispatch_get_main_queue())
            output.metadataObjectTypes = listOf(AVMetadataObjectTypeQRCode)
            return true
        } finally {
            session.commitConfiguration()
        }
    }

    fun stop() {
        active = false
        onCode = null
        dispatch_async(queue) { session.stopRunning() }
    }
}

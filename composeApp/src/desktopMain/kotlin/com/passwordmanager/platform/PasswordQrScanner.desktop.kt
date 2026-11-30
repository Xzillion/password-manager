package com.passwordmanager.platform

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.DialogProperties
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import java.awt.image.BufferedImage
import java.awt.image.DataBufferByte
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import nu.pattern.OpenCV
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc
import org.opencv.videoio.VideoCapture
import org.opencv.videoio.Videoio

internal actual fun passwordQrDialogProperties() = DialogProperties()

@Composable
internal actual fun PasswordQrScanner(
    modifier: Modifier,
    onCode: (String) -> Boolean,
    onError: (String) -> Unit
) {
    val currentCode by rememberUpdatedState(onCode)
    val currentError by rememberUpdatedState(onError)
    var preview by remember { mutableStateOf<ImageBitmap?>(null) }

    Box(modifier.background(Color.Black)) {
        preview?.let {
            Image(it, contentDescription = "相机预览", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        }
    }

    LaunchedEffect(Unit) {
        try {
            withContext(Dispatchers.IO) {
                OpenCV.loadLocally()
                val camera = VideoCapture()
                val frame = Mat()
                val gray = Mat()
                try {
                    check(camera.open(0))
                    camera.set(Videoio.CAP_PROP_FRAME_WIDTH, 640.0)
                    camera.set(Videoio.CAP_PROP_FRAME_HEIGHT, 480.0)
                    val reader = QRCodeReader()
                    val hints = mapOf(DecodeHintType.TRY_HARDER to true)
                    var lastFrame = TimeSource.Monotonic.markNow()
                    while (isActive) {
                        if (!camera.read(frame) || frame.empty()) {
                            check(lastFrame.elapsedNow() < 5.seconds)
                            delay(50)
                            continue
                        }
                        lastFrame = TimeSource.Monotonic.markNow()
                        Imgproc.cvtColor(frame, gray, Imgproc.COLOR_BGR2GRAY)
                        val image = BufferedImage(frame.cols(), frame.rows(), BufferedImage.TYPE_3BYTE_BGR)
                        frame.get(0, 0, (image.raster.dataBuffer as DataBufferByte).data)
                        val luminance = ByteArray(gray.cols() * gray.rows())
                        gray.get(0, 0, luminance)
                        val source = PlanarYUVLuminanceSource(
                            luminance, gray.cols(), gray.rows(), 0, 0, gray.cols(), gray.rows(), false
                        )
                        val result = try {
                            reader.decode(BinaryBitmap(HybridBinarizer(source)), hints).text
                        } catch (_: ReaderException) {
                            null
                        }
                        val accepted = withContext(Dispatchers.Main) {
                            if (result != null && currentCode(result)) {
                                true
                            } else {
                                preview = image.toComposeImageBitmap()
                                false
                            }
                        }
                        if (accepted) break
                        delay(50)
                    }
                } finally {
                    camera.release()
                    frame.release()
                    gray.release()
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            currentError("无法打开相机，请检查系统相机权限或相机连接。")
        } catch (_: LinkageError) {
            currentError("当前设备不支持相机扫码。")
        }
    }
}

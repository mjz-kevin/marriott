package com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view

import android.content.Context
import android.graphics.PixelFormat
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.FrameLayout
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.common.util.concurrent.ListenableFuture
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.camera.ScanPaymentCardCameraController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import kotlin.coroutines.resume

@Composable
internal fun ScanPaymentCardCameraPreview(
    resultFlow: MutableStateFlow<String>,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    AndroidView(
        factory = { ctx ->
            val preview = PreviewView(ctx)
            val surfaceView = SurfaceView(ctx).apply {
                setZOrderMediaOverlay(true)
                holder.setFormat(PixelFormat.TRANSPARENT)
                holder.addCallback(
                    object : SurfaceHolder.Callback {
                        override fun surfaceCreated(holder: SurfaceHolder) {
                            ScanPaymentCardCameraController.drawOverlay(holder)
                        }

                        override fun surfaceChanged(
                            holder: SurfaceHolder,
                            format: Int,
                            width: Int,
                            height: Int,
                        ) = Unit

                        override fun surfaceDestroyed(holder: SurfaceHolder) = Unit
                    },
                )
            }
            previewView = preview
            FrameLayout(ctx).apply {
                addView(preview, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
                addView(surfaceView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            }
        },
        modifier = modifier.fillMaxSize(),
    )

    LaunchedEffect(lifecycleOwner, previewView) {
        val preview = previewView ?: return@LaunchedEffect
        val cameraExecutor = Executors.newSingleThreadExecutor()
        var cameraProvider: ProcessCameraProvider? = null
        try {
            cameraProvider = ProcessCameraProvider.getInstance(context).awaitProvider(context)
                ?: return@LaunchedEffect
            if (!lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                return@LaunchedEffect
            }
            ScanPaymentCardCameraController.bindCameraUseCases(
                previewView = preview,
                lifecycleOwner = lifecycleOwner,
                lifecycle = lifecycleOwner.lifecycle,
                cameraExecutor = cameraExecutor,
                cameraProvider = cameraProvider,
                resultFlow = resultFlow,
            )
            awaitCancellation()
        } catch (_: CancellationException) {
            // Effect or provider future cancelled during teardown.
        } finally {
            cameraExecutor.shutdown()
            cameraProvider?.unbindAll()
        }
    }
}

private suspend fun ListenableFuture<ProcessCameraProvider>.awaitProvider(
    context: Context,
): ProcessCameraProvider? {
    // Do not cancel the shared ProcessCameraProvider future; ignore late results.
    return when {
        isCancelled -> null
        isDone -> getProviderSafely()
        else -> suspendCancellableCoroutine { continuation ->
            val listener = Runnable {
                if (continuation.isCancelled) return@Runnable
                val provider = getProviderSafely()
                if (continuation.isActive) {
                    continuation.resume(provider)
                }
            }
            addListener(listener, ContextCompat.getMainExecutor(context))
            continuation.invokeOnCancellation {
                // Do not cancel the shared ProcessCameraProvider future; ignore late results.
            }
        }
    }
}

private fun ListenableFuture<ProcessCameraProvider>.getProviderSafely(): ProcessCameraProvider? {
    if (isCancelled) return null
    return try {
        get()
    } catch (_: java.util.concurrent.CancellationException) {
        null
    } catch (e: ExecutionException) {
        if (e.cause is java.util.concurrent.CancellationException) null else throw e
    }
}

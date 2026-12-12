package com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.camera

import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.util.DisplayMetrics
import android.util.Size
import android.view.SurfaceHolder
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.marriott.mrt.v10.core.util.payments.TextAnalyzer
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.ExecutorService
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

object ScanPaymentCardCameraController {

    private const val DESIRED_WIDTH_CROP_PERCENT = 20
    private const val DESIRED_HEIGHT_CROP_PERCENT = 70
    private const val RATIO_4_3_VALUE = 4.0 / 3.0
    private const val RATIO_16_9_VALUE = 16.0 / 9.0
    private const val OVERLAY_BACKGROUND_ALPHA = 140
    private const val SCAN_FRAME_OUTLINE_STROKE_WIDTH = 4f
    private const val SCAN_FRAME_CORNER_RADIUS = 25f
    private const val PERCENT_DIVISOR = 100f
    private const val RECT_TOP_HEIGHT_FACTOR = 0.40f
    private const val RECT_WIDTH_HALF_DIVISOR = 2
    private const val RECT_BOTTOM_HEIGHT_FACTOR = 0.6f

    /**
     * Binds CameraX [Preview] and [ImageAnalysis] to [cameraProvider] for ML Kit text recognition.
     */
    fun bindCameraUseCases(
        previewView: PreviewView,
        lifecycleOwner: LifecycleOwner,
        lifecycle: Lifecycle,
        cameraExecutor: ExecutorService,
        cameraProvider: ProcessCameraProvider,
        resultFlow: MutableStateFlow<String>,
    ) {
        val metrics = DisplayMetrics().also { previewView.display.getRealMetrics(it) }
        val screenAspectRatio = aspectRatio(
            width = metrics.widthPixels,
            height = metrics.heightPixels,
        )
        val rotation = previewView.display.rotation

        val preview = Preview.Builder()
            .setTargetAspectRatio(screenAspectRatio)
            .setTargetRotation(rotation)
            .build()

        val imageAnalyzer = ImageAnalysis.Builder()
            .setTargetResolution(Size(metrics.widthPixels, metrics.heightPixels))
            .setTargetRotation(rotation)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also {
                it.setAnalyzer(
                    cameraExecutor,
                    TextAnalyzer(
                        lifeCycle = lifecycle,
                        result = resultFlow,
                    ),
                )
            }

        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(CameraSelector.LENS_FACING_BACK)
            .build()

        cameraProvider.unbindAll()

        cameraProvider.bindToLifecycle(
            lifecycleOwner = lifecycleOwner,
            cameraSelector = cameraSelector,
            useCases = arrayOf(preview, imageAnalyzer),
        )
        preview.surfaceProvider = previewView.surfaceProvider
    }

    /**
     * Draws a rect onto the Surface area based on desired width and height percentages.
     */
    fun drawOverlay(holder: SurfaceHolder) {
        val canvas = holder.lockCanvas()
        val bgPaint = Paint().apply { alpha = OVERLAY_BACKGROUND_ALPHA }
        canvas.drawPaint(bgPaint)
        val rectPaint = Paint()
        rectPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        rectPaint.style = Paint.Style.FILL
        rectPaint.color = Color.WHITE
        val outlinePaint = Paint()
        outlinePaint.style = Paint.Style.STROKE
        outlinePaint.color = Color.WHITE
        outlinePaint.strokeWidth = SCAN_FRAME_OUTLINE_STROKE_WIDTH
        val surfaceWidth = holder.surfaceFrame.width()
        val surfaceHeight = holder.surfaceFrame.height()

        val cornerRadius = SCAN_FRAME_CORNER_RADIUS
        val rectTop = surfaceHeight * DESIRED_HEIGHT_CROP_PERCENT * RECT_TOP_HEIGHT_FACTOR / PERCENT_DIVISOR
        val rectLeft = surfaceWidth * DESIRED_WIDTH_CROP_PERCENT / RECT_WIDTH_HALF_DIVISOR / PERCENT_DIVISOR
        val rectRight = surfaceWidth * (1 - DESIRED_WIDTH_CROP_PERCENT / RECT_WIDTH_HALF_DIVISOR / PERCENT_DIVISOR)
        val rectBottom = surfaceHeight * (1 - DESIRED_HEIGHT_CROP_PERCENT * RECT_BOTTOM_HEIGHT_FACTOR / PERCENT_DIVISOR)
        val rect = RectF(rectLeft, rectTop, rectRight, rectBottom)

        canvas.drawRoundRect(
            rect,
            cornerRadius,
            cornerRadius,
            rectPaint,
        )

        canvas.drawRoundRect(
            rect,
            cornerRadius,
            cornerRadius,
            outlinePaint,
        )

        holder.unlockCanvasAndPost(canvas)
    }

    private fun aspectRatio(width: Int, height: Int): Int {
        val previewRatio = ln(max(width, height).toDouble() / min(width, height))
        return if (abs(previewRatio - ln(RATIO_4_3_VALUE)) <= abs(previewRatio - ln(RATIO_16_9_VALUE))) {
            AspectRatio.RATIO_4_3
        } else {
            AspectRatio.RATIO_16_9
        }
    }
}

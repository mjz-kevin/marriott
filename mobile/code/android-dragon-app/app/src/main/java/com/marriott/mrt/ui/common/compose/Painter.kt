package com.marriott.mrt.ui.common.compose

import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.VectorDrawable
import android.util.TypedValue
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.util.DeviceUtils

@Composable
fun safePainterResource(
    @DrawableRes resID: Int,
    fallback: () -> Painter = { ColorPainter(color = Color.Transparent) },
): Painter {
    val resources = LocalContext.current.resources

    val validation = remember(resID) {
        runCatching {
            when (val drawable = ResourcesCompat.getDrawable(resources, resID, null)) {
                null -> ValidationResult.Invalid(
                    exception = Resources.NotFoundException("Drawable is null for resID: $resID")
                )

                is VectorDrawable,
                is VectorDrawableCompat,
                is BitmapDrawable -> ValidationResult.Valid

                is LayerDrawable -> if (DeviceUtils.BonvoyBuildConfig.isDebug()) {
                    ValidationResult.Valid
                } else {
                    ValidationResult.ValidWithResult(layerDrawableToPainter(drawable))
                }

                else -> {
                    ValidationResult.Invalid(
                        exception = IllegalArgumentException(
                            "Unsupported drawable type: ${drawable::class.java.simpleName}, " +
                                "intrinsicSize=(${drawable.intrinsicWidth}x${drawable.intrinsicHeight})"
                        ),
                    )
                }
            }
        }.getOrElse { exception ->
            ValidationResult.Invalid(exception)
        }
    }

    return when (validation) {
        ValidationResult.Valid -> painterResource(resID)
        is ValidationResult.ValidWithResult -> validation.result
        is ValidationResult.Invalid -> {
            LaunchedEffect(resID) {
                logResourceError(
                    resources = resources,
                    resID = resID,
                    throwable = validation.exception,
                )
            }
            fallback()
        }
    }
}

private sealed class ValidationResult {
    object Valid : ValidationResult()
    data class ValidWithResult(val result: Painter) : ValidationResult()
    data class Invalid(val exception: Throwable) : ValidationResult()
}

private fun logResourceError(
    resources: Resources,
    resID: Int,
    throwable: Throwable? = null,
) {
    val value = TypedValue()
    runCatching {
        resources.getValue(resID, value, true)
    }

    val throwable = throwable ?: Exception("Resource validation failed for resID: $resID")

    val properties = HashMap<String, Any>()
    properties["resourcePath"] = value.string?.toString().orEmpty()
    properties["message"] = throwable.message.orEmpty()

    CrashReporter.logWarning(
        title = "safePainterResource validation failed",
        properties = properties,
        throwable = throwable,
    )
}

private fun layerDrawableToPainter(layerDrawable: LayerDrawable): Painter {
    val width = layerDrawable.intrinsicWidth.coerceAtLeast(1)
    val height = layerDrawable.intrinsicHeight.coerceAtLeast(1)

    val bitmap = createBitmap(width, height)
    val canvas = Canvas(bitmap)

    layerDrawable.setBounds(0, 0, width, height)
    layerDrawable.draw(canvas)

    return BitmapPainter(bitmap.asImageBitmap())
}

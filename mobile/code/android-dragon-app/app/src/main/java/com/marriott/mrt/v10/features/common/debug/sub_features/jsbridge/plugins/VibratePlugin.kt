package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.JsBridgePlugin
import org.json.JSONObject

@Suppress("MagicNumber")
class VibratePlugin(val context: Context?) : JsBridgePlugin {
    override fun getActionName() = "vibrate"

    override fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit) {
        val style = params.optString("style", "light")

        val (durationMs, amplitude) = when (style) {
            "heavy" -> 80L to 255
            "medium" -> 40L to 128
            else -> 20L to 50
        }

        context?.let { context ->
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, amplitude)
                )
            }
        }
        callback(buildSuccessResult())
    }
}

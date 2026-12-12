package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins

import android.content.Context
import android.os.Build
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.JsBridgePlugin
import org.json.JSONObject

class GetDeviceInfoPlugin(val context: Context?) : JsBridgePlugin {
    override fun getActionName() = "getDeviceInfo"

    override fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit) {
        val appVersion = try {
            context?.packageManager
                ?.getPackageInfo(context.packageName, 0)
                ?.versionName ?: "Unknown"
        } catch (_: Exception) {
            "Unknown"
        }

        val data = JSONObject().apply {
            put("platform", "Android")
            put("systemVersion", Build.VERSION.RELEASE)
            put("deviceModel", Build.MODEL)
            put("appVersion", appVersion)
            put("timestamp", System.currentTimeMillis())
        }
        callback(Result.success(data))
    }
}

package com.marriott.mrt.v10.features.web.base.jsbridge.plugins

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.features.web.WebController
import org.json.JSONObject

class AATrackingPlugin(val analytics: BaseAnalytics?, val webController: WebController) : JsBridgePlugin {

    override fun getActionName() = "aaTracking"

    override fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit) {
        try {
            val eventType = params.optJSONObject("eventType")
            require(eventType != null) { "Missing 'eventType' parameter" }

            val type = eventType.optString("type")
            require(type.isNotEmpty()) { "Missing 'type' parameter" }

            var action: String? = null
            if (type == "action") {
                action = eventType.optString("action")
                require(action.isNotEmpty()) { "Missing 'action' parameter" }
            }

            val pageName = params.optString("pageName")
            require(pageName.isNotEmpty()) { "Missing 'pageName' parameter" }

            val properties = params.optJSONObject("properties")
            val propertiesMap = if (properties != null) {
                properties.keys().asSequence().associateWith { properties.optString(it) }
            } else {
                null
            }

            require(analytics != null) { "Analytics unavailable" }

            analytics.trackForWebTracking(
                type = type,
                actionName = action,
                pageName = pageName,
                params = propertiesMap,
            )
            callback(buildSuccessResult())
        } catch (e: IllegalArgumentException) {
            callback(buildFailedResult(e.message.orEmpty()))
        }
    }
}

package com.marriott.mrt.v10.core.deep_links

import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param
import com.marriott.mrt.v10.core.util.PropertyCodeUtils

object BookingDeeplinkUtils {

    fun normalizeDeeplinkData(deepLinkParams: Map<String, String?>): Map<String, String?> {
        return when (deepLinkParams[Param.FUNCTION_ID]) {
            DeepLinkConstants.Screen.HOTEL_INFO,
            DeepLinkConstants.Screen.SEARCH_OPTIONS,
            DeepLinkConstants.Screen.ROOM_LIST -> {
                val marshaCode = deepLinkParams[Param.MARSHA_CODE]
                PropertyCodeUtils.normalizePropertyCode(marshaCode)
                    ?.lowercase()
                    ?.let { normalizedMarsha ->
                        deepLinkParams.toMutableMap().apply {
                            this[Param.MARSHA_CODE] = normalizedMarsha
                        }
                    }
                    ?: deepLinkParams
            }

            DeepLinkConstants.Screen.MBOP_OFFER -> {
                deepLinkParams.filterKeys { it != Param.MARSHA_CODE }
            }

            else -> deepLinkParams
        }
    }

}

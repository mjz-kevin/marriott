package com.marriott.mrt.v10.features.common.debug.sub_features.demo_video.view_model

import com.marriott.components.generic_adapter.GenericItem

/**
 * State for Demo Video within Debug Menu
 */
data class DemoVideoState(
        val title: String = "Demo Video",
        val videoId: String = "6323472578112",
        val isEducational: Boolean = true,
        val videoContent: List<GenericItem> = emptyList()
)

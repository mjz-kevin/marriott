package com.marriott.mrt.v10.features.common.cn_browse_mode.view_model

sealed class CnBrowseModeEvent {
    data object NavigateBack : CnBrowseModeEvent()
}

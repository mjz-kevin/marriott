package com.marriott.mrt.v10.features.home.inapp_notice

data class HomeNoticeUIState(
    val title: String,
    val content: String,
    val isUrgent: Boolean,
    val ctaCopy: String,
    val ctaDestination: String,
) {
    companion object {
        fun from(item: HomeNoticeItem): HomeNoticeUIState {
            return HomeNoticeUIState(
                title = item.title ?: "",
                content = item.content ?: "",
                isUrgent = isUrgent(item.emergencyLevel),
                ctaCopy = item.ctaCopy ?: "",
                ctaDestination = item.ctaDestination ?: ""
            )
        }

        private fun isUrgent(emergencyLevel: String?): Boolean = HomeNoticeEmergencyLevel.URGENT.level == emergencyLevel
    }
}

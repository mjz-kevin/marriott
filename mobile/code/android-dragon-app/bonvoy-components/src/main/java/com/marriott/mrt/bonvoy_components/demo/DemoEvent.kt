package com.marriott.mrt.bonvoy_components.demo

sealed class DemoEvent {
    data class ShowToast(val message: String) : DemoEvent()
}

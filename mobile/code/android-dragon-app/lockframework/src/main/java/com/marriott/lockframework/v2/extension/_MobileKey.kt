package com.marriott.lockframework.v2.extension

import com.assaabloy.mobilekeys.api.MobileKey

val MobileKey.tripData: List<String> get() = this.label.split("#")

val MobileKey.confirmationNumber: String? get() = this.tripData.firstOrNull()

val MobileKey.roomNumber: String? get() = this.tripData.getOrNull(1)

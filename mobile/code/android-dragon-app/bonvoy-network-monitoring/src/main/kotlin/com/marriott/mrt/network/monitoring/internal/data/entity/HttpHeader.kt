package com.marriott.mrt.network.monitoring.internal.data.entity

import com.google.gson.annotations.SerializedName

data class HttpHeader(
    @SerializedName("name") val name: String,
    @SerializedName("value") val value: String,
)

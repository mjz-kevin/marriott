package com.marriott.mrt.network.monitoring.internal.data.har.log.entry

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.network.monitoring.internal.data.har.log.entry.cache.SecondaryRequest

// https://github.com/ahmadnassri/har-spec/blob/master/versions/1.2.md#cache
// http://www.softwareishard.com/blog/har-12-spec/#cache
internal data class Cache(
        @SerializedName("afterRequest") val afterRequest: SecondaryRequest? = null,
        @SerializedName("beforeRequest") val beforeRequest: SecondaryRequest? = null,
        @SerializedName("comment") val comment: String? = null,
)

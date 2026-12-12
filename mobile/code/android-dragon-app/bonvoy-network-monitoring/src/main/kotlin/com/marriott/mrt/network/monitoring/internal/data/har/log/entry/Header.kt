package com.marriott.mrt.network.monitoring.internal.data.har.log.entry

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpHeader

// https://github.com/ahmadnassri/har-spec/blob/master/versions/1.2.md#headers
// http://www.softwareishard.com/blog/har-12-spec/#headers
internal data class Header(
    @SerializedName("name") val name: String,
    @SerializedName("value") val value: String,
    @SerializedName("comment") val comment: String? = null,
) {
    constructor(header: HttpHeader) : this(
        name = header.name,
        value = header.value,
    )
}

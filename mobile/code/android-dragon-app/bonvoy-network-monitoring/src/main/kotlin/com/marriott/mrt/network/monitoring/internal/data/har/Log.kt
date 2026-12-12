package com.marriott.mrt.network.monitoring.internal.data.har

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpTransaction
import com.marriott.mrt.network.monitoring.internal.data.har.log.Browser
import com.marriott.mrt.network.monitoring.internal.data.har.log.Creator
import com.marriott.mrt.network.monitoring.internal.data.har.log.Entry
import com.marriott.mrt.network.monitoring.internal.data.har.log.Page

// https://github.com/ahmadnassri/har-spec/blob/master/versions/1.2.md#log
// http://www.softwareishard.com/blog/har-12-spec/#log
internal data class Log(
        @SerializedName("version") val version: String = "1.2",
        @SerializedName("creator") val creator: Creator,
        @SerializedName("browser") val browser: Browser? = null,
        @SerializedName("pages") val pages: List<Page>? = null,
        @SerializedName("entries") val entries: List<Entry>,
        @SerializedName("comment") val comment: String? = null,
) {
    constructor(transactions: List<HttpTransaction>, creator: Creator) : this(
        creator = creator,
        entries = transactions.map { Entry(it) },
    )
}

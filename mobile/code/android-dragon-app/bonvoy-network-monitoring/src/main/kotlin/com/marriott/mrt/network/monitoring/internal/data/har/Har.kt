package com.marriott.mrt.network.monitoring.internal.data.har

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpTransaction
import com.marriott.mrt.network.monitoring.internal.data.har.log.Creator

internal data class Har(
        @SerializedName("log") val log: Log,
) {
    constructor(transactions: List<HttpTransaction>, creator: Creator) : this(
            log = Log(transactions, creator),
    )
}

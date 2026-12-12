package com.marriott.mrt.core.network.services.carts.post.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Warning(
    @SerializedName("field") val field: String? = null,
    @SerializedName("message") val message: String? = null,
) : Parcelable

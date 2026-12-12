package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login

import com.google.gson.annotations.SerializedName

data class QuickLoginItem(
        @SerializedName("username")
        val username: String,
        @SerializedName("password")
        val password: String,
        @SerializedName("description")
        val description: String
)

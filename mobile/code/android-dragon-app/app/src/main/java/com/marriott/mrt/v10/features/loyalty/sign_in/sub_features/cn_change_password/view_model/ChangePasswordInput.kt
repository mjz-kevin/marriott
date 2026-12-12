package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ChangePasswordInput(
        val firstName: String,
        val lastName: String,
        val countryCode: String,
        val phone: String,
        val token: String,
        val transactionId: String,
) : Parcelable

package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class LookUpMemberNumberDialogState(
        val countryNameList: List<String> = emptyList(),
        val rewardOrEmail: String = "",
        val firstName: String = "",
        val lastName: String = "",
        val apiError: String? = "",
        val emailErrorMsg: Int? = null,
        val firstNameErrorMsg: Int? = null,
        val lastNameErrorMsg: Int? = null,
        val isSubmitButtonLoading: Boolean = false,
        @StringRes val helpCenterTitle: Int? = null,
        @DrawableRes val helpCenterEndImageIcon: Int? = null
)

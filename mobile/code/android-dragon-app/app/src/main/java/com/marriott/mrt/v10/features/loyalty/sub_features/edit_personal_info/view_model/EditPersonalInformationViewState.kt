package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

/**
 * @property headerNoticeText - Text with dynamic phone number based on locale
 * @property userName - Name of user which is added at the time of joining
 * @property streetAddressLine1 - User Address
 * @property streetAddressLine2 - User Address
 * @property city - City value of the user
 * @property stateCode - State value of the user
 * @property country - Country value of the user
 * @property zipCode - Zipcode value of the user
 * @property userEmail - Email of the user
 * @property userPhoneNumber - Phone number given by user
 * @property userHomePhoneNumber - Home phone number given by user
 * @property userBusinessPhoneNumber - Business phone number given by user
 * @property dateOfBirth - Date of birth given by user
 * @property countryCodeSelectedText - Country code selected by the user
 * @property dialingCountryCodeSelectedValue - Country name selected by the user
 * @property homeCountryCodeSelectedText - Country code selected by the user for home phone
 * @property dialingHomeCountryCodeSelectedValue - Country name selected by the user for home phone
 * @property businessCountryCodeSelectedText - Country code selected by the user for business phone
 * @property dialingBusinessCountryCodeSelectedValue - Country name selected by the user for business phone
 * @property genderArray - Array list of different gender types
 */
data class EditPersonalInformationViewState(
        val headerNoticeText: String = "",
        val userName: String? = "",
        val streetAddressLine1: String = "",
        val streetAddressLine1ErrorMsg: Int? = R.string.text_empty_string,
        val streetAddressLine2: String = "",
        val city: String? = "",
        val cityErrorMsg: Int? = null,
        val stateCode: String? = "",
        val stateName: String? = "",
        val stateErrorMsg: Int? = null,
        val country: String? = "",
        val countryCode: String? = "",
        val zipCode: String = "",
        val codeMsgType: Int = R.string.EDIT_GUEST_INFO_POSTAL_CODE_TITLE,
        val zipCodeErrorMsg: Int? = R.string.text_empty_string,
        val userEmail: String = "",
        val userReEnterEmail: String = "",
        val userEmailErrorMsg: Int? = null,
        val userReEnterEmailErrorMsg: Int? = null,
        val userPhoneNumber: String? = "",
        val userHomePhoneNumber: String? = "",
        val userBusinessPhoneNumber: String? = "",
        val dateOfBirth: String? = "",
        val countryCodeSelectedText: String = "",
        val selectedStateValue: String? = "",
        val dialingCountryCodeSelectedValue: String = "",
        val homeCountryCodeSelectedText: String = "",
        val dialingHomeCountryCodeSelectedValue: String = "",
        val businessCountryCodeSelectedText: String = "",
        val dialingBusinessCountryCodeSelectedValue: String = "",
        val genderArray: ArrayList<String> = arrayListOf(),
        val stateNameSelected: String = "",
        val stateList: List<String?> = emptyList(),
        val isSaveButtonLoading: Boolean = false,
        val customerCarePhoneNumberText: String = "",
        @StringRes val helpCenterTitle: Int? = null,
        @DrawableRes val helpCenterEndImageIcon: Int? = null,
        @StringRes val cancelAndDeleteTitle: Int? = null,
        @StringRes val expirationDateError: Int? = null,
        val expirationDate: String? = null,
        val weddingDate: String? = null,
        val isBirthdayEditable: Boolean = false,
        val userPhoneHint: String? = "",
        val userPhoneErrorMessage: String? = null
)

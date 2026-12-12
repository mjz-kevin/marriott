package com.marriott.mrt.uiautomation.pages.accountpages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface PersonalInformationPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun allFieldRequiredText(): UiObject
    fun customerCareNumberWithText(): UiObject
    fun nameLabel(): UiObject
    fun memberName(): UiObject
    fun streetAddressLabel(): UiObject
    fun editableAddressField1(): UiObject
    fun addressField2Hint(): UiObject
    fun cityLabel(): UiObject
    fun cityField(): UiObject
    fun stateProvinceLabel(): UiObject
    fun stateDropDown(): UiObject
    fun countryLabel(): UiObject
    fun countryDropDown(): UiObject
    fun zipCodeLabel(): UiObject
    fun zipCodeField(): UiObject
    fun emailLabel(): UiObject
    fun emailField(): UiObject
    fun reEnterEmailLabel(): UiObject
    fun reEnterEmailField(): UiObject
    fun mobilePhoneLabel(): UiObject
    fun mobilePhoneDropDown(): UiObject
    fun mobilePhoneTextField(): UiObject
    fun homePhoneLabel(): UiObject
    fun homePhoneDropDown(): UiObject
    fun homePhoneTextField(): UiObject
    fun businessPhoneLabel(): UiObject
    fun businessPhoneDropDown(): UiObject
    fun businessPhoneTextField(): UiObject
    fun dateOfBirtLabel(): UiObject
    fun dateOfBirtLabelField(): UiObject
    fun weddingAnniversaryLabel(): UiObject
    fun weddingAnniversaryDown(): UiObject
    fun genderLabel(): UiObject
    fun genderDropDown(): UiObject
    fun additionalSupportLabel(): UiObject
    fun visitHelpCenterButton(): UiObject
    fun cancelOrDeleteAccountButton(): UiObject
    fun codeVerifiedMessage(): UiObject
    fun codeVerifiedMessageCancelButton(): UiObject
    fun saveButton(): UiObject
    fun pageScroll(): UiScrollable

}
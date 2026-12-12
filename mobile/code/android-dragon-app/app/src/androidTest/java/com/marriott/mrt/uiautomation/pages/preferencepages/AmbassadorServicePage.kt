package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable

interface AmbassadorServicePage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun sectionHeaderText(text: String): UiObject
    fun radioButton(instance: Int): UiObject
    fun checkBox(instance: Int): UiObject
    fun emailRadioButtonText(): UiObject
    fun phoneRadioButtonText(): UiObject
    fun bothRadioButtonText(): UiObject
    fun noContactRadioButtonText(): UiObject
    fun morningCheckBoxText(): UiObject
    fun afternoonCheckBoxText(): UiObject
    fun eveningCheckBoxText(): UiObject
    fun businessTravelTab(): UiObject
    fun leisureTravelTab(): UiObject
    fun hotelsLogo(instance: Int): UiObject
    fun saveButton(): UiObject
    fun pageScroll(): UiScrollable

}
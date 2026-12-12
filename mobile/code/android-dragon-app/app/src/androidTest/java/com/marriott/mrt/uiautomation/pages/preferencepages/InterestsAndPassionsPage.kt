package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface InterestsAndPassionsPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageSubTitle(): UiObject
    fun spaButton(): UiObject
    fun golfButton(): UiObject
    fun activitiesButton(): UiObject
    fun hobbyButton(): UiObject
    fun fitnessButton(): UiObject

}
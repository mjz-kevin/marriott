package com.marriott.mrt.uiautomation.pages.preferencepages

import androidx.test.uiautomator.UiObject

interface AmbassadorExperiencesPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun pageSubTitle(): UiObject
    fun sportsLabel(): UiObject
    fun selectableButton(text: String): UiObject
    fun musicLabel(): UiObject
    fun otherEventsLabel(): UiObject
    fun saveButton(): UiObject
}
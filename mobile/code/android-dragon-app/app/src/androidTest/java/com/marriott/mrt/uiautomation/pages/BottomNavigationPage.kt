package com.marriott.mrt.uiautomation.pages

import androidx.test.uiautomator.UiObject

interface BottomNavigationPage {

    fun homeButton(): UiObject
    fun bookButton(): UiObject
    fun tripsButton(): UiObject
    fun wishlistButton(): UiObject
    fun accountButton(): UiObject

}
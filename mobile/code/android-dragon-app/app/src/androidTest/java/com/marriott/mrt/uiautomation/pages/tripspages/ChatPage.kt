package com.marriott.mrt.uiautomation.pages.tripspages

import androidx.test.uiautomator.UiObject

interface ChatPage {
    fun backButton(): UiObject
    fun pageTitle(): UiObject
    fun noChatImage(): UiObject
    fun noExistingChatText(): UiObject
    fun noChatDescription(): UiObject
}
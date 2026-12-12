package com.marriott.mrt.uiautomation.pageimpl.tripspagesimpl

import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.pages.tripspages.ChatPage

class ChatPageImpl : ChatPage {

    override fun backButton(): UiObject {
        return findElementByRId("backButton")
    }

    override fun pageTitle(): UiObject {
        return findElementByRId("pageTitle")
    }

    override fun noChatImage(): UiObject {
        return findElementByRId("noChatImage")
    }

    override fun noExistingChatText(): UiObject {
        return findElementByRId("noChatText")
    }

    override fun noChatDescription(): UiObject {
        return findElementByRId("noChatDescription")
    }
}
package com.marriott.mrt.uiautomation.tests.tripspagetests

import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.tripspagesimpl.ChatPageImpl
import com.marriott.mrt.uiautomation.pageimpl.tripspagesimpl.TripsPageImpl
import com.marriott.mrt.uiautomation.pages.tripspages.ChatPage
import com.marriott.mrt.uiautomation.pages.tripspages.TripsPage
import org.junit.Assert
import org.junit.Test

class ChatPageTests : Flows() {

    @Test
    fun chatPage_elementVerification() {

        accessNewUserAccountStub()
        tripsScreenAccessAsSignedInUser(newUser, idPhrase1)
        val trips: TripsPage = TripsPageImpl()
        trips.pageTitle().waitForExists(2000)
        trips.chatButton().click()
        val chatPage: ChatPage = ChatPageImpl()
        //
        Assert.assertTrue(chatPage.pageTitle().waitForExists(3000))
        Assert.assertTrue(chatPage.backButton().exists())
        Assert.assertTrue(chatPage.noChatImage().exists())
        Assert.assertTrue(chatPage.noExistingChatText().exists())
        Assert.assertTrue(chatPage.noChatDescription().exists())

    }
}
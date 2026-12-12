package com.marriott.mrt.uiautomation.tests.accountpagetests

import org.junit.Assert
import com.marriott.mrt.uiautomation.helper.Flows
import com.marriott.mrt.uiautomation.pageimpl.BottomNavigationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.SignedOutPageImpl
import com.marriott.mrt.uiautomation.pages.BottomNavigationPage
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.SignedOutPage
import org.junit.Test

class AccountHubPageTests : Flows() {

    @Test
    fun accountHub_platinumUser_elementVerification() {
        accessPlatinumUserAccountStub()
        accountHubPageAccessAsSignedInUser(platinumUser, idPhrase1)

        // Verify the elements in the header
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        Assert.assertTrue(accountHubPage.memberName().text == "Yu Lilianna")
        Assert.assertTrue(accountHubPage.enrollmentDate().exists())
        Assert.assertTrue(accountHubPage.profileHubButton().exists())
        Assert.assertTrue(accountHubPage.qrCodeButton().exists())

        // Verify Arc Tile Elements
        Assert.assertTrue(accountHubPage.statusImage().exists())
        Assert.assertTrue(accountHubPage.yourLevelButton().exists())
        Assert.assertTrue(accountHubPage.memberStatusText().text == ("尊贵白金卡会员"))
        Assert.assertTrue(
                accountHubPage.exclusiveBenefitButton().text == ("您可享受16项专项礼遇")
        )

        // waiting for the animation to finish and asserting the value
        if (accountHubPage.numberOfNights().text == "55") {
            Assert.assertTrue(accountHubPage.numberOfNights().text == "55")
        } else {
            Thread.sleep(3000)
            Assert.assertTrue(accountHubPage.numberOfNights().text == "55")
        }
        Assert.assertTrue(accountHubPage.nightsThisYearButton().exists())
        // Arc dot information
        accountHubPage.numberOfNights().click()
        Assert.assertTrue(accountHubPage.dotLevelInformation("银").waitForExists(1000))
        Assert.assertTrue(accountHubPage.dotLevelInformation("金").exists())
        Assert.assertTrue(accountHubPage.dotLevelInformation("白金").exists())
        Assert.assertTrue(accountHubPage.dotLevelInformation("钛金").exists())
        Thread.sleep(5000) // Waiting for the dot level to disappear
        Assert.assertFalse(accountHubPage.dotLevelInformation("银").exists())
        Assert.assertFalse(accountHubPage.dotLevelInformation("金").exists())
        Assert.assertFalse(accountHubPage.dotLevelInformation("白金").exists())
        Assert.assertFalse(accountHubPage.dotLevelInformation("钛金").exists())

        // Quick Access Section
        Assert.assertTrue(accountHubPage.quickAccessAccountActivityButton().exists())
        Assert.assertTrue(accountHubPage.quickAccessMyRewardsButton().exists())
        Assert.assertTrue(accountHubPage.quickAccessMyTripsButton().exists())
        Assert.assertTrue(accountHubPage.quickAccessWishlistButton().exists())
        Assert.assertTrue(accountHubPage.quickAccessCustomerSupportButton().exists())
        Assert.assertTrue(accountHubPage.quickAccessButtonText("账户活动").exists())
        Assert.assertTrue(accountHubPage.quickAccessButtonText("我的礼赏").exists())
        Assert.assertTrue(accountHubPage.quickAccessButtonText("我的行程").exists())
        Assert.assertTrue(accountHubPage.quickAccessButtonText("愿望清单").exists())
        Assert.assertTrue(accountHubPage.quickAccessButtonText("客户支持").exists())

        // Points Carousel Section // CNAPP-433
        accountHubPage.tapDismissIfExist()
        Assert.assertTrue(accountHubPage.pointsBalanceLabel().exists())
        Assert.assertTrue(accountHubPage.pointExpirationDate().waitForExists(5000))
        Assert.assertTrue(accountHubPage.pointExpirationDate().text == "2028年8月01日到期")
        Assert.assertTrue(accountHubPage.pointsTotalBalance().exists())
        Assert.assertTrue(accountHubPage.earnPoint("赚取积分").exists())
        Assert.assertTrue(accountHubPage.redeemPoints("兑换积分").exists())
        Assert.assertTrue(accountHubPage.buyGiftPoints("购买和送出积分").exists())
        accountHubPage.pointsScrollWindow().setAsHorizontalList().scrollToEnd(3)
        Assert.assertTrue(accountHubPage.transferPoints("转移积分").waitForExists(1000))

    }

    @Test
    fun accountHub_silverUser_elementVerification() {
        accessSilverUserAccountStub()
        accountHubPageAccessAsSignedInUser(silverUser, idPhrase1)
        // Verify the elements in the header
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        Assert.assertTrue(accountHubPage.memberName().exists())
        Assert.assertTrue(accountHubPage.enrollmentDate().exists())
        Assert.assertTrue(accountHubPage.profileHubButton().exists())
        Assert.assertTrue(accountHubPage.qrCodeButton().exists())

        Assert.assertTrue(accountHubPage.statusImage().exists())
        Assert.assertTrue(accountHubPage.yourLevelButton().exists())
        Assert.assertTrue(accountHubPage.memberStatusText().text == ("尊贵银卡会员"))
        Assert.assertTrue(
                accountHubPage.exclusiveBenefitButton().text == ("您可享受9项专项礼遇")
        )

    }

    @Test
    fun accountHub_goldUser_elementVerification() {
        accessGoldUserAccountStub()
        accountHubPageAccessAsSignedInUser(goldUser, idPhrase1)
        // Verify the elements in the header
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        Assert.assertTrue(accountHubPage.memberName().exists())
        Assert.assertTrue(accountHubPage.enrollmentDate().exists())
        Assert.assertTrue(accountHubPage.profileHubButton().exists())
        Assert.assertTrue(accountHubPage.qrCodeButton().exists())

        Assert.assertTrue(accountHubPage.statusImage().exists())
        Assert.assertTrue(accountHubPage.yourLevelButton().exists())
        Assert.assertTrue(accountHubPage.memberStatusText().text == ("尊贵金卡会员"))
        Assert.assertTrue(
                accountHubPage.exclusiveBenefitButton().text == ("您可享受12项专项礼遇")
        )

    }

    @Test
    fun accountHub_titaniumUSer_elementVerification() {
        accessTitaniumUserAccountStub()
        accountHubPageAccessAsSignedInUser(titaniumUser, idPhrase1)

        // Verify the elements in the header
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        Assert.assertTrue(accountHubPage.memberName().exists())
        Assert.assertTrue(accountHubPage.enrollmentDate().exists())
        Assert.assertTrue(accountHubPage.profileHubButton().exists())
        Assert.assertTrue(accountHubPage.qrCodeButton().exists())

        Assert.assertTrue(accountHubPage.statusImage().exists())
        Assert.assertTrue(accountHubPage.yourLevelButton().exists())
        Assert.assertTrue(accountHubPage.memberStatusText().text == ("尊贵钛金卡会员"))
        Assert.assertTrue(
                accountHubPage.exclusiveBenefitButton().text == ("您可享受18项专项礼遇")
        )

    }

    @Test
    fun accountHub_ambassadorUser_elementVerification() {
        accessAmbassadorUserAccountStub()
        accountHubPageAccessAsSignedInUser(ambassadorUser, idPhrase2)
        // Verify the elements in the header
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        accountHubPage.closeNotificationWindowIfExist()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        Assert.assertTrue(accountHubPage.memberName().exists())
        Assert.assertTrue(accountHubPage.enrollmentDate().exists())
        Assert.assertTrue(accountHubPage.profileHubButton().exists())
        Assert.assertTrue(accountHubPage.qrCodeButton().exists())

        Assert.assertTrue(accountHubPage.statusImage().exists())
        Assert.assertTrue(accountHubPage.yourLevelButton().exists())
        Assert.assertTrue(accountHubPage.memberStatusText().text == ("尊贵大使会员"))
        Assert.assertTrue(
                accountHubPage.exclusiveBenefitButton().text == ("您可享受20项专项礼遇")
        )

    }

    @Test
    fun accountHub_newUser_elementVerification() {
        accessNewUserAccountStub()
        accountHubPageAccessAsSignedInUser(newUser, idPhrase1)

        // Verify the elements in the header
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.memberName().waitForExists(5000))
        Assert.assertTrue(accountHubPage.memberName().text == "Rambo John")
        Assert.assertTrue(accountHubPage.enrollmentDate().text == ("会籍始于2025年5月"))
        Assert.assertTrue(accountHubPage.profileHubButton().exists())
        Assert.assertTrue(accountHubPage.qrCodeButton().exists())

        Assert.assertTrue(accountHubPage.noStayAnimatedImage().waitForExists(4000))
        Assert.assertTrue(accountHubPage.statusImage().exists())
        Assert.assertTrue(accountHubPage.yourLevelButton().exists())
        Assert.assertTrue(accountHubPage.memberStatusText().text == ("会员"))
        Assert.assertTrue(
                accountHubPage.exclusiveBenefitButton().text == ("您可享受6项专项礼遇")
        )
        Assert.assertTrue(accountHubPage.noStayText().text == ("预订住宿，赚取积分兑换酒店房晚。"))

        // Quick Access Section
        Assert.assertTrue(accountHubPage.quickAccessAccountActivityButton().exists())
        Assert.assertTrue(accountHubPage.quickAccessMyRewardsButton().exists())
        Assert.assertTrue(accountHubPage.quickAccessMyTripsButton().exists())
        Assert.assertTrue(accountHubPage.quickAccessWishlistButton().exists())
        Assert.assertTrue(accountHubPage.quickAccessCustomerSupportButton().exists())
        Assert.assertTrue(accountHubPage.quickAccessButtonText("账户活动").exists())
        Assert.assertTrue(accountHubPage.quickAccessButtonText("我的礼赏").exists())
        Assert.assertTrue(accountHubPage.quickAccessButtonText("我的行程").exists())
        Assert.assertTrue(accountHubPage.quickAccessButtonText("愿望清单").exists())
        Assert.assertTrue(accountHubPage.quickAccessButtonText("客户支持").exists())

    }

    @Test
    fun accountHub_loggedOutUser() {
        homeScreenAccessAsSignedOutUser()
        val bottomNav: BottomNavigationPage = BottomNavigationPageImpl()
        bottomNav.accountButton().click()
        val signedOutPage: SignedOutPage = SignedOutPageImpl()
        signedOutPage.titleText().waitForExists(4000)

        Assert.assertTrue(signedOutPage.titleText().text == ("即时满足"))
        Assert.assertTrue(
                signedOutPage.subTitleText().text == ("会员可以保存个人偏好，预订速度更快，并享优惠房价。")
        )
        Assert.assertTrue(signedOutPage.signInButton().exists())
        Assert.assertTrue(signedOutPage.joinMarriottButton().exists())
        Assert.assertTrue(signedOutPage.animationWindow().exists())

    }
}

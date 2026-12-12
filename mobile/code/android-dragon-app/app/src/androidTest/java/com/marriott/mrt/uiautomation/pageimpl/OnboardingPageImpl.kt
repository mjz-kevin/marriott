package com.marriott.mrt.uiautomation.pageimpl

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.R
import com.marriott.mrt.uiautomation.helper.BasePage
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.helper.findScrollableElementByResourceId
import com.marriott.mrt.uiautomation.helper.findScrollableElementByResourceIdAndInstance
import com.marriott.mrt.uiautomation.pages.OnboardingPage

class OnboardingPageImpl : OnboardingPage, BasePage() {

    override fun skipButton(): UiObject {
        return findElementByResourceId("onboarding_recipe_b_skip_text_view")
    }

    override fun onBoardingImage(): UiObject {
        return findElementByResourceId("animation_view")
    }

    override fun onBoardingTitle(): UiObject {
        return findElementByResourceId("onboarding_title_text_view")
    }

    override fun onBoardingSubTitle(): UiObject {
        return findElementByResourceId("onboarding_sub_title_text_view")
    }

    override fun carouselIndicator(): UiObject {
        return findElementByResourceId("onboarding_recipe_b_carousel_indicator")
    }

    override fun joinNowBtn(): UiObject {
        return findElementByResourceId("onboarding_recipe_b_join_now_button_text_view")
    }

    override fun signInButton(): UiObject {
        return findElementByResourceId("onboarding_recipe_b_sign_in_button_text_view")
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("onboarding_recipe_b_recycler_view").setAsHorizontalList()
    }

    override fun swipeLeft() {
        onView(withId(R.id.onboarding_recipe_b_recycler_view))
                .perform(ViewActions.swipeLeft())
    }

    override fun agreeConsentButton(): UiObject {
        return findElementByText("我同意")
    }

    override fun disagreeConsentButton(): UiObject {
        return findElementByText("我不同意")
    }

    override fun clickAgreeConsentIfDisplayed() {
        if (agreeConsentButton().waitForExists(15000))
            agreeConsentButton().click()
    }

    override fun clickDisagreeConsentIfDisplayed() {
        if (disagreeConsentButton().waitForExists(15000))
            disagreeConsentButton().click()
    }

    override fun enterBrowseModeButton(): UiObject {
        return findElementByText( "进入浏览模式")
    }

    override fun agreeMarriottPolicyButton(): UiObject {
        return findElementByText("同意万豪政策")
    }

    override fun browseModeSearchBar(): UiObject {
        return findElementByText("下次想去哪儿？")
    }

    override fun browseModeMemberBenefit(): UiObject {
        return findElementByText("会员礼遇")
    }

    override fun browseModeMemberBenefitButton(): UiObject {
        return findElementByResourceId("quick_action_card_view")
    }

    override fun browseModeSignInButton(): UiObject {
        return findElementByResourceId("browse_mode_sign_in_secondary_button")
    }

    override fun browseModeJoinButton(): UiObject {
        return findElementByResourceId("browse_mode_join_primary_button")
    }

    override fun browseModeBrandInfo(): UiObject {
        return findElementByResourceId("member_benefit_title_text_view")
    }

    override fun browseModeFirstBrand(): UiObject {
        return findElementByResourceId("list_search_results_filter_brand_tile_root_view")
    }

    override fun browseModePageScroll(): UiScrollable {
        return findScrollableElementByResourceId("cn_browse_recycler_view")
    }

    override fun browseModeFloatingMessage(): UiObject {
        return findElementByText("请同意隐私政策后查看更多精彩内容。")
    }

    override fun browseModeFloatingMessageAgreeButton(): UiObject {
        return findElementByText("同意")
    }

    override fun welcomeNudge(): UiObject {
        return findElementByText("开启无限精彩体验")
    }

    override fun privatePolicyAlertTitle(): UiObject {
        return findElementByText("温馨提示")
    }

    override fun privatePolicyAlertContent(): UiObject {
        return findElementByText("您需同意我们的《使用条款》及《万豪集团中国大陆隐私声明》（合称“万豪政策”）才能使用该应用程序的完整功能。若您不同意万豪政策，您仍然可以使用该应用程序的浏览模式。")
    }

    override fun browseModeBrandLuxury(): UiObject {
        return findElementByText("奢华")
    }

    override fun browseModeBrandLuxuryScroll(): UiScrollable {
        return findScrollableElementByResourceIdAndInstance("brands_recycler_view", instance = 0).setAsHorizontalList()
    }

    override fun browseModeBrandPremium(): UiObject {
        return findElementByText("高端")
    }

    override fun browseModeBrandPremiumScroll(): UiScrollable {
        return findScrollableElementByResourceIdAndInstance("brands_recycler_view", instance = 1).setAsHorizontalList()
    }

    override fun browseModeBrandSelectCollections(): UiObject {
        return findElementByText("精选")
    }

    override fun browseModeBrandSelectCollectionsScroll(): UiScrollable {
        return findScrollableElementByResourceIdAndInstance("brands_recycler_view", instance = 2).setAsHorizontalList()
    }

    override fun browseModeBrandLongStays(): UiObject {
        return findElementByText("长住")
    }

    override fun browseModeBrandLongStaysScroll(): UiScrollable{
        return findScrollableElementByResourceIdAndInstance("brands_recycler_view", instance = 3).setAsHorizontalList()
    }
}

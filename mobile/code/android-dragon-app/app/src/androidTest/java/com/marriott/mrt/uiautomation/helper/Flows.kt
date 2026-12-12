package com.marriott.mrt.uiautomation.helper

import com.marriott.mrt.uiautomation.pageimpl.BottomNavigationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.HomePageImpl
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPageImpl
import com.marriott.mrt.uiautomation.pageimpl.OnboardingPhase1PageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.AccountHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.PersonalInformationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.accountpagesimpl.ProfileHubPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.CalenderPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.DestinationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.hoteldetailpageimpl.HotelDetailsPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RateListPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.ReviewReservationPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomListPageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.RoomPreferencePageImpl
import com.marriott.mrt.uiautomation.pageimpl.bookingpagesimpl.SearchResultPageImpl
import com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl.PreferencePageImpl
import com.marriott.mrt.uiautomation.pageimpl.signinpagesimpl.SignInPageImpl
import com.marriott.mrt.uiautomation.pages.BottomNavigationPage
import com.marriott.mrt.uiautomation.pages.HomePage
import com.marriott.mrt.uiautomation.pages.OnboardingPage
import com.marriott.mrt.uiautomation.pages.OnboardingPhase1Page
import com.marriott.mrt.uiautomation.pages.accountpages.AccountHubPage
import com.marriott.mrt.uiautomation.pages.accountpages.PersonalInformationPage
import com.marriott.mrt.uiautomation.pages.accountpages.ProfileHubPage
import com.marriott.mrt.uiautomation.pages.bookingpages.CalenderPage
import com.marriott.mrt.uiautomation.pages.bookingpages.DestinationPage
import com.marriott.mrt.uiautomation.pages.hoteldetailpages.HotelDetailsPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RateListPage
import com.marriott.mrt.uiautomation.pages.bookingpages.ReviewReservationPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomListPage
import com.marriott.mrt.uiautomation.pages.bookingpages.RoomPreferencePage
import com.marriott.mrt.uiautomation.pages.bookingpages.SearchResultPage
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePage
import com.marriott.mrt.uiautomation.pages.signinpages.SignInPage
import org.junit.Assert


open class Flows : BaseTest() {
    val silverUser = "522021080"
    val goldUser = "525860336"
    val titaniumUser = "525235638"
    val ambassadorUser = "526964228"
    val platinumUser = "523301614"
    val newUser = "607329002"
    val newGold = "620212516"
    val idPhrase1 = "Marriott#1"
    val idPhrase2 = "Marriott@123"


    fun accountHubPageAccessAsSignedInUser(accountNo: String, password: String) {
        homeScreenAccessAsSignedInUser(accountNo, password)
        val bottomNavigation: BottomNavigationPage = BottomNavigationPageImpl()
        bottomNavigation.accountButton().waitForExists(5000)
        bottomNavigation.accountButton().click()
        val accountHub: AccountHubPage = AccountHubPageImpl()
        accountHub.closeNotificationWindowIfExist()
    }

    fun personalInfoPageAccessAsSignedInUser(accountNo: String, password: String) {
        personalInfoPageStub()
        accountHubPageAccessAsSignedInUser(accountNo, password)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        Assert.assertTrue(accountHubPage.profileHubButton().waitForExists(2000))
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.personalInfo().click()
        val personalInfo: PersonalInformationPage = PersonalInformationPageImpl()
        Assert.assertTrue(personalInfo.pageTitle().waitForExists(5000))
    }

    fun preferencePageAccessAsSignedInUser(accountNo: String, password: String) {
        accountHubPageAccessAsSignedInUser(accountNo, password)
        val accountHubPage: AccountHubPage = AccountHubPageImpl()
        accountHubPage.memberName().waitForExists(10000)
        accountHubPage.profileHubButton().click()
        val profileHub: ProfileHubPage = ProfileHubPageImpl()
        profileHub.preference().waitForExists(3000)
        profileHub.preference().click()
        val preference: PreferencePage = PreferencePageImpl()
        preference.communication().waitForExists(3000)
    }

    fun tripsScreenAccessAsSignedInUser(accountNo: String, password: String) {
        homeScreenAccessAsSignedInUser(accountNo, password)
        val bottomNavigation: BottomNavigationPage = BottomNavigationPageImpl()
        bottomNavigation.tripsButton().click()
    }

    fun homeScreenAccessAsSignedOutUser() {
        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(25000)
        onboardingPage.skipButton().click()
        val onboardingPhase1Page: OnboardingPhase1Page = OnboardingPhase1PageImpl()
        onboardingPhase1Page.continueAsGuestButton().waitForExists(2000)
        onboardingPhase1Page.continueAsGuestButton().click()
        val bottomNavigation: BottomNavigationPage = BottomNavigationPageImpl()
        bottomNavigation.homeButton().waitForExists(2000)
    }

    fun homeScreenAccessAsSignedInUser(accountNo: String, password: String) {
        val onboardingPage: OnboardingPage = OnboardingPageImpl()
        onboardingPage.clickAgreeConsentIfDisplayed()
        onboardingPage.signInButton().waitForExists(25000)
        onboardingPage.signInButton().click()
        val signInPage: SignInPage = SignInPageImpl()
        signInPage.emailField().waitForExists(8000)
        signInPage.emailField().setText(accountNo)
        signInPage.passwordField().setText(password)
        signInPage.signInButton().click()
        val homePage: HomePage = HomePageImpl()
        homePage.closeNotificationIfExist()
        homePage.closeMfaNotificationIfExist()
    }

    fun rateListPageAccessAsSignedOutUser() {
        searchResultPageAccessAsSignedOutUser()
        val searchResultPage: SearchResultPage = SearchResultPageImpl()
        searchResultPage.selectPriceOrViewRoomsButton()
        //
        val roomList: RoomListPage = RoomListPageImpl()
        roomList.tryAgainButton().waitUntilGone(5000)
        roomList.roomTileRoomName(0).waitForExists(7000)
        roomList.roomTileRoomName(0).dragTo(roomList.backButton(), 2)
        roomList.roomTileViewRatesButton(0).waitForExists(1000)
        roomList.roomTileViewRatesButton(0).click()

    }

    fun rateListPageAccessAsSignedInUser(accountNo: String, password: String) {
        searchResultPageAccessAsSignedInUser(accountNo, password)
        val searchResultPage: SearchResultPage = SearchResultPageImpl()
        searchResultPage.selectPriceOrViewRoomsButton()
        val roomList: RoomListPage = RoomListPageImpl()
        roomList.tryAgainButton().waitUntilGone(5000)
        roomList.roomTileRoomName(0).waitForExists(9000)
        roomList.roomTileRoomName(0).dragTo(roomList.backButton(), 2)
        roomList.roomTileViewRatesButton(0).waitForExists(1000)
        roomList.roomTileViewRatesButton(0).click()

    }

    fun roomListPageAccessAsSignedInUser(accountNo: String, password: String) {
        searchResultPageAccessAsSignedInUser(accountNo, password)
        val searchResultPage: SearchResultPage = SearchResultPageImpl()
        searchResultPage.selectPriceOrViewRoomsButton()
        val roomList: RoomListPage = RoomListPageImpl()
        roomList.roomTileRoomName(0).waitForExists(9000)
    }

    fun reviewReservationAccessAsSignedInUser(accountNo: String, password: String) {
        rateListPageAccessAsSignedInUser(accountNo, password)
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(4000)
        rateListPage.selectButton(0).click()
        val reviewReservation: ReviewReservationPage = ReviewReservationPageImpl()
        reviewReservation.summeryChargesTotalValue().waitForExists(9000)
    }

    fun roomPreferenceAccessAsSignedInUser(accountNo: String, password: String) {
        rateListPageAccessAsSignedInUser(accountNo, password)
        val rateListPage: RateListPage = RateListPageImpl()
        rateListPage.selectButton(0).waitForExists(9000)
        rateListPage.selectButton(0).click()
        val reviewReservation: ReviewReservationPage = ReviewReservationPageImpl()
        reviewReservation.summeryChargesTotalValue().waitForExists(9000)
        reviewReservation.pageScroll().scrollToEnd(6)
        reviewReservation.preferenceAndAccessibilityButton().waitForExists(2000)
        reviewReservation.bookNowButtonText().waitForExists(9000)
        Thread.sleep(2000)
        reviewReservation.preferenceAndAccessibilityButton().click()
        val preference: RoomPreferencePage = RoomPreferencePageImpl()
        preference.pageTitle().waitForExists(5000)
    }

    fun searchResultPageAccessAsSignedOutUser() {
        homeScreenAccessAsSignedOutUser()
        val homePage : HomePage = HomePageImpl()
        Assert.assertTrue(homePage.currentLocation().waitForExists(10000))
        homePage.currentLocation().click()
        val destinationPage : DestinationPage = DestinationPageImpl()
        destinationPage.pageTitle().waitForExists(3000)
        destinationPage.searchField().setText("Los Angeles")
        destinationPage.locationSuggestion(0).waitForExists(5000)
        destinationPage.locationSuggestion(0).click()
        homePage.bookingStartDate().waitForExists(3000)
        homePage.bookingStartDate().click()
        // Select a date ahead in future
        val calender: CalenderPage = CalenderPageImpl()
        calender.continueBookingButton().waitForExists(5000)
        calender.continueBookingButton().click()
        // find hotel
        homePage.findHotelButton().waitForExists(4000)
        homePage.findHotelButton().click()
        // wait for search result
        val searchResultPage: SearchResultPage = SearchResultPageImpl()
        searchResultPage.searchGrabBar().waitForExists(15000)

    }

    fun searchResultPageAccessAsSignedInUser(accountNo: String, password: String) {
        homeScreenAccessAsSignedInUser(accountNo, password)
        val homePage : HomePage = HomePageImpl()
        homePage.currentLocation().waitForExists(9000)
        homePage.currentLocation().click()
        val destinationPage : DestinationPage = DestinationPageImpl()
        destinationPage.pageTitle().waitForExists(3000)
        destinationPage.searchField().setText("Los Angeles")
        destinationPage.locationSuggestion(0).waitForExists(5000)
        Thread.sleep(4000)
        destinationPage.locationSuggestion(0).click()
        homePage.bookingStartDate().waitForExists(3000)
        homePage.bookingStartDate().click()
        // Select a date ahead in future
        val calender: CalenderPage = CalenderPageImpl()
        calender.continueBookingButton().waitForExists(5000)
        calender.continueBookingButton().click()
        // find hotel
        homePage.findHotelButton().waitForExists(4000)
        homePage.findHotelButton().click()
        // wait for search result
        val searchResultPage: SearchResultPage = SearchResultPageImpl()
        searchResultPage.searchGrabBar().waitForExists(15000)

    }

    fun hotelDetailsPageAccessAsSignedOutUser() {
        accessHotelDetailPageStub()
        searchResultPageAccessAsSignedOutUser()
        val searchResultPage: SearchResultPage = SearchResultPageImpl()
        searchResultPage.searchGrabBar().dragTo(searchResultPage.backButton(), 2)
        searchResultPage.hotelTileSelectRoomButton(0).waitForExists(9000)
        searchResultPage.hotelTileHotelName(0).click()
        val hotelDetail: HotelDetailsPage = HotelDetailsPageImpl()
        hotelDetail.imageCount().waitForExists(6000)

    }
}

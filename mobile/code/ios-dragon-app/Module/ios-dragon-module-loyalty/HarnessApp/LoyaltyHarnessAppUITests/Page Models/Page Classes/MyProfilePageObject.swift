//
//  MyProfilePageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/25/25.
//

import UITestUtilities
import XCTest

enum MyProfilePageElements {
    
    case tierStatusIcon
    case guestName, memberSinceDate, customerId
    case achievementTitle, achievementSubtitle
    case myProfileSectionHeader
    case personalInformationLabel, memberCardLabel, preferencesLabel
    case settingsSectionHeader
    case paymentMethodsLabel, securityLabel, memberSupportLabel, privacyLabel, signOutLabel
    case appVersionLabel, licenseLabel, affiliateText
    case disclaimerTitle, disclaimerBody, disclaimerFAQ, disclaimerICPLink
}

class MyProfilePageObject: PageObject, MyProfilePage {
    // Section Header
    private var dismissButton: XCUIElement { return app.descendant(withType: .button, id: "dismissButton") }
    private var tierStatusIcon: XCUIElement { return app.descendant(withType: .image, id: "tierStatusIcon") }
    private var tierBadge: XCUIElement { return app.descendant(withType: .image, id: "tierBadge") }
    private var guestName: XCUIElement { return app.descendant(withType: .staticText, id: "guestName") }
    private var memberSinceDate: XCUIElement { return app.descendant(withType: .staticText, id: "memberSinceDate") }
    private var customerId: XCUIElement { return app.descendant(withType: .button, id: "customerId") }
    private var customerIdImage: XCUIElement { return customerId.descendant(withType: .image, id: "document.on.document") }
    private var achievementImage: XCUIElement { return app.descendant(withType: .image, id: "achievementImage") }
    private var achievementTitle: XCUIElement { return app.descendant(withType: .staticText, id: "achievementTitle") }
    private var achievementSubtitle: XCUIElement { return app.descendant(withType: .staticText, id: "achievementSubtitle") }
    private var achievementChevron: XCUIElement { return app.descendant(withType: .image, id: "chevron.right") }
    
    // My Profile
    private var myProfileSectionHeader: XCUIElement { return app.descendant(withType: .staticText, id: "myProfileSectionHeader") }
    private var personalInformationButton: XCUIElement { return app.descendant(withType: .button, id: "personalInformation") }
    private var personalInformationIcon: XCUIElement { return personalInformationButton.descendant(withType: .image, id: "personIcon") }
    private var personalInformationLabel: XCUIElement { return personalInformationButton.descendant(withType: .staticText, id: "navItem") }
    private var personalInformationChevron: XCUIElement { return personalInformationButton.child(withLabel: "Arrow-Right") }
    
    private var memberCardButton: XCUIElement { return app.descendant(withType: .button, id: "memberCard") }
    private var memberCardIcon: XCUIElement { return memberCardButton.descendant(withType: .image, id: "memberIcon") }
    private var memberCardLabel: XCUIElement { return memberCardButton.descendant(withType: .staticText, id: "navItem") }
    private var memberCardChevron: XCUIElement { return memberCardButton.child(withLabel: "Arrow-Right") }
    
    private var preferencesButton: XCUIElement { return app.descendant(withType: .button, id: "preferences") }
    private var preferencesIcon: XCUIElement { return preferencesButton.descendant(withType: .image, id: "preferenceIcon") }
    private var preferencesLabel: XCUIElement { return preferencesButton.descendant(withType: .staticText, id: "navItem") }
    private var preferencesChevron: XCUIElement { return preferencesButton.child(withLabel: "Arrow-Right") }
    
    // My Settings
    private var settingsSectionHeader: XCUIElement { return app.descendant(withType: .staticText, id: "settingsSectionHeader") }
    
    private var paymentMethodsButton: XCUIElement { return app.descendant(withType: .button, id: "paymentMethods") }
    private var paymentMethodsLabel: XCUIElement { return paymentMethodsButton.descendant(withType: .staticText, id: "settingsLabel") }
    private var paymentMethodsChevron: XCUIElement { return paymentMethodsButton.child(withLabel: "Arrow-Right") }
    
    private var securityButton: XCUIElement { return app.descendant(withType: .button, id: "security") }
    private var securityLabel: XCUIElement { return securityButton.descendant(withType: .staticText, id: "settingsLabel") }
    private var securityChevron: XCUIElement { return securityButton.child(withLabel: "Arrow-Right") }
    
    private var memberSupportButton: XCUIElement { return app.descendant(withType: .button, id: "memberSupport") }
    private var memberSupportLabel: XCUIElement { return memberSupportButton.descendant(withType: .staticText, id: "settingsLabel") }
    private var memberSupportChevron: XCUIElement { return memberSupportButton.child(withLabel: "Arrow-Right") }
    
    private var privacyButton: XCUIElement { return app.descendant(withType: .button, id: "privacy") }
    private var privacyLabel: XCUIElement { return privacyButton.descendant(withType: .staticText, id: "settingsLabel") }
    private var privacyChevron: XCUIElement { return privacyButton.child(withLabel: "Arrow-Right") }
    
    private var signOutButton: XCUIElement { return app.descendant(withType: .button, id: "signOut") }
    private var signOutLabel: XCUIElement { return signOutButton.descendant(withType: .staticText, id: "settingsLabel") }
    private var signOutChevron: XCUIElement { return signOutButton.child(withLabel: "Arrow-Right") }
    
    private var appVersionLabel: XCUIElement { return app.descendant(withType: .staticText, id: "appVersionLabel") }
    private var licenseLabel: XCUIElement { return app.descendant(withType: .button, id: "licenseLabel") }
    private var affiliateText: XCUIElement { return app.descendant(withType: .staticText, id: "affiliateText") }
    
    // ICP Sheet
    private var disclaimerTitle: XCUIElement { return app.descendant(withType: .staticText, id: "customAppBarTitle") }
    private var dismissICPView: XCUIElement { return app.descendant(withType: .button, id: "dismissButton") }
    private var disclaimerBody: XCUIElement { return app.descendant(withType: .staticText, id: "disclaimerBody") }
    private var disclaimerFAQ: XCUIElement { return app.descendant(withType: .button, id: "disclaimerFAQ") }
    private var disclaimerICPLink: XCUIElement { return app.descendant(withType: .button, id: "disclaimerICPLink") }
    
    override func isShowing() throws -> Bool {
        isSectionHeaderShowing()
        && isMyProfileShowing()
        && isSettingsShowing()
    }
    
    func isSectionHeaderShowing() -> Bool {
        let elements: Set = [
            dismissButton,
            tierStatusIcon, tierBadge,
            guestName, memberSinceDate,
            customerId, customerIdImage,
            achievementImage, achievementTitle,
            achievementSubtitle, achievementChevron
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    func isMyProfileShowing() -> Bool {
        let elements: Set = [
            myProfileSectionHeader,
            personalInformationButton, personalInformationIcon,
            personalInformationLabel, personalInformationChevron,
            memberCardButton, memberCardIcon,
            memberCardLabel, memberCardChevron,
            preferencesButton, preferencesIcon,
            preferencesLabel, preferencesChevron
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    func isSettingsShowing() -> Bool {
        app.scrollTo(element: affiliateText, direction: .down, maxScroll: 1)
        let elements: Set = [
            settingsSectionHeader,
            paymentMethodsButton, paymentMethodsLabel, paymentMethodsChevron,
            securityButton, securityLabel, securityChevron,
            memberSupportButton, memberSupportLabel, memberSupportChevron,
            privacyButton, privacyLabel, privacyChevron,
            signOutButton, signOutLabel, signOutChevron,
            appVersionLabel, licenseLabel, affiliateText
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [MyProfilePageElements: XCUIElement] = [
        .guestName: guestName,
        .tierStatusIcon: tierStatusIcon,
        .memberSinceDate: memberSinceDate,
        .customerId: customerId,
        .achievementTitle: achievementTitle,
        .achievementSubtitle: achievementSubtitle,
        .myProfileSectionHeader: myProfileSectionHeader,
        .personalInformationLabel: personalInformationLabel,
        .memberCardLabel: memberCardLabel,
        .preferencesLabel: preferencesLabel,
        .settingsSectionHeader: settingsSectionHeader,
        .paymentMethodsLabel: paymentMethodsLabel,
        .securityLabel: securityLabel,
        .memberSupportLabel: memberSupportLabel,
        .privacyLabel: privacyLabel,
        .signOutLabel: signOutLabel,
        .appVersionLabel: appVersionLabel,
        .licenseLabel: licenseLabel,
        .affiliateText: affiliateText,
        .disclaimerTitle: disclaimerTitle,
        .disclaimerBody: disclaimerBody,
        .disclaimerFAQ: disclaimerFAQ,
        .disclaimerICPLink: disclaimerICPLink
    ]
    
    func getText(for element: MyProfilePageElements) -> String {
        return elements[element]!.label
    }
    
    func viewMemberCard() -> any LoyaltyCardPage {
        if memberCardButton.waitForState(.enabled, timeout: 2) {
            memberCardButton.tap()
        }
        return LoyaltyCardPageObject(app: app)
    }
    
    func viewPreferences() -> any PreferencesPage {
        preferencesButton.forceTap()
        return PreferencesPageObject(app: app)
    }
    
    @discardableResult
    func tapSignOutButton() -> Self {
        signOutButton.tap()
        return self
    }
    
    func signOut() -> any LoggedOutPage {
        tapSignOutButton()
        app.alerts.buttons.element(boundBy: 1).forceTap()
        return LoggedOutPageObject(app: app)
    }
    
    func viewICP() -> Self {
        licenseLabel.forceTap()
        return self
    }
    
    func dismissICPSheet() -> Self {
        dismissICPView.tap()
        return self
    }
    
    @discardableResult
    func isICPInfoShowing() -> Bool {
        let elements: Set = [
            disclaimerTitle,
            dismissICPView,
            disclaimerBody,
            disclaimerFAQ,
            disclaimerICPLink
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    func viewPaymentMethod() throws -> Page {
        let addCard = AddEditCardPageObject(app: app)
        let paymentMethod = PaymentMethodPageObject(app: app)
        paymentMethodsLabel.forceTap()        
        return try paymentMethod.isShowing() ? paymentMethod : addCard
    }
    
    func viewPersonalInfo() -> any PersonalInfoPage {
        personalInformationLabel.forceTap()
        return PersonalInfoPageObject(app: app)
    }
    
    func viewPrivacyAccountManagement() -> any PrivacyAccountManagementPage {
        app.scrollViews.firstMatch.scrollTo(element: privacyButton, direction: .down)
        privacyButton.forceTap()
        return PrivacyAccountManagementPageObject(app: app)
    }
    
    func viewMemberSupport() -> any MemberSupportPage {
        memberSupportButton.forceTap()
        return MemberSupportPageObject(app: app)
    }
}

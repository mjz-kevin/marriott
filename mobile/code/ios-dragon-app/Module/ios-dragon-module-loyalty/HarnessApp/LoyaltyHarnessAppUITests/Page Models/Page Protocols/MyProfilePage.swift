//
//  MyProfilePage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/25/25.
//

import UITestUtilities

protocol MyProfilePage: Page {
    // Verification
    func getText(for element: MyProfilePageElements) -> String
    func isICPInfoShowing() -> Bool
    
    // Interaction
    func viewPersonalInfo() -> PersonalInfoPage
    func viewMemberCard() -> LoyaltyCardPage
    func viewPreferences() -> PreferencesPage
    func viewPaymentMethod() throws -> Page
    func viewPrivacyAccountManagement() -> any PrivacyAccountManagementPage
    func viewMemberSupport() -> any MemberSupportPage
    
    @discardableResult
    func viewICP() -> Self
    @discardableResult
    func dismissICPSheet() -> Self
    @discardableResult
    func tapSignOutButton() -> Self
    func signOut() -> any LoggedOutPage
    
}

@MainActor
extension MyProfilePage {
    
    @discardableResult
    func verifyElement(_ element: MyProfilePageElements, with text: String) -> Self {
        assert(getText(for: element), equals: text)
        return self
    }
    
    @discardableResult
    func verifyICPInfo() -> Self {
        viewICP()
        assertTrue(isICPInfoShowing())
        return self
    }
    
    @discardableResult
    func verifySignOutAlert(title: String) -> Self {
        tapSignOutButton()
        let alertTitle = app.alerts.staticTexts.firstMatch
        let cancel = app.alerts.buttons.firstMatch
        let signOut = app.alerts.buttons.element(boundBy: 1)
        assert(alertTitle.label, equals: title)
        assert(cancel.label, equals: "取消")
        assert(signOut.label, equals: "退出")
        return self
    }
}

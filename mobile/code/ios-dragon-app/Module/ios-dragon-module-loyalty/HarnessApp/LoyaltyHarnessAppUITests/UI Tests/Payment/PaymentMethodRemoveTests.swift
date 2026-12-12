//
//  RemovePaymentTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/7/25.
//

import CoreTestUtilities
import UITestUtilities

final class PaymentMethodRemoveTests: PaymentBaseTest {
    
    func testRemovePaymentMethod() throws {
        try mockHelper.registerRestMock(
            data: MockGetPaymentMethodsData.stubPayments(scenario: .expiringSoon),
            for: "GET /payment-methods")
        try mockHelper.registerMock(
            data: MockLookUpCreditCardTypesData.editVisa(),
            for: "iOSChinaLoyaltyLookupCreditCardTypesQuery")
        try mockHelper.registerMock(
            data: MockLookUpByType.editVisa(),
            for: "iOSChinaLookupByTypeQuery")
        
        // View Confirmation delete for card expiring soon 
        let configPage = ConfigPageObject(app: app)
        let startingPage = configPage
            .selectAccount() as? (any LoggedOutPage)
        paymentMethodPage = try startingPage?
            .signIn(with: TestUsers.silverElite.memberNumber, password: TestUsers.silverElite.password)
            .viewAccountHeading()
            .tapProfileButton()
            .viewPaymentMethod() as? PaymentMethodPage
        
        let editCardPage = paymentMethodPage.viewCard(type: visaImage, lastFour: lastFour)
            .verifyCardIsExpiringSoon()
            .selectCard()
            .tapRemoveCard()
            .verifyRemoveCardConfirmationAlert(title: "删除此信用卡？", message: "删除信用卡")
            .dismissConfirmationAlert()
            .tapRemoveCard()
                
        // Remove Card
        try mockHelper.registerRestMock(
            data: ["status": "deleted"],
            for: "DELETE /865ec517-3f18-4e59-9516-b096f820dccd.CCRD")
        try mockHelper.registerRestMock(
            data: MockGetPaymentMethodsData.stubPayments(scenario: .noPaymentMethods),
            for: "GET /payment-methods")
        paymentMethodPage = editCardPage.confirmRemoveCard()
            .verifyEmptyList()
        
        // TODO:  Need to verify branding
    }
    
}

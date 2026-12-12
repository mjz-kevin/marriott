//
//  PaymentMethodTests.swift
//  LoyaltyHarnessAppUITests
//
//  Created by Ryan Tan on 8/1/25.
//

import CoreTestUtilities
import UITestUtilities

final class PaymentMethodTests: PaymentBaseTest {
    
    func testEditExpiredPaymentMethods() throws {
        
        try mockHelper.registerRestMock(
            data: MockGetPaymentMethodsData.stubPayments(scenario: .expired),
            for: "GET /payment-methods"
        )
        try mockHelper.registerMock(
            data: MockLookUpCreditCardTypesData.editVisa(),
            for: "iOSChinaLoyaltyLookupCreditCardTypesQuery"
        )
        try mockHelper.registerMock(
            data: MockLookUpByType.editVisa(),
            for: "iOSChinaLookupByTypeQuery"
        )
        
        // Verify Payment Method page
        let configPage = ConfigPageObject(app: app)
        let startingPage =
        configPage
            .selectAccount() as? (any LoggedOutPage)
        
        paymentMethodPage = try startingPage?
            .signIn(
                with: TestUsers.silverElite.memberNumber,
                password: TestUsers.silverElite.password
            )
            .viewAccountHeading()
            .tapProfileButton()
            .viewPaymentMethod() as? PaymentMethodPage
        paymentMethodPage.verifyPage(
            title: paymentMethodPageTitle,
            ctaLabel: addButtonLabel
        )
        
        // Verify primary credit card on the list
        let expiredVisaCard = paymentMethodPage.viewCard(
            type: visaImage,
            lastFour: lastFour
        )
            .verifyCard(lastFour: lastFour, cardIcon: visaImage)
            .verifyIsCardExpired()
        
        // View Edit Card page
        let editCardPage = expiredVisaCard.selectCard()
            .verifyPage(
                title: editCardPageTitle,
                subtitle: editCardPageSubtitle,
                ctaLabel: doneButtonLabel
            )
            .verifyInput(
                placeholder: creditCardPlaceholder,
                value: creditCardValue,
                for: .creditCardTextField
            )
            .verifyPicker(
                label: cardTypePickerLabel,
                pickerLabel: .creditCardTypePlaceholder,
                value: visa,
                for: .creditCardTypePickerInput
            )
            .verifyInput(
                placeholder: cardExpirationPlaceholder,
                value: cardExpiration,
                for: .creditCardExpirationTextField,
                inputLabel: cardExpirationLabel,
                inputField: .creditCardExpirationLabel
            )
            .verifyPicker(
                label: purposePickerLabel,
                pickerLabel: .creditCardPurposeLabel,
                value: personalPurpose,
                for: .creditCardPurposeTextField
            )
            .verifyInput(
                placeholder: cardNicknamePlaceholder,
                for: .creditCardNicknameInput
            )
            .verifyPaymentText(for: .removeCardButton, with: removeCardButtonLabel)
            .verifyBottomText(
                title: editCardNoteTitle,
                text: addEditSummaryText
            )
        
        // Verify error messages
            .verifyError(
                message: cardInputError,
                for: .cardInputErrorMessage
            )
            .verifyError(
                message: cardTypeError,
                for: .creditCardTypeErrorMessage
            )
            .verifyError(
                message: cardExpirationInputError,
                for: .creditCardExpirationErrorMessage
            )
        
        // Make Edits
        try mockHelper.registerRestMock(
            data: ["status": "deleted"],
            for: "DELETE /865ec517-3f18-4e59-9516-b096f820dccd.CCRD"
        )
        try mockHelper.registerRestMock(
            data: MockGetPaymentMethodsData.stubPayments(
                scenario: .customPayment(
                    paymentMethodIssuerType: .visa,
                    preferred: true,
                    expirationMonth: 2,
                    expirationYear: 2029,
                    purpose: .other,
                    cardNumber: newVisaCardNumber,
                    nickname: newVisaNickname
                )
            ),
            for: "POST /payment-methods"
        )
        try mockHelper.registerRestMock(
            data: MockGetPaymentMethodsData.stubPayments(
                scenario: .customPayment(
                    paymentMethodIssuerType: .visa,
                    preferred: true,
                    expirationMonth: 2,
                    expirationYear: 2029,
                    purpose: .other,
                    cardNumber: newVisaCardNumber,
                    nickname: newVisaNickname
                )
            ),
            for: "GET /payment-methods"
        )
        
        paymentMethodPage = try editCardPage.saveCreditCardInfo(
            PaymentMethodData(
                cardNumber: newVisaCardNumber,
                cardType: visa,
                expirationDate: newVisaExpiration,
                purpose: otherPurpose,
                nickName: newVisaNickname,
                isPrimary: true
            )
        ) as? PaymentMethodPage
        
        // Verify edits on payment list
        let newLastFour = String(newVisaCardNumber.suffix(4))
        let updatedExpiration = "29年2月"
        let updatedVisaCard = paymentMethodPage.viewCard(
            type: visaImage,
            lastFour: newLastFour
        )
            .verifyCard(
                lastFour: newLastFour,
                expiration: updatedExpiration,
                cardIcon: visaImage,
                nickname: newVisaNickname
            )
            .verifyIsPrimaryCard()
        
        // Verify edits on edit card page
        paymentMethodPage = updatedVisaCard.selectCard()
            .verifyInput(
                placeholder: creditCardPlaceholder,
                value: newVisaCardValue,
                for: .creditCardTextField
            )
            .verifyPicker(
                label: cardTypePickerLabel,
                pickerLabel: .creditCardTypePlaceholder,
                value: visa,
                for: .creditCardTypePickerInput
            )
            .verifyInput(
                placeholder: cardExpirationPlaceholder,
                value: newVisaExpiration,
                for: .creditCardExpirationTextField,
                inputLabel: cardExpirationLabel,
                inputField: .creditCardExpirationLabel
            )
            .verifyPicker(
                label: purposePickerLabel,
                pickerLabel: .creditCardPurposeLabel,
                value: otherPurpose,
                for: .creditCardPurposeTextField
            )
            .verifyInput(
                placeholder: cardNicknamePlaceholder,
                value: newVisaNickname,
                for: .creditCardNicknameInput
            )
            .navigateBackToList()
        
        // TODO:  Need to verify branding
    }
    
    func testAddModifyPaymentMethodFlow() throws {
        // Setting up credit cards
        let newMasterCard = PaymentScenario.customPayment(
            paymentMethodIssuerType: .masterCard,
            preferred: true,
            expirationMonth: 2,
            expirationYear: 2028,
            purpose: .business,
            cardNumber: newMasterCardNumber,
            nickname: newMasterCardNickname
        )
        
        let addedNewVisa = PaymentScenario.customPayment(
            paymentMethodIssuerType: .visa,
            preferred: false,
            expirationMonth: 2,
            expirationYear: 2029,
            purpose: .other,
            cardNumber: newVisaCardNumber,
            nickname: newVisaNickname
        )
        
        let addNewDiscover = PaymentScenario.customPayment(
            paymentMethodIssuerType: .discover,
            preferred: false,
            expirationMonth: 2,
            expirationYear: 2030,
            purpose: .personal,
            cardNumber: newDiscoverCardNumber,
            nickname: newDiscoverNickname
        )
        
        let addNewAmex = PaymentScenario.customPayment(
            paymentMethodIssuerType: .amex,
            preferred: false,
            expirationMonth: 1,
            expirationYear: 2030,
            purpose: .business,
            cardNumber: newAmexCardNumber,
            nickname: newAmexNickname
        )
        
        var paymentsArray: [PaymentScenario] = [
            newMasterCard,
            addedNewVisa,
        ]
        
        var multiplePayments = PaymentScenario.multiplePaymentMethods(
            paymentsArray
        )
        
        try mockHelper.registerRestMock(
            data: MockGetPaymentMethodsData.stubPayments(
                scenario: .noPaymentMethods
            ),
            for: "GET /payment-methods"
        )
        try mockHelper.registerMock(
            data: MockLookUpCreditCardTypesData.editVisa(),
            for: "iOSChinaLoyaltyLookupCreditCardTypesQuery"
        )
        try mockHelper.registerMock(
            data: MockLookUpByType.editVisa(),
            for: "iOSChinaLookupByTypeQuery"
        )
        
        let configPage = ConfigPageObject(app: app)
        let startingPage =
        configPage
            .logOut()
            .selectAccount() as? (any LoggedOutPage)
        let addCardPage = try startingPage?
            .signIn(
                with: TestUsers.silverElite.memberNumber,
                password: TestUsers.silverElite.password
            )
            .viewAccountHeading()
            .tapProfileButton()
            .viewPaymentMethod() as! any AddEditCardPage
        
        // Verify Payment Method page
        try mockHelper.registerRestMock(
            data: newMasterCard.buildPaymentMethods(),
            for: "POST /payment-methods"
        )
        try mockHelper.registerRestMock(
            data: newMasterCard.buildPaymentMethods(),
            for: "GET /payment-methods"
        )
        
        // Add new MasterCard
        let myProfilePage = try addCardPage.saveCreditCardInfo(
            PaymentMethodData(
                cardNumber: newMasterCardNumber,
                cardType: masterCard,
                expirationDate: "02/28",
                purpose: businessPurpose,
                nickName: newMasterCardNickname,
                isPrimary: nil
            )
        ) as? MyProfilePage
        
        // Verify new MasterCard on payment list
        let mcLastFour = String(newMasterCardNumber.suffix(4))
        let mcExpiration = "28年2月"
        paymentMethodPage = try myProfilePage?.viewPaymentMethod() as? PaymentMethodPage
        let mcListItem = paymentMethodPage.viewCard(
            type: masterCardImage,
            lastFour: mcLastFour
        )
            .verifyCard(
                lastFour: mcLastFour,
                expiration: mcExpiration,
                cardIcon: masterCardImage,
                nickname: newMasterCardNickname
            )
            .verifyIsPrimaryCard()
        
        // Verify values on edit card page
        paymentMethodPage = mcListItem.selectCard()
            .verifyInput(
                placeholder: creditCardPlaceholder,
                value: newMasterCardValue,
                for: .creditCardTextField
            )
            .verifyPicker(
                label: cardTypePickerLabel,
                pickerLabel: .creditCardTypePlaceholder,
                value: masterCard,
                for: .creditCardTypePickerInput
            )
            .verifyInput(
                placeholder: cardExpirationPlaceholder,
                value: newMasterCardExpiration,
                for: .creditCardExpirationTextField,
                inputLabel: cardExpirationLabel,
                inputField: .creditCardExpirationLabel
            )
            .verifyPicker(
                label: purposePickerLabel,
                pickerLabel: .creditCardPurposeLabel,
                value: businessPurpose,
                for: .creditCardPurposeTextField
            )
            .verifyInput(
                placeholder: cardNicknamePlaceholder,
                value: newMasterCardNickname,
                for: .creditCardNicknameInput
            )
            .navigateBackToList()
        
        // Add new Visa
        try mockHelper.registerRestMock(
            data: multiplePayments.buildPaymentMethods(),
            for: "POST /payment-methods"
        )
        try mockHelper.registerRestMock(
            data: multiplePayments.buildPaymentMethods(),
            for: "GET /payment-methods"
        )
        paymentMethodPage = try paymentMethodPage.selectAddCard()
            .saveCreditCardInfo(
                PaymentMethodData(
                    cardNumber: newVisaCardNumber,
                    cardType: visa,
                    expirationDate: newVisaExpiration,
                    purpose: otherPurpose,
                    nickName: newVisaNickname,
                    isPrimary: false
                )
            ) as? PaymentMethodPage
        
        // Verify added Visa on payment list
        let visaLastFour = String(newVisaCardNumber.suffix(4))
        let visaExpiration = "29年2月"
        let visaListItem = paymentMethodPage.viewCard(
            type: visaImage,
            lastFour: visaLastFour
        )
            .verifyCard(
                lastFour: visaLastFour,
                expiration: visaExpiration,
                cardIcon: visaImage,
                nickname: newVisaNickname
            )
            .verifyIsNotPrimaryCard()
        
        // Verify values on edit card page
        paymentMethodPage = visaListItem.selectCard()
            .verifyInput(
                placeholder: creditCardPlaceholder,
                value: newVisaCardValue,
                for: .creditCardTextField
            )
            .verifyPicker(
                label: cardTypePickerLabel,
                pickerLabel: .creditCardTypePlaceholder,
                value: visa,
                for: .creditCardTypePickerInput
            )
            .verifyInput(
                placeholder: cardExpirationPlaceholder,
                value: newVisaExpiration,
                for: .creditCardExpirationTextField,
                inputLabel: cardExpirationLabel,
                inputField: .creditCardExpirationLabel
            )
            .verifyPicker(
                label: purposePickerLabel,
                pickerLabel: .creditCardPurposeLabel,
                value: otherPurpose,
                for: .creditCardPurposeTextField
            )
            .verifyInput(
                placeholder: cardNicknamePlaceholder,
                value: newVisaNickname,
                for: .creditCardNicknameInput
            )
            .navigateBackToList()
        
        // Add new Discover
        paymentsArray.append(addNewDiscover)
        multiplePayments = PaymentScenario.multiplePaymentMethods(paymentsArray)
        try mockHelper.registerRestMock(
            data: multiplePayments.buildPaymentMethods(),
            for: "POST /payment-methods"
        )
        try mockHelper.registerRestMock(
            data: multiplePayments.buildPaymentMethods(),
            for: "GET /payment-methods"
        )
        paymentMethodPage = try paymentMethodPage.selectAddCard()
            .saveCreditCardInfo(
                PaymentMethodData(
                    cardNumber: newDiscoverCardNumber,
                    cardType: discoverCard,
                    expirationDate: newDiscoverExpiration,
                    purpose: personalPurpose,
                    nickName: newDiscoverNickname,
                    isPrimary: false
                )
            ) as? PaymentMethodPage
        
        // Verify added Discover on payment list
        let discoverLastFour = String(newDiscoverCardNumber.suffix(4))
        let discoverExpiration = "30年2月"
        let discoverListItem = paymentMethodPage.viewCard(
            type: discoverImage,
            lastFour: discoverLastFour
        )
            .verifyCard(
                lastFour: discoverLastFour,
                expiration: discoverExpiration,
                cardIcon: discoverImage,
                nickname: newDiscoverNickname
            )
            .verifyIsNotPrimaryCard()
        
        // Verify values on edit card page
        paymentMethodPage = discoverListItem.selectCard()
            .verifyInput(
                placeholder: creditCardPlaceholder,
                value: newDiscoverCardValue,
                for: .creditCardTextField
            )
            .verifyPicker(
                label: cardTypePickerLabel,
                pickerLabel: .creditCardTypePlaceholder,
                value: discoverCard,
                for: .creditCardTypePickerInput
            )
            .verifyInput(
                placeholder: cardExpirationPlaceholder,
                value: newDiscoverExpiration,
                for: .creditCardExpirationTextField,
                inputLabel: cardExpirationLabel,
                inputField: .creditCardExpirationLabel
            )
            .verifyPicker(
                label: purposePickerLabel,
                pickerLabel: .creditCardPurposeLabel,
                value: personalPurpose,
                for: .creditCardPurposeTextField
            )
            .verifyInput(
                placeholder: cardNicknamePlaceholder,
                value: newDiscoverNickname,
                for: .creditCardNicknameInput
            )
            .navigateBackToList()
        
        // Add new Amex
        paymentsArray.append(addNewAmex)
        multiplePayments = PaymentScenario.multiplePaymentMethods(paymentsArray)
        try mockHelper.registerRestMock(
            data: multiplePayments.buildPaymentMethods(),
            for: "POST /payment-methods"
        )
        try mockHelper.registerRestMock(
            data: multiplePayments.buildPaymentMethods(),
            for: "GET /payment-methods"
        )
        paymentMethodPage = try paymentMethodPage.selectAddCard()
            .saveCreditCardInfo(
                PaymentMethodData(
                    cardNumber: newAmexCardNumber,
                    cardType: amexCard,
                    expirationDate: newAmexExpiration,
                    purpose: businessPurpose,
                    nickName: newAmexNickname,
                    isPrimary: false
                )
            ) as? PaymentMethodPage
        
        // Verify added Discover on payment list
        let amexLastFour = String(newAmexCardNumber.suffix(4))
        let amexExpiration = "30年1月"
        let amexListItem = paymentMethodPage.viewCard(
            type: amexImage,
            lastFour: amexLastFour
        )
            .verifyCard(
                lastFour: amexLastFour,
                expiration: amexExpiration,
                cardIcon: amexImage,
                nickname: newAmexNickname
            )
            .verifyIsNotPrimaryCard()
        
        // Verify values on edit card page
        paymentMethodPage = amexListItem.selectCard()
            .verifyInput(
                placeholder: creditCardPlaceholder,
                value: newAmexCardValue,
                for: .creditCardTextField
            )
            .verifyPicker(
                label: cardTypePickerLabel,
                pickerLabel: .creditCardTypePlaceholder,
                value: amexCard,
                for: .creditCardTypePickerInput
            )
            .verifyInput(
                placeholder: cardExpirationPlaceholder,
                value: newAmexExpiration,
                for: .creditCardExpirationTextField,
                inputLabel: cardExpirationLabel,
                inputField: .creditCardExpirationLabel
            )
            .verifyPicker(
                label: purposePickerLabel,
                pickerLabel: .creditCardPurposeLabel,
                value: businessPurpose,
                for: .creditCardPurposeTextField
            )
            .verifyInput(
                placeholder: cardNicknamePlaceholder,
                value: newAmexNickname,
                for: .creditCardNicknameInput
            )
            .navigateBackToList()
        
        // TODO:  Need to verify branding
    }
}

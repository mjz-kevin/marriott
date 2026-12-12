//
//  AccountActivityDetailPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/19/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

class AccountActivityDetailPageObject: PageObject, AccountActivityDetailPage {
    
    public enum AccountActivityDetailElements: Hashable {
        case pointsDescription, pointsValue
        case canceledAcitionText
        case activityDetailDate
        case navigationHeaderTitle
        case nightsLabel, nightsValue
        case pointsLabel, totalPoints, basePoints, elitePoints
        case hotelBillPrepText, hotelBillPrepSubText
        case addressLabel, addressButton
        case phoneNumberButton
    }
    
    private var backButton: XCUIElement { return app.descendant(withType: .button, id: "backButton") }
    private var favoriteButton: XCUIElement { return app.descendant(withType: .button, id: "favoriteButton") }
    private var pointsDescription: XCUIElement { return app.descendant(withType: .staticText, id: "pointsDescription") }
    private var pointsValue: XCUIElement { return app.descendant(withType: .staticText, id: "pointsValue") }
    private var canceledAcitionText: XCUIElement { return app.descendant(withType: .staticText, id: "canceledAcitionText") }
    private var activityDetailDate: XCUIElement { return app.descendant(withType: .staticText, id: "activityDetailDate") }
    private var navigationHeaderTitle: XCUIElement { return app.descendant(withType: .staticText, id: "navigationHeaderTitle") }
    
    private var nightsLabel: XCUIElement { return app.descendant(withType: .staticText, id: "nightsLabel") }
    private var nightsValue: XCUIElement { return app.descendant(withType: .staticText, id: "nightsValue") }
    private var pointsLabel: XCUIElement { return app.descendant(withType: .staticText, id: "pointsLabel") }
    private var totalPoints: XCUIElement { return app.descendant(withType: .staticText, id: "totalPoints") }
    private var basePoints: XCUIElement { return app.descendant(withType: .staticText, id: "basePoints") }
    private var elitePoints: XCUIElement { return app.descendant(withType: .staticText, id: "elitePoints") }
    private var hotelBillPrepText: XCUIElement { return app.descendant(withType: .staticText, id: "hotelBillPrepText") }
    private var hotelBillPrepSubText: XCUIElement { return app.descendant(withType: .staticText, id: "hotelBillPrepSubText") }
    private var addressLabel: XCUIElement { return app.descendant(withType: .staticText, id: "addressLabel") }
    private var addressButton: XCUIElement { return app.descendant(withType: .button, id: "addressButton") }
    private var directionImage: XCUIElement { return addressButton.images.firstMatch }
    private var phoneNumberButton: XCUIElement { return app.descendant(withType: .button, id: "phoneNumberButton") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            backButton,
            favoriteButton,
            activityDetailDate,
            navigationHeaderTitle
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [AccountActivityDetailElements: XCUIElement] = [
        .pointsDescription: pointsDescription,
        .pointsValue: pointsValue,
        .canceledAcitionText: canceledAcitionText,
        .activityDetailDate: activityDetailDate,
        .navigationHeaderTitle: navigationHeaderTitle,
        .nightsLabel: nightsLabel,
        .nightsValue: nightsValue,
        .pointsLabel: pointsLabel,
        .totalPoints: totalPoints,
        .basePoints: basePoints,
        .elitePoints: elitePoints,
        .hotelBillPrepText: hotelBillPrepText,
        .hotelBillPrepSubText: hotelBillPrepSubText,
        .addressLabel: addressLabel,
        .addressButton: addressButton,
        .phoneNumberButton: phoneNumberButton
    ]
    
    private func getText(for element: AccountActivityDetailElements) -> String {
        elements[element]!.label
    }
    
    func isHotelStayShowing() -> Bool {
        let hotelStayElements: Set = [
            nightsLabel, nightsValue,
            pointsLabel, totalPoints,
            basePoints, elitePoints,
            hotelBillPrepText, hotelBillPrepSubText,
            addressLabel, addressButton,
            directionImage,
            phoneNumberButton
        ]
        return hotelStayElements.allSatisfy { $0.exists }
    }
    
    func goBack() -> any AccountActivityPage {
        backButton.forceTap()
        return AccountActivityPageObject(app: app)
    }
    
    func verifyActivityDetails(_ info: AccountActivityDetailModel) throws -> Self {
        try assertTrue(isShowing())
        let infoMap: [(String?, AccountActivityDetailElements)] = [
            (info.navigationHeaderTitle, .navigationHeaderTitle),
            (info.pointsLabel, .pointsLabel),
            (info.pointsValue, .pointsValue),
            (info.totalPoints, .totalPoints),
            (info.basePoints, .basePoints),
            (info.elitePoints, .elitePoints),
            (info.hotelBillPrepText, .hotelBillPrepText),
            (info.hotelBillPrepSubText, .hotelBillPrepSubText),
            (info.addressLabel, .addressLabel),
            (info.addressButton, .addressButton),
            (info.phoneNumberButton, .phoneNumberButton),
            (info.pointsDescription, .pointsDescription),
            (info.canceledAcitionText, .canceledAcitionText),
        ]
        
        infoMap.forEach { (text, elementLabel) in
            if let text = text {
                assert(getText(for: elementLabel), equals: text)
            }
        }
        return self
    }
}

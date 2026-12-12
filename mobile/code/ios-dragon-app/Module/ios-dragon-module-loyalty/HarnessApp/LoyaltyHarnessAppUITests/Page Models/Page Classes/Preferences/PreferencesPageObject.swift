//
//  PreferencesPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/21/25.
//

import UITestUtilities
import XCTest

public enum PrefencesElements {
    case preferencesTitle
    case interestsAndPassionsImage, interestsAndPassionsLabel
    case foodAndBeverageImage, foodAndBeverageLabel
    case roomAndStayImage, roomAndStayLabel
    case earningsAndRewardsImage, earningsAndRewardsLabel
    case communicationImage, communicationLabel
    case folioDeliveryImage, folioDeliveryLabel
}

class PreferencesPageObject: PageObject, PreferencesPage {
    
    private var preferencesTitle: XCUIElement { return app.descendant(withType: .staticText, id: "preferencesTitle") }
    
    private var interestsAndPassionsButton: XCUIElement { return app.descendant(withType: .button, id: "interestsAndPassionsButton") }
    private var interestsAndPassionsImage: XCUIElement { return app.descendant(withType: .image, id: "interestsAndPassionsImage") }
    private var interestsAndPassionsLabel: XCUIElement { return app.descendant(withType: .staticText, id: "interestsAndPassionsLabel") }
    private var interestsAndPassionsChevron: XCUIElement { return app.descendant(withType: .image, id: "interestsAndPassionsChevron") }
    
    private var foodAndBeverageButton: XCUIElement { return app.descendant(withType: .button, id: "foodAndBeverageButton") }
    private var foodAndBeverageImage: XCUIElement { return app.descendant(withType: .image, id: "foodAndBeverageImage") }
    private var foodAndBeverageLabel: XCUIElement { return app.descendant(withType: .staticText, id: "foodAndBeverageLabel") }
    private var foodAndBeverageChevron: XCUIElement { return app.descendant(withType: .image, id: "foodAndBeverageChevron") }
    
    private var roomAndStayButton: XCUIElement { return app.descendant(withType: .button, id: "roomAndStayButton") }
    private var roomAndStayImage: XCUIElement { return app.descendant(withType: .image, id: "roomAndStayImage") }
    private var roomAndStayLabel: XCUIElement { return app.descendant(withType: .staticText, id: "roomAndStayLabel") }
    private var roomAndStayChevron: XCUIElement { return app.descendant(withType: .image, id: "roomAndStayChevron") }
    
    private var earningsAndRewardsButton: XCUIElement { return app.descendant(withType: .button, id: "earningsAndRewardsButton") }
    private var earningsAndRewardsImage: XCUIElement { return app.descendant(withType: .image, id: "earningsAndRewardsImage") }
    private var earningsAndRewardsLabel: XCUIElement { return app.descendant(withType: .staticText, id: "earningsAndRewardsLabel") }
    private var earningsAndRewardsChevron: XCUIElement { return app.descendant(withType: .image, id: "earningsAndRewardsChevron") }
    
    private var communicationButton: XCUIElement { return app.descendant(withType: .button, id: "communicationButton") }
    private var communicationImage: XCUIElement { return app.descendant(withType: .image, id: "communicationImage") }
    private var communicationLabel: XCUIElement { return app.descendant(withType: .staticText, id: "communicationLabel") }
    private var communicationChevron: XCUIElement { return app.descendant(withType: .image, id: "communicationChevron") }
    
    private var folioDeliveryButton: XCUIElement { return app.descendant(withType: .button, id: "folioDeliveryButton") }
    private var folioDeliveryImage: XCUIElement { return app.descendant(withType: .image, id: "folioDeliveryImage") }
    private var folioDeliveryLabel: XCUIElement { return app.descendant(withType: .staticText, id: "folioDeliveryLabel") }
    private var folioDeliveryChevron: XCUIElement { return app.descendant(withType: .image, id: "folioDeliveryChevron") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            preferencesTitle,
            interestsAndPassionsImage, interestsAndPassionsLabel,
            interestsAndPassionsChevron,
            foodAndBeverageImage, foodAndBeverageLabel,
            foodAndBeverageChevron,
            roomAndStayImage, roomAndStayLabel,
            roomAndStayChevron,
            earningsAndRewardsImage, earningsAndRewardsLabel,
            earningsAndRewardsChevron,
            communicationImage, communicationLabel,
            communicationChevron,
            folioDeliveryImage, folioDeliveryLabel,
            folioDeliveryChevron
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [PrefencesElements: XCUIElement] = [
        .preferencesTitle: preferencesTitle,
        .interestsAndPassionsImage: interestsAndPassionsImage,
        .interestsAndPassionsLabel: interestsAndPassionsLabel,
        .foodAndBeverageImage: foodAndBeverageImage,
        .foodAndBeverageLabel: foodAndBeverageLabel,
        .roomAndStayImage: roomAndStayImage,
        .roomAndStayLabel: roomAndStayLabel,
        .earningsAndRewardsImage: earningsAndRewardsImage,
        .earningsAndRewardsLabel: earningsAndRewardsLabel,
        .communicationImage: communicationImage,
        .communicationLabel: communicationLabel,
        .folioDeliveryImage: folioDeliveryImage,
        .folioDeliveryLabel: folioDeliveryLabel
    ]
    
    func getText(for element: PrefencesElements) -> String {
        return elements[element]!.label
    }
    
    func viewInterestsAndPassions() -> any InterestsAndPassionsPage {
        interestsAndPassionsLabel.forceTap()
        return InterestsAndPassionsPageObject(app: app)
    }
    
    func viewFoodAndBeverage() -> any FoodAndBeveragePage {
        foodAndBeverageLabel.forceTap()
        return FoodAndBeveragePageObject(app: app)
    }
    
    func viewRoomPreference() -> any RoomPreferencePage {
        roomAndStayLabel.tap()
        return RoomPreferencePageObject(app: app)
    }
    
    func viewEarningAndRewards() -> any EarningAndRewardsPage {
        earningsAndRewardsLabel.forceTap()
        return EarningAndRewardsPageObject(app: app)
    }
    
    func viewCommunicationPreference() -> any CommunicationPreferencePage {
        communicationLabel.tap()
        return CommunicationPreferencePageObject(app: app)
    }
    
    func viewFolioPreference() -> any FolioPreferencePage {
        folioDeliveryLabel.tap()
        return FolioPreferencePageObject(app: app)
    }
}

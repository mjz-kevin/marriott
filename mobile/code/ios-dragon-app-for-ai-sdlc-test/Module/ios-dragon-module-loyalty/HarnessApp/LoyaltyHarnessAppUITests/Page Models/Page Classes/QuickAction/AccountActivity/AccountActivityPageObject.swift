//
//  AccountActivityPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/29/25.
//

import UITestUtilities
import XCTest

enum AccountActivityElements: Hashable {
    case title
    case dateFilter
    case pointsLabel, nightsLabel
    case points, nights
    case hotelBillText
    case qualifyingActivity
    case noActivityText
    case missingStayButton
}

class AccountActivityPageObject: PageObject, AccountActivityPage {
    
    var backButton: XCUIElement { return app.descendant(withType: .button, id: "backButton") }
    var activityShareButton: XCUIElement { return app.descendant(withType: .button, id: "activityShareButton") }
    // Header
    var accountActivityTitle: XCUIElement { return app.descendant(withType: .staticText, id: "accountActivityTitle") }
    var activityDateFilter: XCUIElement { return app.descendant(withType: .button, id: "activityDateFilter") }
    var activityTotalPoints: XCUIElement { return app.descendant(withType: .other, id: "activityTotalPoints") }
    var activityTotalPointsLabel: XCUIElement { return activityTotalPoints.child(withId: "activityTrackingLabel") }
    var activityTotalPointsValue: XCUIElement { return activityTotalPoints.child(withId: "activityTrackingValue") }
    var activityNights: XCUIElement { return app.descendant(withType: .other, id: "activityNights") }
    var activityNightsLabel: XCUIElement { return activityNights.child(withId: "activityTrackingLabel") }
    var activityNightsValue: XCUIElement { return activityNights.child(withId: "activityTrackingValue") }
    var activityDatePicker: XCUIElement { return app.descendant(withType: .picker, id: "activityDatePicker") }
    var activityFilterPicker: XCUIElement { return app.descendant(withType: .picker, id: "activityFilterPicker") }
        
    // Filters
    var filterScrollView: XCUIElement { return app.descendant(withType: .scrollView, id: "filterScrollView") }
    var allTypesChip: XCUIElement { return app.elements(withType: .button, id: "allChip") }
    var rewardsChip: XCUIElement { return app.elements(withType: .button, id: "rewardChip") }
    var hotelStaysChip: XCUIElement { return app.elements(withType: .button, id: "stayChip") }
    var bonusesChip: XCUIElement { return app.elements(withType: .button, id: "bonusChip") }
    var filterChip: XCUIElement { return app.descendant(withType: .button, id: "filterChip") }
    
    var hotelBillText: XCUIElement { return app.descendant(withType: .staticText, id: "hotelBillText") }
    var qualifyingActivityText: XCUIElement { return app.descendant(withType: .staticText, id: "qualifyingActivityText") }
    var qualifyingActivityImage: XCUIElement { return app.descendant(withType: .image, id: "star") }
    var missingStayButton: XCUIElement { return app.descendant(withType: .button, id: "missingStayButton") }
    var noActivityText: XCUIElement { return app.descendant(withType: .staticText, id: "noActivityText") }
    var activityListItem: [XCUIElement] { return app.descendantsArray(withType: .button, id: "activityListItem") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            backButton, activityShareButton,
            accountActivityTitle, activityDateFilter,
            activityTotalPointsLabel, activityTotalPointsValue,
            activityNightsLabel, activityNightsValue,
            filterScrollView,
            allTypesChip, rewardsChip, hotelStaysChip, bonusesChip, filterChip,
            hotelBillText, qualifyingActivityText, qualifyingActivityImage,
            missingStayButton
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [AccountActivityElements: XCUIElement] = [
        .title: accountActivityTitle,
        .dateFilter: activityDateFilter,
        .pointsLabel: activityTotalPointsLabel,
        .nightsLabel: activityNightsLabel,
        .points: activityTotalPointsValue,
        .nights: activityNightsValue,
        .hotelBillText: hotelBillText,
        .qualifyingActivity: qualifyingActivityText,
        .noActivityText: noActivityText,
        .missingStayButton: missingStayButton
    ]
    
    private func getText(for element: AccountActivityElements) -> String {
        elements[element]!.label
    }
    
    @discardableResult
    func selectMonthFilter(type: String) -> Self {
        activityDateFilter.forceTap()
        activityDatePicker.pickerWheels.firstMatch.adjust(toPickerWheelValue: type)
        if !isDateFilterSelected(type) { // Sensitive picker
            activityDateFilter.forceTap()
            activityDatePicker.pickerWheels.firstMatch.adjust(toPickerWheelValue: type)
            activityDateFilter.forceTap()
            activityDatePicker.pickerWheels.firstMatch.adjust(toPickerWheelValue: type)
        }
        return self
    }
    
    @discardableResult
    func selectChip(type: String) -> Self {
        app.button(withlabel: type).tap()
        return self
    }
    
    @discardableResult
    func selectFilterChip(setTo type: String) -> Self {
        if !filterChip.isHittable {
            filterScrollView.scrollTo(element: filterChip, direction: .right, maxScroll: 1)
        }
        filterChip.forceTap()
        activityFilterPicker.pickerWheels.firstMatch.adjust(toPickerWheelValue: type)
        return self
    }
    
    func isDateFilterSelected(_ type: String) -> Bool {
        activityDateFilter.label == type
    }
    
    func isChipSelected(_ type: String) -> Bool {
        app.button(withlabel: type).images["Check"].exists
    }
    
    func getAccountActivityListCount() -> Int {
        return activityListItem.count
    }
    
    func viewActivityListItem(with label: String) -> any AccountActivityListItemPage {
        let item = app.descendants(withType: .button, id: "activityListItem")
            .containing(.staticText, identifier: label).firstMatch
        
        return AccountActivityListItemPageObject(app: app, item: item)
    }
    
    func viewSummaryListItem(for label: String) -> any MonthlySummaryListItemPage {
        let item = app.descendants(withType: .other, id: "activitySummaryListItem")
            .containing(.staticText, identifier: label).firstMatch
        app.scrollTo(element: item, direction: .up, maxScroll: 1)
        if !item.waitForState(.visible, timeout: 1) {
            app.scrollTo(element: item, direction: .down, maxScroll: 1)
        }
        
        return MonthlySummaryListItemPageObject(app: app, item: item)
    }
    
    func verifyPage(title: String) throws -> Self {
        assertIsShowing()
        assert(getText(for: .title), equals: title)
        return self
    }
    
    func verifyAccountActivity(item: AccountActivityElements, with label: String) -> Self {
        assert(getText(for: item), equals: label)
        return self
    }
    
    func verifyPoints(label: String, value: String) -> Self {
        assert(getText(for: .pointsLabel), equals: label)
        assert(getText(for: .points), equals: value)
        return self
    }
    
    func verifyNights(label: String, value: String) -> Self {
        assert(getText(for: .nightsLabel), equals: label)
        assert(getText(for: .nights), equals: value)
        return self
    }
    
    func navigateBackToNightsActivity() -> any NightsActivityPage {
        backButton.forceTap()
        return NightsActivityPageObject(app: app)
    }
}

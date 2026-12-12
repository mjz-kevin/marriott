//
//  AccountActivityPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/29/25.
//

import UITestUtilities

protocol AccountActivityPage: Page {
    // Verification
    func isChipSelected(_ type: String) -> Bool
    func isDateFilterSelected(_ type: String) -> Bool
    func getAccountActivityListCount() -> Int
    func verifyPage(title: String) throws -> Self
    func verifyAccountActivity(item: AccountActivityElements, with label: String) -> Self
    func verifyPoints(label: String, value: String) -> Self
    func verifyNights(label: String, value: String) -> Self
    
    // Interaction
    @discardableResult func selectMonthFilter(type: String) -> Self
    @discardableResult func selectChip(type: String) -> Self
    @discardableResult func selectFilterChip(setTo type: String) -> Self
    func viewActivityListItem(with label: String) -> any AccountActivityListItemPage
    func viewSummaryListItem(for label: String) -> any MonthlySummaryListItemPage
    func navigateBackToNightsActivity() -> any NightsActivityPage
}

@MainActor
extension AccountActivityPage {
    
    @discardableResult
    func verifyChipSelected(chip: String? = nil,
                            filterChip: String? = nil,
                            listCount: Int) -> Self {
        if let chip = chip {
            selectChip(type: chip)
            assertTrue(isChipSelected(chip))
        }
        if let filterChip = filterChip {
            selectFilterChip(setTo: filterChip)
        }        
        assert(getAccountActivityListCount(), equals:listCount)
        return self
    }
    
    @discardableResult
    func verifyMonthFilter(_ month: String, listCount: Int) -> Self {
        selectMonthFilter(type: month)
        assert(getAccountActivityListCount(), equals:listCount)
        return self
    }
    
    @discardableResult
    func verifySelectedMonthFilter(for month: String) -> Self {
        selectMonthFilter(type: month)
        assertTrue(isDateFilterSelected(month))
        return self
    }
}

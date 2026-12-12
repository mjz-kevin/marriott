//
//  AccountActivityTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/19/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class AccountActivityTests: AccountActivityBaseTest {
    
    func testAccountActivity() throws {
        try loginWithActivity()
        
        // Verify page and top portion
        accountActivityPage = try accountActivityPage.verifyPage(title: title)
            .verifyPoints(label: pointsLabel, value: points)
            .verifyNights(label: nightsLabel, value: nights)
            .verifyAccountActivity(item: .hotelBillText, with: hotelBillText)
            .verifyAccountActivity(item: .qualifyingActivity, with: qualifyingActivity)
            .verifyAccountActivity(item: .dateFilter, with: twentyFourMonths)
        
        // Filters based on mock data
        // 最近 24 个月, 最近 12 个月, 最近 6 个月, 最近 3 个月, 当前月份, 当前年度, 月计余额
        // Filter All Types
            .verifyChipSelected(chip: allTypes, listCount: Int(nights)!)
            .verifyMonthFilter(twelveMonths, listCount: Int(nights)!)
            .verifyMonthFilter(sixMonths, listCount: Int(nights)!)
            .verifyMonthFilter(threeMonths, listCount: Int(nights)!)
            .verifyMonthFilter(currentMonth, listCount: 0)
            .verifyAccountActivity(item: .noActivityText, with: noActivityText)
            .verifyMonthFilter(currentYear, listCount: Int(nights)!)
        
        // Filter Rewards and View Rewards List item
            .verifyChipSelected(chip: rewards, listCount: 1)
        let rewardsItem = try accountActivityPage.viewActivityListItem(with: rewardDescription)
            .verifyActivityListItem(
                AccountActivityListItemModel(
                date: rewardDate,
                awardType: rewardAwardType,
                description: rewardDescription,
                points: rewardPoints))
        
        // View Rewards Activity Detail Page
        accountActivityPage = try rewardsItem.selectItem()
            .verifyActivityDetails(
                AccountActivityDetailModel(
                    navigationHeaderTitle: rewardDescription,
                    activityDetailDate: rewardDate,
                    pointsValue: rewardPointsValue,
                    pointsDescription: pointsActivityLabel,
                    canceledAcitionText: "\(rewardDate) 0")) // Is this format correct?
            .goBack()
        
        // Filter Hotel Stays and View Hotel Stay List item (first item)
            .verifyChipSelected(chip: stays, listCount: 2)
        let hotelStay = try accountActivityPage.viewActivityListItem(with: hotelStayDescription)
            .verifyActivityListItem(
                AccountActivityListItemModel(
                date: hotelStayDate,
                awardType: hotelStayAwardType,
                description: hotelStayDescription,
                points: hotelStayPoints))
        
        // View Rewards Activity Detail Page
        accountActivityPage = try hotelStay.selectItem()
            .verifyActivityDetails(
                AccountActivityDetailModel(
                    navigationHeaderTitle: hotelStayDetailDescription,
                    activityDetailDate: hotelStayDate,
                    nightsLabel: hotelStayNightsLabel,
                    nightsValue: hotelStayNightsValue,
                    pointsLabel: pointsActivityLabel,
                    totalPoints: hotelStayPointsValue,
                    basePoints: hotelStayBasePoints,
                    elitePoints: hotelStayElitePoints,
                    hotelBillPrepText: hotelStayBillPrepText,
                    hotelBillPrepSubText: hotelStayBillPrepSubText,
                    addressLabel: hotelStayAddressLabel,
                    addressButton: hotelStayAddress,
                    phoneNumberButton: hotelStayPhoneNumber))
            .goBack()
        
        // Filter Bonuses and view Bonus List item (first item)
            .verifyChipSelected(chip: bonuses, listCount: 1)
        let bonusItem = try accountActivityPage.viewActivityListItem(with: bonusDescription)
            .verifyActivityListItem(
                AccountActivityListItemModel(
                date: bonusDate,
                awardType: bonusAwardType,
                description: bonusDescription,
                points: bonusPoints))
        
        // View Rewards Activity Detail Page
        accountActivityPage = try bonusItem.selectItem()
            .verifyActivityDetails(
                AccountActivityDetailModel(
                    navigationHeaderTitle: bonusDescription,
                    activityDetailDate: bonusDate,
                    pointsValue: bonusPointsValue,
                    pointsDescription: pointsActivityLabel,
                    canceledAcitionText: "Canceled \(bonusDate) 250,000")) // Is this format correct?
            .goBack()
        
        // Filters with filter chip
        // Rewards
            .verifyChipSelected(chip: rewards, listCount: 1)
            .assertTrue(try rewardsItem.isShowing())
        
        // All Types
            .verifyChipSelected(chip: allTypes, listCount: Int(nights)!)
        
        // Stays
            .verifyChipSelected(chip: stays, listCount: 2)
            .assertTrue(try hotelStay.isShowing())
        
        // Bonuses
            .verifyChipSelected(chip: bonuses, listCount: 1)
            .assertTrue(try bonusItem.isShowing())
        
        // Other
            .verifyChipSelected(filterChip: "奖赏", listCount: 0)
            .verifyChipSelected(filterChip: "积分迁移", listCount: 0)
            .verifyChipSelected(filterChip: "徽章", listCount: 0)
            .verifyChipSelected(filterChip: "活动", listCount: 0)
            .verifyChipSelected(filterChip: "所有增加项", listCount: 3)
            .verifyChipSelected(filterChip: "所有扣减项", listCount: 0)
            .verifyChipSelected(filterChip: "所有符合项", listCount: 2)
            .assertTrue(try hotelStay.isShowing())
            .verifyAccountActivity(item: .missingStayButton, with: missingStay)
    }
    
    func testMonthlyBalances() throws {
        try loginWithActivity()
        
        // Filters based on mock data
        accountActivityPage = try accountActivityPage.verifyPage(title: title)
            .verifySelectedMonthFilter(for: monthlyBalances)
        
        // View summary list item for January
        try accountActivityPage.viewSummaryListItem(for: jan)
            .verifyActivityDetails(
                MonthlySummaryListItemModel(
                    summaryDate: jan,
                    startingBalanceLabel: startingBalanceLabel,
                    startingBalanceValue: janStartingBalance,
                    endingBalanceLabel: endingBalanceLabel,
                    endingBalanceValue: janEndingBalance))
        
        // View summary list item for March
        try accountActivityPage.viewSummaryListItem(for: march)
            .verifyActivityDetails(
                MonthlySummaryListItemModel(
                    summaryDate: march,
                    startingBalanceLabel: startingBalanceLabel,
                    startingBalanceValue: marchStartingBalance,
                    pointsEarnedLabel: pointsEarnedLabel,
                    pointsEarnedValue: marchPointsEarned,
                    endingBalanceLabel: endingBalanceLabel,
                    endingBalanceValue: marchEndingBalance))
    }
    
    func testNoAccountActivities() throws {
        try loginWithNoActivity()
        
        accountActivityPage = try accountActivityPage.verifyPage(title: title)
            .verifyAccountActivity(item: .noActivityText, with: noActivityText)
        // Verify page and top portion
        accountActivityPage = try accountActivityPage.verifyPage(title: title)
            .verifyPoints(label: pointsLabel, value: "0")
            .verifyNights(label: nightsLabel, value: "0")
            .verifyAccountActivity(item: .hotelBillText, with: hotelBillText)
            .verifyAccountActivity(item: .qualifyingActivity, with: qualifyingActivity)
            .verifyAccountActivity(item: .dateFilter, with: twentyFourMonths)
        
        // Filter All Types
            .verifyChipSelected(chip: allTypes, listCount: 0)
            .verifyAccountActivity(item: .noActivityText, with: noActivityText)
        
        // Filter Rewards and View Rewards List item
            .verifyChipSelected(chip: rewards, listCount: 0)
            .verifyAccountActivity(item: .noActivityText, with: noActivityText)
        
        // Filter Hotel Stays and View Hotel Stay List item (first item)
            .verifyChipSelected(chip: stays, listCount: 0)
            .verifyAccountActivity(item: .noActivityText, with: noActivityText)
        
        // Filter Bonuses and view Bonus List item (first item)
            .verifyChipSelected(chip: bonuses, listCount: 0)
            .verifyAccountActivity(item: .noActivityText, with: noActivityText)
        
        // Filters with filter chip
        // Rewards
            .verifyChipSelected(chip: rewards, listCount: 0)
            .verifyAccountActivity(item: .noActivityText, with: noActivityText)
        
        // All Types
            .verifyChipSelected(chip: allTypes, listCount: 0)
            .verifyAccountActivity(item: .noActivityText, with: noActivityText)
        
        // Stays
            .verifyChipSelected(chip: stays, listCount: 0)
            .verifyAccountActivity(item: .noActivityText, with: noActivityText)
        
        // Bonuses
            .verifyChipSelected(chip: bonuses, listCount: 0)
            .verifyAccountActivity(item: .noActivityText, with: noActivityText)
        
        // Other
            .verifyChipSelected(filterChip: "奖赏", listCount: 0)
            .verifyChipSelected(filterChip: "积分迁移", listCount: 0)
            .verifyChipSelected(filterChip: "徽章", listCount: 0)
            .verifyChipSelected(filterChip: "活动", listCount: 0)
            .verifyChipSelected(filterChip: "所有增加项", listCount: 0)
            .verifyChipSelected(filterChip: "所有扣减项", listCount: 0)
            .verifyChipSelected(filterChip: "所有符合项", listCount: 0)
            .verifyAccountActivity(item: .missingStayButton, with: missingStay)
    }
}


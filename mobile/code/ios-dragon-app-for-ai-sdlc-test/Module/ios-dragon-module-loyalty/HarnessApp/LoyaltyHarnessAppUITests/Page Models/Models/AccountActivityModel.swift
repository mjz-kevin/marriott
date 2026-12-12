//
//  AccountActivityModel.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/15/25.
//

struct AccountActivityListItemModel {
    var date: String
    var awardType: String
    var description: String
    var points: String        
}

struct AccountActivityDetailModel {
    var navigationHeaderTitle: String
    var activityDetailDate: String
    
    // Hotel Stay detail
    var nightsLabel: String?
    var nightsValue: String?
    var pointsLabel: String?
    var pointsValue: String?
    var totalPoints: String?
    var basePoints: String?
    var elitePoints: String?
    var hotelBillPrepText: String?
    var hotelBillPrepSubText: String?
    var addressLabel: String?
    var addressButton: String?
    var phoneNumberButton: String?
    
    // Other detail
    var pointsDescription: String?
    var canceledAcitionText: String?
        
}

struct MonthlySummaryListItemModel {
    var summaryDate: String
    var startingBalanceLabel: String
    var startingBalanceValue: String
    var pointsEarnedLabel: String?
    var pointsEarnedValue: String?
    var endingBalanceLabel: String
    var endingBalanceValue: String
}

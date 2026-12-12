//
//  AccountActivity.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/3/24.
//

import Foundation
import CommonUI

struct LoyaltyAccountActivity: Identifiable, Hashable {
    let id = UUID()
    
    var startDate: Date
    var endDate: Date?
    var postDate: Date
    var canceledActionString: String?
    var orderedActionString: String?
    var activityDescription: String?
    
    var baseEarning: Int = 0
    var eliteEarning: Int = 0
    var extraEarning: Int = 0
    var totalEarning: Int = 0
    var awardCount: Int = 0
    
    var qualifying: Bool = false
    var isCancelled: Bool = false
    
    var typeCode: String?
    var typeDescription: String?
    var awardDescription: String?
    var awardActionsDescription: String?
    var propertyName: String?
    var propertyAddress: PropertyAddress?
    var propertyBrandCode: String?
    var contactPhoneNumber: String?
    var hotelBills: [HotelBill]? = nil
}

struct HotelBill: Identifiable, Hashable {
    let id: String
    
    var amount: Decimal
    var currencyCode: String
    var confirmationNumber: String
    var propertyId: String
}

struct PropertyAddress: Hashable {
    var line1: String?
    var city: String?
    var postalCode: String?
    var stateProvinceCode: String?
    var countryDescription: String?
    var countryCode: String?
}

extension LoyaltyAccountActivity {
    var isHotelStay: Bool {
        return self.typeCode?.caseInsensitiveCompare("Stay") == .orderedSame
    }
}

// MARK: - Sample Data
extension LoyaltyAccountActivity: Samplable {
    static var sample: LoyaltyAccountActivity {
        LoyaltyAccountActivity(
            startDate: Date(),
            endDate: Calendar.current.date(byAdding: .day, value: 3, to: Date()),
            postDate: Calendar.current.date(byAdding: .day, value: 4, to: Date())!,
            activityDescription: "3-night stay at Sunshine Resort",
            baseEarning: 1000,
            eliteEarning: 200,
            extraEarning: 50,
            totalEarning: 1250,
            awardCount: 1,
            qualifying: true,
            propertyName: "Marriott Bethesda Downtown",
            propertyAddress: PropertyAddress(line1: "7707 Woodmont Avenue", city: "Bethesda", postalCode: "20814", stateProvinceCode: "MD", countryDescription: "United States"),
            contactPhoneNumber: "+1 (301) 276-7707",
            hotelBills: [
                HotelBill(id: "1", amount: 65234, currencyCode: "USD", confirmationNumber: "76801718", propertyId: "PHXGP"),
                HotelBill(id: "2", amount: 12345, currencyCode: "USD", confirmationNumber: "76801719", propertyId: "PHXGP"),
                HotelBill(id: "3", amount: 23456, currencyCode: "USD", confirmationNumber: "76801720", propertyId: "PHXGP")
            ]
//            activityType: .stay,
//            awardType: .none,
//            currencyType: .points,
//            partner: "Sunshine Resort",
//            propertyCode: "SR001"
        )
    }
    
    static let samples: [LoyaltyAccountActivity] = [
        .sample,
        LoyaltyAccountActivity(
            startDate: Date(),
            endDate: Calendar.current.date(byAdding: .day, value: 1, to: Date()),
            postDate: Calendar.current.date(byAdding: .day, value: 2, to: Date())!,
            activityDescription: "Roundtrip flight with AirMax",
            baseEarning: 2000,
            eliteEarning: 500,
            extraEarning: 100,
            totalEarning: 2600,
            awardCount: 2,
            qualifying: true,
            propertyName: "Marriott Bethesda Downtown",
            propertyAddress: PropertyAddress(line1: "7707 Woodmont Avenue", city: "Bethesda", postalCode: "20814", stateProvinceCode: "MD", countryDescription: "United States"),
            contactPhoneNumber: "+1 (301) 276-7707",
            hotelBills: [
                HotelBill(id: "1", amount: 65234, currencyCode: "USD", confirmationNumber: "76801718", propertyId: "PHXGP"),
                HotelBill(id: "2", amount: 12345, currencyCode: "USD", confirmationNumber: "76801719", propertyId: "PHXGP"),
                HotelBill(id: "3", amount: 23456, currencyCode: "USD", confirmationNumber: "76801720", propertyId: "PHXGP")
            ]
//            activityType: .stay,
//            awardType: .none,
//            currencyType: .miles,
//            partner: "AirMax",
//            propertyCode: nil
        ),
        LoyaltyAccountActivity(
            startDate: Date(),
            endDate: nil,
            postDate: Calendar.current.date(byAdding: .day, value: -1, to: Date())!,
            activityDescription: "Purchase of Reward Points",
            baseEarning: 0,
            eliteEarning: 0,
            extraEarning: 0,
            totalEarning: 500,
            awardCount: 0,
            qualifying: false,
//            activityType: .bonus,
//            awardType: .none,
//            currencyType: .points,
//            partner: nil,
//            propertyCode: nil
        ),
        LoyaltyAccountActivity(
            startDate: Date(),
            endDate: nil,
            postDate: Date(),
            activityDescription: "Special bonus activity",
            baseEarning: 0,
            eliteEarning: 0,
            extraEarning: 0,
            totalEarning: 1000,
            awardCount: 1,
            qualifying: false,
//            activityType: .bonus,
//            awardType: .none,
//            currencyType: .points,
//            partner: "Special Partner",
//            propertyCode: "SP001"
        ),
        LoyaltyAccountActivity(
            startDate: Calendar.current.date(byAdding: .day, value: -7, to: Date())!,
            endDate: Calendar.current.date(byAdding: .day, value: -5, to: Date()),
            postDate: Calendar.current.date(byAdding: .day, value: -3, to: Date())!,
            activityDescription: "Weekend Stay at Downtown Hotel",
            baseEarning: 800,
            eliteEarning: 150,
            extraEarning: 0,
            totalEarning: 950,
            awardCount: 1,
            qualifying: true
        ),
        LoyaltyAccountActivity(
            startDate: Calendar.current.date(byAdding: .day, value: -7, to: Date())!,
            endDate: Calendar.current.date(byAdding: .day, value: -5, to: Date()),
            postDate: Calendar.current.date(byAdding: .day, value: -3, to: Date())!,
            activityDescription: "Weekend Stay at Downtown Hotel",
            baseEarning: 800,
            eliteEarning: 150,
            extraEarning: 0,
            totalEarning: 950,
            awardCount: 1,
            qualifying: true
        ),
        LoyaltyAccountActivity(
            startDate: Calendar.current.date(byAdding: .day, value: -7, to: Date())!,
            endDate: Calendar.current.date(byAdding: .day, value: -5, to: Date()),
            postDate: Calendar.current.date(byAdding: .day, value: -3, to: Date())!,
            activityDescription: "Weekend Stay at Downtown Hotel",
            baseEarning: 800,
            eliteEarning: 150,
            extraEarning: 0,
            totalEarning: 950,
            awardCount: 1,
            qualifying: true
        ),
        LoyaltyAccountActivity(
            startDate: Calendar.current.date(byAdding: .day, value: -7, to: Date())!,
            endDate: Calendar.current.date(byAdding: .day, value: -5, to: Date()),
            postDate: Calendar.current.date(byAdding: .day, value: -3, to: Date())!,
            activityDescription: "Weekend Stay at Downtown Hotel",
            baseEarning: 800,
            eliteEarning: 150,
            extraEarning: 0,
            totalEarning: 950,
            awardCount: 1,
            qualifying: true
        ),
        LoyaltyAccountActivity(
            startDate: Calendar.current.date(byAdding: .day, value: -7, to: Date())!,
            endDate: Calendar.current.date(byAdding: .day, value: -5, to: Date()),
            postDate: Calendar.current.date(byAdding: .day, value: -3, to: Date())!,
            activityDescription: "Weekend Stay at Downtown Hotel",
            baseEarning: 800,
            eliteEarning: 150,
            extraEarning: 0,
            totalEarning: 950,
            awardCount: 1,
            qualifying: true
        ),
        LoyaltyAccountActivity(
            startDate: Calendar.current.date(byAdding: .day, value: -7, to: Date())!,
            endDate: Calendar.current.date(byAdding: .day, value: -5, to: Date())!,
            postDate: Calendar.current.date(byAdding: .day, value: -3, to: Date())!,
            activityDescription: "Weekend Stay at Downtown Hotel",
            baseEarning: 800,
            eliteEarning: 150,
            extraEarning: 0,
            totalEarning: 950,
            awardCount: 1,
            qualifying: true
        )
    ]
}

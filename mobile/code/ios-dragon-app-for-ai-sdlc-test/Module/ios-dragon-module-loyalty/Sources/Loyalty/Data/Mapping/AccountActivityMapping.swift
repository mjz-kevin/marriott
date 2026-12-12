//
//  AccountActivityMapping.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/30/25.
//

import Foundation
import UXL

struct MonthlyRewardSummary: Identifiable, Hashable {
    let id = UUID()
    var startDate: Date
    var endDate: Date
    var pointsEarned: Int
    var previousPointsBalance: Int
    var endingPointsBalance: Int
}

extension LoyaltyUXLGraph.IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation {
    func mapAccountActivity() -> [LoyaltyAccountActivity] {
        guard let activity = self.accountActivity?.edges else { return []}
        
        let formatter = DateFormatter.jsonDateFormat
        
        return activity.compactMap { edge -> LoyaltyAccountActivity? in
            guard let item = edge?.node, let itemStartDate = item.startDate, let itemPostDate = item.postDate, let startDate = formatter.date(from: itemStartDate), let postDate = formatter.date(from: itemPostDate)
            else {
                return nil
            }
            
            let endDate = formatter.date(from: item.endDate ?? "")
            
            let asLoyaltyAccountActivity = item.asLoyaltyAccountActivity
            let asLoyaltyAccountAwardActivity = item.asLoyaltyAccountAwardActivity

            let isCancelled: Bool
            if item.asLoyaltyAccountActivity == nil || (item.asLoyaltyAccountActivity?.actions?.count ?? 0) < 2 {
                isCancelled = false
            } else {
                let orderedItems = item.asLoyaltyAccountActivity?.actions?.filter { $0?.type?.code == "ordered" } ?? []
                let cancelledItems = item.asLoyaltyAccountActivity?.actions?.filter { $0?.type?.code == "canceled" } ?? []
                
                if orderedItems.count == cancelledItems.count {
                    let orderedEarnings = orderedItems.count > 0 ? orderedItems[0]?.totalEarning ?? 0 : 0
                    let cancelledEarnings = cancelledItems.count > 0 ? cancelledItems[0]?.totalEarning ?? 0 : 0
                    isCancelled = orderedEarnings + cancelledEarnings == 0
                } else {
                    isCancelled = false
                }
            }
            
            var awardDescription = asLoyaltyAccountAwardActivity?.description ?? ""
            var awardActionsDescription: String? = nil
            if let awardActions = asLoyaltyAccountAwardActivity?.actions, awardActions.count > 0 {
                awardDescription += " • \(awardActions.count) \(awardActions[0]?.status?.description ?? "")"
                awardActionsDescription = awardActions[0]?.status?.description
            }
            
            var propertyAddress: PropertyAddress? = nil
            var contactPhoneNumber: String? = nil
            var hotelName: String? = nil
            var brandCode: String? = nil
            var activityDescription: String? = item.description
            let typeCode: String? = asLoyaltyAccountActivity?.type?.code
            if let properties = item.properties, properties.count > 0, let firstProperty = properties[0] {
                if let contactInformation = firstProperty.contactInformation {
                    if let address = contactInformation.address {
                        propertyAddress = PropertyAddress(
                            line1: address.line1,
                            city: address.city,
                            postalCode: address.postalCode,
                            stateProvinceCode: address.stateProvince?.code,
                            countryDescription: address.country?.description,
                            countryCode: address.country?.code
                        )
                    }
                    if let phoneNumbers = contactInformation.contactNumbers, phoneNumbers.count > 0, let phoneNumber = phoneNumbers[0]?.phoneNumber?.original {
                        contactPhoneNumber = phoneNumber
                    }
                }
                hotelName = firstProperty.basicInformation?.name
                brandCode = firstProperty.basicInformation?.brand.code
                if (hotelName ?? "").nilIfBlank() != nil && typeCode?.caseInsensitiveCompare("Stay") == .orderedSame {
                    activityDescription = hotelName
                }
            }
            
            
            return LoyaltyAccountActivity(
                startDate: startDate,
                endDate: endDate,
                postDate: postDate,
                canceledActionString: getActionString(activity: item, typeCode: "canceled"),
                orderedActionString: getActionString(activity: item, typeCode: "ordered"),
                activityDescription: activityDescription,
                baseEarning: Int(asLoyaltyAccountActivity?.baseEarning?.rounded() ?? 0),
                eliteEarning: Int(asLoyaltyAccountActivity?.eliteEarning?.rounded() ?? 0),
                extraEarning: Int(asLoyaltyAccountActivity?.extraEarning?.rounded() ?? 0),
                totalEarning: Int(asLoyaltyAccountActivity?.totalEarning?.rounded() ?? 0),
                qualifying: asLoyaltyAccountActivity?.isQualifyingActivity ?? false,
                isCancelled: isCancelled,
                typeCode: typeCode,
                typeDescription: asLoyaltyAccountActivity?.type?.description,
                awardDescription: awardDescription,
                awardActionsDescription: awardActionsDescription,
                propertyName: hotelName,
                propertyAddress: propertyAddress,
                propertyBrandCode: brandCode,
                contactPhoneNumber: contactPhoneNumber
            )
        }
    }
    
    func getActionString(activity: LoyaltyUXLGraph.IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node, typeCode: String) -> String? {
        var dateString: String? = nil
        if let actions = activity.asLoyaltyAccountActivity?.actions, let typeAction = actions.last(where: { $0?.type?.code == typeCode }) {
            if let actionDate = typeAction?.actionDate, let date = DateFormatter.jsonDateFormat.date(from: actionDate) {
                let formatter = NumberFormatter()
                formatter.numberStyle = .decimal
                formatter.maximumFractionDigits = 0
                let points = formatter.string(from: NSNumber(value: typeAction?.totalEarning ?? 0)) ?? ""
                dateString = date.formatted(date: .long, time: .omitted) + " " + points
                if typeAction?.totalEarning != 0 && typeAction?.type?.code.caseInsensitiveCompare("Bonus") != .orderedSame {
                    dateString = (typeAction?.type?.code != "canceled" ? typeAction?.type?.description ?? "" : "") + " " + dateString!
                }
            }
        }
        
        return dateString
    }
    
    func mapRewardsSummary() -> [MonthlyRewardSummary] {
        guard let monthlySummaries = self.rewardsSummary?.monthly else {
            return []
        }
        
        let formatter = DateFormatter.jsonDateFormat
        
        return monthlySummaries.compactMap { summary in
            guard let summary,
                  let startDate = formatter.date(from: summary.startDate ?? ""),
                  let endDate = formatter.date(from: summary.endDate ?? ""),
                  let pointsEarned = summary.pointsEarned,
                  let previousPointsBalance = summary.previousPointsBalance,
                  let endingPointsBalance = summary.endingPointsBalance else {
                return nil
            }
            
            return MonthlyRewardSummary(
                startDate: startDate,
                endDate: endDate,
                pointsEarned: Int(pointsEarned),
                previousPointsBalance: Int(previousPointsBalance),
                endingPointsBalance: Int(endingPointsBalance))
        }
    }
}


extension DateFormatter {
    static var jsonDateFormat: DateFormatter {
        let isoFormatter = DateFormatter()
        isoFormatter.dateFormat = "yyyy-MM-dd"
        
        return isoFormatter
    }
}

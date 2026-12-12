//
//  LoyaltyInformationMapping.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/18/25.
//

import Foundation
import Common

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data {
   func mapLoyaltyInformation() -> LoyaltyInformation? {
       guard let loyaltyInformation = self.customer.loyaltyInformation else { return nil }
       
       guard let rewards = loyaltyInformation.mapGuestRewards() else { return nil }
       
       let rewardsSummary = loyaltyInformation.mapRewardsSummary()
       let awards = loyaltyInformation.mapAwards()
       
       let programPartners = loyaltyInformation.mapProgramPartners()
       
       return .init(rewards: rewards, rewardsSummary: rewardsSummary, awards: awards, programPartners: programPartners)
   }
}

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation {
    func mapProgramPartners() -> ProgramPartnerInformation {
        let coBrands = self.programPartners?.coBrands?.compactMap { coBrand -> CoBrand? in
            guard let code = coBrand?.partner?.code, let description = coBrand?.partner?.description else { return nil }
            return CoBrand(code: code, description: description)
        } ?? []
        
        let associations = self.programPartners?.associations?.compactMap { association -> ProgramAssociation? in
            guard let code = association?.association?.description else { return nil }
            return ProgramAssociation(rawValue: code)
        } ?? []
        
        return ProgramPartnerInformation(coBrands: coBrands, associations: associations)
    }
}

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation {
    func mapAwards() -> [GuestAward] {
        let edges = self.certificates?.edges ?? []

        let fna = edges.compactMap { edge -> GuestAward? in
            guard let certificate = edge?.node,
                  let name = certificate.awardType?.description,
                  let expirationDate = certificate.expirationDate?.parsedDate,
                  let code = certificate.awardType?.code

            else { return nil }

            return GuestAward(type: .freeNightAward, name: name, expires: expirationDate, count: 1, certificateNumber: certificate.certificateNumber, code: code)
        }

        // Try nightlyUpgradeAwards first, fallback to suiteNightAwards if empty
        var una = self.nightlyUpgradeAwards?.available?.details?.compactMap { detail -> GuestAward? in
            guard let detail = detail, let count = detail.count, let expirationDate = detail.expirationDate?.parsedDate else { return nil }

            let suffix = String(localized: LocalizedStringResource("Nightly Upgrade Awards", bundle: .atURL(Bundle.module.bundleURL)))
            let name =  "\(count) \(suffix)"
            return GuestAward(type: .nightlyUpgrade, name: name, expires: expirationDate, count: count)
        } ?? []

        // Fallback to suiteNightAwards if nightlyUpgradeAwards is empty
        if una.isEmpty {
            una = self.suiteNightAwards?.available?.details?.compactMap { detail -> GuestAward? in
                guard let detail = detail, let count = detail.count, let expirationDate = detail.expirationDate?.parsedDate else { return nil }

                let suffix = String(localized: LocalizedStringResource("Nightly Upgrade Awards", bundle: .atURL(Bundle.module.bundleURL)))
                let name = "\(count) \(suffix)"
                return GuestAward(type: .nightlyUpgrade, name: name, expires: expirationDate, count: count)
            } ?? []
        }

        return fna + una
    }
}

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation {
    func mapRewardsSummary() -> [GuestRewardsYearlySummary] {
        return self.rewardsSummary?.yearly?.compactMap { yearlySummary -> GuestRewardsYearlySummary? in
            guard let yearlySummary = yearlySummary else { return nil }

            let details = yearlySummary.nonStayNightsDetails?.compactMap { detail -> GuestRewardYearlyNonStayNightDetail? in
                guard let detail = detail, let code = detail.code, let description = detail.description, let subtotal = detail.subtotal else { return nil }
                return GuestRewardYearlyNonStayNightDetail(code: code, description: description, subTotal: subtotal)
            } ?? []
            
            let promotionDetails = details.first(where: {$0.code.caseInsensitiveCompare("Promotion") == .orderedSame})
            let creditCardRewardsDetails = details.first(where: {$0.code.caseInsensitiveCompare("Visa") == .orderedSame})
            let rewardsEventsDetails = details.first(where: {$0.code.caseInsensitiveCompare("Rwd Event") == .orderedSame})

            return GuestRewardsYearlySummary(
                year: yearlySummary.year,
                nonStayNights: yearlySummary.nonStayNights ?? 0,
                paidNights: yearlySummary.paidNights ?? 0,
                stayNights: yearlySummary.stayNights ?? 0,
                totalNights: yearlySummary.totalNights ?? 0,
                totalRevenue: yearlySummary.totalRevenue ?? 0,
                redemptionNights: yearlySummary.redemptionNights ?? 0,
                promotionNights: promotionDetails?.subTotal ?? 0,
                creditCardNights: creditCardRewardsDetails?.subTotal ?? 0,
                rewardsEventsNights: rewardsEventsDetails?.subTotal ?? 0,
                nonStayNightsDetails: details
            )
        } ?? []
    }
}


extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation {
    func mapGuestRewards() -> GuestRewards? {
        guard let rewards, let number = rewards.number else { return nil }
        
        
        let currentPointsBalance = rewards.currentPointBalance ?? 0
        let currencyCode = rewards.currency?.code ?? "HP"
        let currencyDescription = rewards.currency?.description ?? "points"
//        let encryptedNumber = rewards.encryptedNumber ?? ""
        
        let totalRevenue = rewards.totalRevenue ?? 0
        
        
        let enrollmentDate = rewards.enrollmentDate?.parsedDate ?? Date()
        let datePointsExpire = rewards.datePointsExpire?.parsedDate
        let lastQualifyingActivityDate = rewards.lastQualifyingActivityDate?.parsedDate
        
        let eliteLifetimeCode = rewards.eliteLifetimeLevel?.code
        let eliteLifetimeDescription = rewards.eliteLifetimeLevel?.description
        let eliteLifetimeNights = rewards.eliteLifetimeNights ?? 0
        let eliteNightsToAchieve = rewards.eliteNightsToAchieveNext ?? 0
        let eliteNightsToRenewCurrent = rewards.eliteNightsToRenewCurrent ?? 0
        let eliteTenure: [EliteTenure] = rewards.eliteTenure?.details?.compactMap {
            guard let code = $0?.code, let years = $0?.years else { return nil }
            return EliteTenure(code: code, years: years)
        } ?? []
        let isExempt = rewards.isExempt ?? false
        let achieveLevelReasonCode = rewards.achieveLevelReasonCode
        
        let levelCode = rewards.levelType?.code ?? "MRD"
        let rewardsLevel = rewards.level.flatMap { RewardsLevel(code: $0.code) }
        
        let nextLevelTypeDescription = rewards.nextLevelType?.description
        let nextLevelTypeCode = rewards.nextLevelType?.code
        
        let loyaltyTierLevelType = LoyaltyTierLevelType(rawValue: levelCode) ?? .BASIC_MGD_MEMBER
        let loyaltyTier = loyaltyTierLevelType.loyaltyTier
        
        var ambassadorContactInfo: AmbassadorContactInfo? = nil
        if let ambassadorInfo = rewards.ambassadorInfo {
            ambassadorContactInfo = AmbassadorContactInfo(
                emailAddress: ambassadorInfo.email,
                name: ambassadorInfo.name,
                phoneNumber: ambassadorInfo.phone,
                workSchedule: ambassadorInfo.workHours?.compactMap {
                    $0?.schedule
                }.joined(separator: "\n")
            )
        }
        
        let loyaltyPartners: [LoyaltyPartner] = rewards.partners?.compactMap { partner in
            if let partner, let code = partner.code, let account = partner.account {
                return LoyaltyPartner(partnerCode: code, account: account)
            } else {
                return nil
            }
        } ?? []
        
        return .init(number: number,
                     currentPointsBalance: currentPointsBalance,
                     currencyCode: currencyCode,
                     currencyDescription: currencyDescription,
                     totalRevenue: totalRevenue,
                     enrollmentDate: enrollmentDate,
                     datePointsExpire: datePointsExpire,
                     lastQualifyingActivityDate: lastQualifyingActivityDate,
                     eliteLifetimeCode: eliteLifetimeCode,
                     eliteLifetimeDescription: eliteLifetimeDescription,
                     eliteLifetimeNights: eliteLifetimeNights,
                     eliteNightsToAchieve: eliteNightsToAchieve,
                     eliteNightsToRenewCurrent: eliteNightsToRenewCurrent,
                     eliteTenure: eliteTenure,
                     nextLevelTypeDescription: nextLevelTypeDescription,
                     nextLevelTypeCode: nextLevelTypeCode,
                     isExempt: isExempt,
                     achieveLevelReasonCode: achieveLevelReasonCode,
                     loyaltyTier: loyaltyTier,
                     loyaltyTierLevelType: loyaltyTierLevelType,
                     rewardsLevel: rewardsLevel,
                     ambassadorContactInfo: ambassadorContactInfo,
                     partners: loyaltyPartners
        )
    }
        
}


//"rewards": {
//  "__typename": "Rewards",
//  "achieveLevelReasonCode": "UP",
//  "number": "523301614",
//  "lifetimePoints": null,
//  "currentPointBalance": 99689689,
//  "currentPointsBalanceDistribution": null,
//  "currency": {
//    "__typename": "Lookup",
//    "code": "HP",
//    "description": "points"
//  },
//  "programs": [
//    {
//      "__typename": "RewardProgramType",
//      "code": "HGA",
//      "description": "Marriott Rewards"
//    }
//  ],
//  "encryptedNumber": null,
//  "level": {
//    "__typename": "Lookup",
//    "code": "P",
//    "description": "Platinum"
//  },
//  "levelType": {
//    "__typename": "Lookup",
//    "code": "PAC",
//    "description": "Platinum Elite"
//  },
//  "nextLevel": {
//    "__typename": "Lookup",
//    "code": "P",
//    "description": "Platinum"
//  },
//  "nextLevelType": {
//    "__typename": "Lookup",
//    "code": "PPC",
//    "description": "Platinum Premier Elite"
//  },
//  "totalRevenue": 3363,
//  "otpOverride": null,
//  "partners": [],
//  "enrollmentDate": "2023-08-01",
//  "eliteLifetimeLevel": null,
//  "datePointsExpire": "2025-08-01",
//  "lastQualifyingActivityDate": "2024-03-01",
//  "eliteLifetimeNights": 12,
//  "eliteNightsToAchieveNext": 63,
//  "eliteNightsToRenewCurrent": 38,
//  "fiveStar": null,
//  "vistanaPointsExpired": null,
//  "isExempt": false,
//  "eliteTenure": {
//    "__typename": "RewardEliteTenure",
//    "details": [
//      {
//        "__typename": "RewardEliteLevelTenureType",
//        "years": 1,
//        "code": "elite-gold-tenure",
//        "description": "Elite Gold Tenure"
//      },
//      {
//        "__typename": "RewardEliteLevelTenureType",
//        "years": 1,
//        "code": "elite-platinum-tenure",
//        "description": "Elite Platinum Tenure"
//      },
//      {
//        "__typename": "RewardEliteLevelTenureType",
//        "years": 1,
//        "code": "elite-silver-tenure",
//        "description": "Elite Silver Tenure"
//      }
//    ]
//  }
//},

//"rewardsSummary": {
//  "__typename": "RewardsSummary",
//  "yearly": [
//    {
//      "__typename": "RewardYearlySummary",
//      "nonStayNights": 1,
//      "nonStayNightsDetails": [
//        {
//          "__typename": "RewardYearlyNonStayNightDetail",
//          "code": "Promotion",
//          "description": "Promotional",
//          "subtotal": 1
//        },
//        {
//          "__typename": "RewardYearlyNonStayNightDetail",
//          "code": "Visa",
//          "description": "Marriott Rewards Credit Card",
//          "subtotal": 0
//        },
//        {
//          "__typename": "RewardYearlyNonStayNightDetail",
//          "code": "Rwd Event",
//          "description": "Rewarding Events",
//          "subtotal": 0
//        }
//      ],
//      "paidNights": 5,
//      "stayNights": 11,
//      "totalNights": 12,
//      "totalRevenue": 3363,
//      "redemptionNights": 6,
//      "year": 2025
//    }
//  ]
//},

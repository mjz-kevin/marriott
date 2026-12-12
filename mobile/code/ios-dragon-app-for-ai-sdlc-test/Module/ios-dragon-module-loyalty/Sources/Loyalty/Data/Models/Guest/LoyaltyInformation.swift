//
//  LoyaltyInformation.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/19/25.
//
import Common
import Foundation

struct LoyaltyInformation: Sendable, Codable {
    static let expirationDays: Int = 60
    var rewards: GuestRewards
    var rewardsSummary: [GuestRewardsYearlySummary] = []
    var awards: [GuestAward] = []
    var awardsCount: Int {
        awards.filter { !$0.isExpired }.reduce(0) { $0 + $1.count }
    }
    
    var expiringAwardsCount: Int {
        awards
            .filter { $0.expires.isExpiringWithin(days: Self.expirationDays) }
            .reduce(0) { $0 + $1.count }
    }
    var programPartners: ProgramPartnerInformation? = nil
}

enum ProgramAssociation: String, Codable {
    case franchiseOwner = "Franchise Owner"
    case residencesClubMember = "RZ Club Member"
    case residenceOwner = "RZ Residence Owner"
}

struct ProgramPartnerInformation: Codable {
    var coBrands: [CoBrand] = []
    var associations: [ProgramAssociation] = []
}

struct CoBrand: Codable {
    var code: String
    var description: String
}


// MARK: - Sample Data
extension LoyaltyInformation: Samplable {
    static var sample: Self {
        .init(
            rewards: .sample,
            rewardsSummary: .samples
        )
    }
}



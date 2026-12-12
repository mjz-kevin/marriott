//
//  LoyaltyTierLevelType.swift
//  Common
//
//  Created by Bain Kennedy on 10/9/24.
//
import Foundation

public enum LoyaltyTierLevelType: String, Sendable, Codable {
    case BASIC_MRD_MEMBER = "MRD"
    case BASIC_MGD_MEMBER = "MGD"
    
    case SILVER_LIFETIME_MEMBER = "SLR"
    case SILVER_ACHIEVER_MEMBER = "SAC"
    case SILVER_REFERRAL_MEMBER = "SAR"
   
    case GOLD_LIFETIME_MEMBER = "GLR"
    case GOLD_ACHIEVER_MEMBER = "GAC"
    case GOLD_REFERRAL_MEMBER = "GAR"

    case PLATINUM_LIFETIME_MEMBER = "PLR"
    case PLATINUM_ACHIEVER_MEMBER = "PAC"
    case PLATINUM_REFERRAL_MEMBER = "PAR"

    case TITANIUM_ACHIEVER_MEMBER = "PPC" // formerly Platinum Premier Achiever
    case TITANIUM_REFERRAL_MEMBER = "PPR" // formerly Platinum Premier Referral
    case TITANIUM_LIFETIME_ELITE_MEMBER = "PL7" // formerly Platinum Premier Lifetime Elite

    case AMBASSADOR_ACHIEVER_MEMBER = "PFS"
    case AMBASSADOR_REFERRAL_MEMBER = "PFR"
    
    public var loyaltyTier: LoyaltyTier {
        switch self {
        case .BASIC_MGD_MEMBER, .BASIC_MRD_MEMBER: return .member
        case .SILVER_ACHIEVER_MEMBER, .SILVER_REFERRAL_MEMBER, .SILVER_LIFETIME_MEMBER: return .silver
        case .GOLD_ACHIEVER_MEMBER, .GOLD_REFERRAL_MEMBER, .GOLD_LIFETIME_MEMBER: return .gold
        case .PLATINUM_ACHIEVER_MEMBER, .PLATINUM_REFERRAL_MEMBER, .PLATINUM_LIFETIME_MEMBER: return .platinum
        case .TITANIUM_ACHIEVER_MEMBER, .TITANIUM_REFERRAL_MEMBER, .TITANIUM_LIFETIME_ELITE_MEMBER: return .titanium
        case .AMBASSADOR_ACHIEVER_MEMBER, .AMBASSADOR_REFERRAL_MEMBER: return .ambassador
        }
    }
    
    public var isLifetime: Bool {
        switch self {
        case .SILVER_LIFETIME_MEMBER, .GOLD_LIFETIME_MEMBER, .PLATINUM_LIFETIME_MEMBER, .TITANIUM_LIFETIME_ELITE_MEMBER: return true
        default:
            return false 
        }
    }
}

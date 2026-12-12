import Foundation

/// Bonvoy `rewards.level.code` (not `levelType`).
/// Titanium / Ambassador keep display in `levelType` (PPC / PFR) but `level` stays `P`.
public enum RewardsLevel: String, Sendable, Codable, Equatable {
    case member = "R"
    case silver = "S"
    case gold = "G"
    case platinum = "P"

    public init?(code: String) {
        switch code.uppercased() {
        case "R", "M":
            self = .member
        case "S":
            self = .silver
        case "G":
            self = .gold
        case "P":
            self = .platinum
        default:
            return nil
        }
    }

    /// CMS V2 welcome-gift keys only have Gold / Platinum buckets.
    public var welcomeGiftTierToken: String? {
        switch self {
        case .gold:
            return "Gold"
        case .platinum:
            return "Platinum"
        case .member, .silver:
            return nil
        }
    }
}

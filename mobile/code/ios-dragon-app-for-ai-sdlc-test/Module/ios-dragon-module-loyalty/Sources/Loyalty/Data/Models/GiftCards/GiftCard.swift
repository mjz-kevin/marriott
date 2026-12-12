//
//  GiftCard.swift
//  Loyalty
//
//  Created by mhou516 on 5/25/26.
//

import Common
import Foundation

struct GiftCards: Sendable, Equatable {
    let altCustomerId: String
    let giftCards: [GiftCard]
}

struct GiftCardFAQ: Sendable, Equatable, Identifiable {
    let question: String
    let answer: String
    let order: Int

    var id: String { "\(order)-\(question)" }
}

struct GiftCard: Sendable, Equatable, Identifiable {
    let cardType: GiftCardType
    let cardCurrency: String?
    let cardCurrencyCode: String?
    let cardISO: String?
    let cardStatus: GiftCardStatus?
    let certificateBalance: Double?
    let certificateExpirationDate: String?
    let hasHoldNotLost: Bool?
    let isStoredValue: Bool?
    let message: String?
    let senderName: String?
    let serialNumber: String?
    var cardSeen: Bool

    var id: String {
        cardKey ?? [cardISO, serialNumber].compactMap { $0 }.joined(separator: "-")
    }

    var cardKey: String? {
        guard let cardISO, !cardISO.isEmpty, let serialNumber, !serialNumber.isEmpty else {
            return nil
        }
        return cardISO + serialNumber
    }

    var isNewCard: Bool {
        false //Will never display new tag for S16, will cover this feature in S17
    }

    var isPromotional: Bool {
        expirationDate != nil
    }

    var apiDisplayStatus: GiftCardDisplayStatus? {
        guard let cardStatus else { return nil }
        switch cardStatus {
        case .active:
            return .active
        case .expired:
            return .expired
        case .inactive:
            return .inactive
        case .onHold:
            return hasHoldNotLost == true ? .locked : .lost
        case .canceled, .cancelledForRemittance, .dead, .fraud, .reissued, .unknown:
            return .other
        }
    }

    var displayStatus: GiftCardDisplayStatus {
        if apiDisplayStatus == .locked { return .locked }
        if apiDisplayStatus == .lost { return .lost }
        if isExpired { return .expired }
        if let balance = certificateBalance, balance <= 0 { return .usedUp }
        if isExpiringSoon { return .expiringSoon }
        return apiDisplayStatus ?? .other
    }

    var isDisplayable: Bool {
        guard isStoredValue != true else { return false }
        guard !isNewCard else { return true }
        return displayStatus.isDisplayable
    }

    var expirationDate: Date? {
        certificateExpirationDate?.giftCardExpirationDate
    }

    var hasPassedExpirationDate: Bool {
        guard let expirationDate else { return false }
        let calendar = Calendar.current
        return calendar.startOfDay(for: expirationDate) < calendar.startOfDay(for: Date())
    }

    var isExpired: Bool {
        apiDisplayStatus == .expired || hasPassedExpirationDate
    }

    static let expiringSoonDayWindow = 90

    var isExpiringSoon: Bool {
        guard isPromotional, !isExpired, let expirationDate else { return false }
        return expirationDate.isExpiringWithin(days: Self.expiringSoonDayWindow)
    }

    var isAvailableWalletCard: Bool {
        displayStatus.isAvailableWalletCard
    }
}

//Display Text
extension GiftCard {
    var displayBalanceAmountNumberText: String? {
        guard let certificateBalance else { return nil }
        return String(format: "%.2f", certificateBalance)
    }
    
    var displayExpirationDateText: String? {
        guard let expirationDate else { return nil }
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "zh_Hans_CN")
        formatter.dateFormat = "yyyy年M月d日"
        return formatter.string(from: expirationDate)
    }
}

private extension String {
    var giftCardExpirationDate: Date? {
        if let date = DateFormatter.date(
            string: self,
            format: .medium(.hyphen)
        ) {
            return date
        }
        return parsedDate
    }

    var giftCardTransactionDate: Date? {
        if let date = DateFormatter.date(
            string: self,
            format: .medium(.hyphen)
        ) {
            return date
        }
        return parsedDate
    }
}

struct GiftCardOperationResult: Sendable, Equatable {
    let cardISO: String?
    let serialNumber: String?
    let certificateBalance: Double?
}

struct GiftCardInfo: Sendable, Equatable {
    let cardNumber: String?
    let securityCode: String?
}

struct GiftCardTransactionHistory: Sendable, Equatable {
    let totalRows: Int
    let transactions: [GiftCardTransaction]
}

struct GiftCardTransaction: Sendable, Equatable, Identifiable {
    let amount: String
    let storeName: String?
    let transactionLocalDate: String
    let transactionLocalTime: String

    var id: String {
        [amount, storeName, transactionLocalDate, transactionLocalTime].compactMap { $0 }.joined(separator: "-")
    }

    var displayStoreName: String {
        storeName?.nilIfBlank() ?? "--"
    }

    var displayTransactionDateText: String {
        guard let date = transactionLocalDate.giftCardTransactionDate else {
            return transactionLocalDate
        }
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "zh_Hans_CN")
        formatter.dateFormat = "yyyy年M月d日"
        return formatter.string(from: date)
    }

    var displayAmountText: String {
        let trimmedAmount = amount.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedAmount.isEmpty else { return "--" }
        let isDebit = trimmedAmount.hasPrefix("-")
        var unsignedAmount = trimmedAmount.hasPrefix("-") || trimmedAmount.hasPrefix("+")
            ? String(trimmedAmount.dropFirst())
            : trimmedAmount
        unsignedAmount = unsignedAmount.trimmingCharacters(in: .whitespacesAndNewlines)
        if unsignedAmount.hasPrefix("$") {
            unsignedAmount.removeFirst()
        }
        unsignedAmount = unsignedAmount.trimmingCharacters(in: .whitespacesAndNewlines)
        return "\(isDebit ? "-" : "+")$\(unsignedAmount)"
    }
}

enum GiftCardType: String, Sendable {
    case existing
    case new
}

enum GiftCardActionType: Sendable {
    case cancel
    case hold
    case report
    case restore
}

enum GiftCardStatus: String, Sendable {
    case active = "ACTIVE"
    case canceled = "CANCELED"
    case cancelledForRemittance = "CANCELLED_FOR_REMITTANCE"
    case dead = "DEAD"
    case expired = "EXPIRED"
    case fraud = "FRAUD"
    case inactive = "INACTIVE"
    case onHold = "ON_HOLD"
    case reissued = "REISSUED"
    case unknown = "UNKNOWN"
}

enum GiftCardDisplayStatus: Sendable, Equatable {
    case active
    case expiringSoon
    case usedUp
    case expired
    case inactive
    case locked
    case lost
    case other

    var isDisplayable: Bool {
        switch self {
        case .active, .expiringSoon, .usedUp, .expired, .locked, .lost:
            return true
        case .inactive, .other:
            return false
        }
    }

    var isAvailableWalletCard: Bool {
        self == .active || self == .expiringSoon
    }

    var unavailableGroupSortOrder: Int {
        switch self {
        case .locked: 0
        case .usedUp: 1
        case .expired: 2
        case .lost: 3
        default: Int.max
        }
    }

    var statusText: LocalizedStringResource? {
        switch self {
        case .active: .GiftCards.giftCardsStatusAvailable
        case .expiringSoon: .GiftCards.giftCardsStatusExpiringSoon
        case .usedUp: .GiftCards.giftCardsStatusUsedUp
        case .expired: .GiftCards.giftCardsStatusExpired
        case .locked: .GiftCards.giftCardsStatusLocked
        case .lost: .GiftCards.giftCardsStatusLost
        case .inactive, .other: nil
        }
    }

    var isDimmed: Bool {
        self == .locked || self == .usedUp || self == .expired || self == .lost
    }

    var usesUnavailableBackground: Bool {
        self == .expired || self == .lost
    }
}

struct GiftCardWalletSummary: Sendable, Equatable {
    let cards: [GiftCard]
    var newCards: [GiftCard] = []

    var totalCount: Int { cards.count }

    var expiredCount: Int {
        cards.filter(\.isExpired).count
    }

    var expiringSoonCount: Int {
        cards.filter(\.isExpiringSoon).count
    }

    static let empty = GiftCardWalletSummary(cards: [])

    static func totalCards(allCards: [GiftCard]) -> GiftCardWalletSummary {
        GiftCardWalletSummary(cards: allCards.filter(\.isDisplayable))
    }

    var walletLists: GiftCardWalletLists {
        GiftCardWalletLists(cards: cards)
    }
    
    func hasNewGiftCards(_ previousGiftCardsCount: Int) -> Bool {
        totalCount > (previousGiftCardsCount ?? 0)
    }
}

enum GiftCardStatusTag: Equatable {
    case new
    case expiringSoon(count: Int)

    var giftCardsDetailSubtitleText: LocalizedStringResource {
        switch self {
        case .new: .Loyalty.walletHubNewAwardsTag
        case .expiringSoon(let count): .Loyalty.walletDetailExpiringGiftCards(count)
        }
    }

    var hubPillAccessibilityIdentifier: String {
        switch self {
        case .new: "walletHubRewardsNewTag"
        case .expiringSoon: "walletHubRewardsExpiringSoonTag"
        }
    }
}

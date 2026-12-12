//
//  GiftCardMockData.swift
//  Loyalty
//
//  Created by czhan767 on 2026/6/12.
//

import Foundation

// MARK: - Preview Data
enum GiftCardsPreviewData {
    static var walletLists: GiftCardWalletLists {
        GiftCardWalletLists(cards: allStatusCards)
    }

    static var allStatusCards: [GiftCard] {
        [
            mockCard(cardType: .existing, status: .active, balance: 100, expirationDaysFromNow: 30, serialNumber: "100001"),
            mockCard(cardType: .existing, status: .active, balance: 150, expirationDaysFromNow: 180, serialNumber: "100002"),
            mockCard(cardType: .new, status: .active, balance: 200, expirationDaysFromNow: nil, serialNumber: "100003"),
            mockCard(cardType: .existing, status: .active, balance: 120, expirationDaysFromNow: nil, serialNumber: "100004"),
            mockCard(cardType: .existing, status: .onHold, balance: 150, hasHoldNotLost: true, expirationDaysFromNow: 90, serialNumber: "200001"),
            mockCard(cardType: .existing, status: .active, balance: 0, expirationDaysFromNow: 120, serialNumber: "200002"),
            mockCard(cardType: .existing, status: .expired, balance: 0.64, expirationDaysFromNow: -30, serialNumber: "200003"),
            mockCard(cardType: .existing, status: .onHold, balance: 0.64, hasHoldNotLost: false, expirationDaysFromNow: nil, serialNumber: "200004"),
            mockCard(cardType: .existing, status: .inactive, balance: 0.64, expirationDaysFromNow: -60, serialNumber: "200005"),
        ]
    }

    private static func mockCard(
        cardType: GiftCardType,
        status: GiftCardStatus,
        balance: Double,
        hasHoldNotLost: Bool? = nil,
        expirationDaysFromNow: Int?,
        serialNumber: String
    ) -> GiftCard {
        GiftCard(
            cardType: cardType,
            cardCurrency: "USD",
            cardCurrencyCode: "840",
            cardISO: "603628",
            cardStatus: status,
            certificateBalance: balance,
            certificateExpirationDate: expirationDaysFromNow.map(mockExpirationDate),
            hasHoldNotLost: hasHoldNotLost,
            isStoredValue: false,
            message: nil,
            senderName: nil,
            serialNumber: serialNumber,
            cardSeen: cardType == .existing
        )
    }

    private static func mockExpirationDate(daysFromNow: Int) -> String {
        let date = Calendar.current.date(byAdding: .day, value: daysFromNow, to: Date()) ?? Date()
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        formatter.locale = Locale(identifier: "en_US_POSIX")
        return formatter.string(from: date)
    }
}

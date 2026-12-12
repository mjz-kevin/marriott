//
//  GiftCardWalletList.swift
//  Loyalty
//
//  Created by czhan767 on 2026/6/12.
//

import Foundation

/// Used for gift card available/unavailable group
struct GiftCardWalletLists: Equatable {
    let availableCards: [GiftCard]
    let unavailableCards: [GiftCard]

    init(cards: [GiftCard]) {
        let displayable = cards.filter(\.isDisplayable)
        let walletOrder = Dictionary(uniqueKeysWithValues: displayable.enumerated().map { ($1.id, $0) })

        availableCards = Self.sortAvailable(
            displayable.filter(\.isAvailableWalletCard),
            walletOrder: walletOrder
        )
        unavailableCards = Self.sortUnavailable(
            displayable.filter { !$0.displayStatus.isAvailableWalletCard },
            walletOrder: walletOrder
        )
    }

    private static func sortAvailable(_ cards: [GiftCard], walletOrder: [String: Int]) -> [GiftCard] {
        let promotional = cards.filter(\.isPromotional)
        let general = cards.filter { !$0.isPromotional }

        let sortedGeneral = general.sorted { lhs, rhs in
            if lhs.isNewCard != rhs.isNewCard {
                return lhs.isNewCard && !rhs.isNewCard
            }
            return (walletOrder[lhs.id] ?? 0) > (walletOrder[rhs.id] ?? 0)
        }
        let sortedPromotional = promotional.sorted { lhs, rhs in
            guard let left = lhs.expirationDate, let right = rhs.expirationDate else { return false }
            return left < right
        }

        return sortedPromotional + sortedGeneral
    }

    private static func sortUnavailable(_ cards: [GiftCard], walletOrder: [String: Int]) -> [GiftCard] {
        let groups = Dictionary(grouping: cards) { $0.displayStatus.unavailableGroupSortOrder }
        return [0, 1, 2, 3].compactMap { order in
            groups[order].map { sortAvailable($0, walletOrder: walletOrder) }
        }
        .flatMap { $0 }
    }

    func displayCards(includingUnavailable: Bool) -> [GiftCard] {
        guard includingUnavailable else { return availableCards }
        return availableCards + unavailableCards
    }
}

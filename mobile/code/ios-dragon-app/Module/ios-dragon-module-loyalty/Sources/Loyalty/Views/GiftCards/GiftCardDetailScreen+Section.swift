//
//  GiftCardDetailScreen+Section.swift
//  Loyalty
//
//  Created by iwang632 on 2026/6/12.
//

import Foundation
import Common

extension GiftCardDetailScreen {
    enum PaymentDetailsSection: Identifiable, Hashable {
        case numberAndPin(number: String, pin: String)
        case expirationDate(date: String, isExpired: Bool)
        case statusInstructions(StatusInstructionType)
        public var id: Self { self }
        
        public enum StatusInstructionType: Identifiable, Hashable {
            case lostOrStolenWarning
            case cardLocked
            public var id: Self { self }
        }
    }
    
    enum CardActions: Identifiable, Hashable {
        case lockOrUnlockCard
        case reportLostOrStolen
        case removeCard
        public var id: Self { self }
    }
    
    var cardActionSection: [GiftCardDetailScreen.CardActions] {
        var cardActionSection: [GiftCardDetailScreen.CardActions] = []
        let card = currentGiftCard ?? giftCard
        switch card.apiDisplayStatus {
        case .active:
            cardActionSection.append(.lockOrUnlockCard)
            cardActionSection.append(.reportLostOrStolen)
            cardActionSection.append(.removeCard)
        case .locked:
            cardActionSection.append(.lockOrUnlockCard)
        case .expired:
            cardActionSection.append(.removeCard)
        default:
            break
        }
        
        if card.displayStatus == .usedUp && !cardActionSection.contains(.removeCard) {
            cardActionSection.append(.removeCard)
        }
        return cardActionSection
    }
    
    var paymentDetailSection: [GiftCardDetailScreen.PaymentDetailsSection] {
        var paymentDetailItems: [GiftCardDetailScreen.PaymentDetailsSection] = []
        let status = currentGiftCard?.apiDisplayStatus ?? giftCard.apiDisplayStatus
        if let cardInfo,
           let cardNumber = cardInfo.cardNumber?.spaced(every: 4), status == .active {
            paymentDetailItems.append(
                .numberAndPin(
                    number: cardNumber ?? "",
                    pin: cardInfo.securityCode ?? ""
                )
            )
        }
        
        if let expirationDate = giftCard.expirationDate, status == .expired {
            let formattedDate = DateFormatter.string(date: expirationDate, format: .custom("MM/dd/yyyy"))
            paymentDetailItems.append(
                .expirationDate(
                    date: formattedDate,
                    isExpired: true
                )
            )
        }
        
        if status == .lost {
            paymentDetailItems.append(.statusInstructions(.lostOrStolenWarning))
        } else if status == .locked {
            paymentDetailItems.append(.statusInstructions(.cardLocked))
        }
        
        return paymentDetailItems
    }
}

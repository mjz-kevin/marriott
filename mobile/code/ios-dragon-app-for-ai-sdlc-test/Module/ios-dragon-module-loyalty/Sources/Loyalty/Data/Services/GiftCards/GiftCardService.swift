//
//  GiftCardService.swift
//  Loyalty
//
//  Created by mhou516 on 5/25/26.
//

import Apollo
import ApolloAPI
import Foundation
import UXL

protocol GiftCardService: Sendable {
    func fetchGiftCards(altCustomerId: String, email: String?) async throws -> GiftCards
    func fetchNewGiftCards(altCustomerId: String, email: String?) async throws -> GiftCards
    func addGiftCard(
        altCustomerId: String,
        cardDescription: String?,
        cardNumber: String,
        newSecurityCode: String?,
        securityCode: String?
    ) async throws -> GiftCards
    func removeGiftCard(altCustomerId: String, cardISO: String, serialNumber: String) async throws -> GiftCards
    func reportLostGiftCard(altCustomerId: String, cardISO: String, serialNumber: String) async throws -> GiftCardOperationResult
    func giftCardInfo(
        altCustomerId: String,
        cardISO: String,
        securityCode: String?,
        serialNumber: String
    ) async throws -> GiftCardInfo
    func fetchGiftCardTransactionHistory(
        altCustomerId: String,
        cardISO: String,
        endDate: String?,
        offset: Int?,
        serialNumber: String,
        showCurrency: Bool?,
        startDate: String?
    ) async throws -> GiftCardTransactionHistory
    func manageGiftCard(
        altCustomerId: String,
        actionType: GiftCardActionType,
        cardISO: String,
        securityCode: String?,
        serialNumber: String
    ) async throws -> GiftCardOperationResult
    func markGiftCardsAsSeen(altCustomerId: String, cards: [GiftCard]) async throws -> Bool
}

extension GiftCardService {
    func fetchGiftCards(altCustomerId: String) async throws -> GiftCards {
        try await fetchGiftCards(altCustomerId: altCustomerId, email: nil)
    }

    func fetchNewGiftCards(altCustomerId: String) async throws -> GiftCards {
        try await fetchNewGiftCards(altCustomerId: altCustomerId, email: nil)
    }

    func addGiftCard(altCustomerId: String, cardNumber: String, securityCode: String?) async throws -> GiftCards {
        try await addGiftCard(
            altCustomerId: altCustomerId,
            cardDescription: nil,
            cardNumber: cardNumber,
            newSecurityCode: nil,
            securityCode: securityCode
        )
    }

    func giftCardInfo(altCustomerId: String, cardISO: String, serialNumber: String) async throws -> GiftCardInfo {
        try await giftCardInfo(
            altCustomerId: altCustomerId,
            cardISO: cardISO,
            securityCode: nil,
            serialNumber: serialNumber
        )
    }

    func fetchGiftCardTransactionHistory(
        altCustomerId: String,
        cardISO: String,
        serialNumber: String
    ) async throws -> GiftCardTransactionHistory {
        try await fetchGiftCardTransactionHistory(
            altCustomerId: altCustomerId,
            cardISO: cardISO,
            endDate: nil,
            offset: nil,
            serialNumber: serialNumber,
            showCurrency: nil,
            startDate: nil
        )
    }
}

struct UXLGiftCardService: GiftCardService, ApolloWithFetcher {
    let apolloFetcher: ApolloAsync

    init(fetcher: ApolloAsync) {
        self.apolloFetcher = fetcher
    }

    func fetchGiftCards(altCustomerId: String, email: String?) async throws -> GiftCards {
        let input = LoyaltyUXLGraph.CommercePaymentGiftCardViewGiftCardsInput(
            customerId: altCustomerId,
            email: .from(email),
            filters: .some(.init(showNewCard: .some(false)))
        )
        let query = LoyaltyUXLGraph.IOSChinaGiftCardsQuery(input: input)
        let result = try await fetch(query: query, cachePolicy: .networkOnly)
        let viewGiftCards = result.data?.commerce.payment.giftcard.viewGiftCards
        if let responseStatus = viewGiftCards?.asResponseStatus {
            throw error(from: responseStatus)
        }
        guard let edges = viewGiftCards?.asCommercePaymentGiftCardViewGiftCardsSuccess?.cards.edges else {
            throw UXLError.badServer("No Data")
        }
        return GiftCards(altCustomerId: altCustomerId, giftCards: edges.map(\.node.giftCard))
    }

    func fetchNewGiftCards(altCustomerId: String, email: String?) async throws -> GiftCards {
        let input = LoyaltyUXLGraph.CommercePaymentGiftCardViewGiftCardsInput(
            customerId: altCustomerId,
            email: .from(email),
            filters: .some(.init(showNewCard: .some(true)))
        )
        let query = LoyaltyUXLGraph.IOSChinaNewGiftCardsQuery(input: input)
        let result = try await fetch(query: query, cachePolicy: .networkOnly)
        let viewGiftCards = result.data?.commerce.payment.giftcard.viewGiftCards
        if let responseStatus = viewGiftCards?.asResponseStatus {
            throw error(from: responseStatus)
        }
        guard let edges = viewGiftCards?.asCommercePaymentGiftCardViewGiftCardsSuccess?.cards.edges else {
            throw UXLError.badServer("No Data")
        }
        return GiftCards(altCustomerId: altCustomerId, giftCards: edges.map(\.node.newGiftCard))
    }

    func fetchGiftCardFAQs() async throws -> [GiftCardFAQ] {
        let input = UXLGraph.AemContentByQueryNameInput(
            filters: .some([
                .init(
                    expressions: [
                        .init(
                            operator: .some(GraphQLEnum(UXLGraph.AemContentByQueryNameFilterExpressionOperator.contains)),
                            value: "faq:gift-card"
                        )
                    ],
                    name: "categories"
                )
            ]),
            queryName: "faq"
        )
        let query = UXLGraph.IOSChinaAemContentByQueryNameQuery(input: input)
        let result = try await fetch(query: query, cachePolicy: .networkOnly)
        let aemContent = result.data?.content.aemContentByQueryName
        if let responseStatus = aemContent?.asResponseStatus {
            throw error(from: responseStatus)
        }
        guard let content = aemContent?.asAemContentByQueryNameResponseSuccess?.content else {
            throw UXLError.badServer("No FAQ Data")
        }

        return try giftCardFAQs(from: content)
    }

    func addGiftCard(
        altCustomerId: String,
        cardDescription: String?,
        cardNumber: String,
        newSecurityCode: String?,
        securityCode: String?
    ) async throws -> GiftCards {
        let input = LoyaltyUXLGraph.CommercePaymentGiftCardAddCardInput(
            cardInformation: .init(
                cardDescription: .from(cardDescription),
                cardNumber: cardNumber,
                newSecurityCode: .from(newSecurityCode),
                securityCode: .from(securityCode)
            ),
            customerInformation: customerInformation(altCustomerId: altCustomerId)
        )
        let mutation = LoyaltyUXLGraph.IOSChinaAddGiftCardMutation(input: input)
        let result = try await perform(mutation: mutation)
        let addCard = result.data?.commerce.payment.giftcard.addCard
        if let responseStatus = addCard?.asResponseStatus {
            throw Self.addCardError(from: responseStatus)
        }
        guard let edges = addCard?.asCommercePaymentGiftCardAddCardSuccess?.cards.edges else {
            throw UXLError.badServer("No Data")
        }
        return GiftCards(altCustomerId: altCustomerId, giftCards: edges.map(\.node.giftCard))
    }

    func removeGiftCard(altCustomerId: String, cardISO: String, serialNumber: String) async throws -> GiftCards {
        let input = LoyaltyUXLGraph.CommercePaymentGiftCardRemoveCardInput(
            cardInformation: cardInformation(cardISO: cardISO, serialNumber: serialNumber),
            customerInformation: customerInformation(altCustomerId: altCustomerId)
        )
        let mutation = LoyaltyUXLGraph.IOSChinaRemoveGiftCardMutation(input: input)
        let result = try await perform(mutation: mutation)
        let removeCard = result.data?.commerce.payment.giftcard.removeCard
        if let responseStatus = removeCard?.asResponseStatus {
            throw error(from: responseStatus)
        }
        guard let edges = removeCard?.asCommercePaymentGiftCardRemoveCardSuccess?.cards.edges else {
            throw UXLError.badServer("No Data")
        }
        return GiftCards(altCustomerId: altCustomerId, giftCards: edges.map(\.node.giftCard))
    }

    func reportLostGiftCard(altCustomerId: String, cardISO: String, serialNumber: String) async throws -> GiftCardOperationResult {
        let input = LoyaltyUXLGraph.CommercePaymentGiftCardReportLostCardInput(
            cardInformation: cardInformation(cardISO: cardISO, serialNumber: serialNumber),
            customerInformation: customerInformation(altCustomerId: altCustomerId)
        )
        let mutation = LoyaltyUXLGraph.IOSChinaReportLostGiftCardMutation(input: input)
        let result = try await perform(mutation: mutation)
        let reportLostCard = result.data?.commerce.payment.giftcard.reportLostCard
        if let responseStatus = reportLostCard?.asResponseStatus {
            throw error(from: responseStatus)
        }
        guard let success = reportLostCard?.asCommercePaymentGiftCardReportLostCardResponseSuccess else {
            throw UXLError.badServer("No Data")
        }
        return GiftCardOperationResult(
            cardISO: success.cardISO,
            serialNumber: success.serialNumber,
            certificateBalance: nil
        )
    }

    func giftCardInfo(
        altCustomerId: String,
        cardISO: String,
        securityCode: String?,
        serialNumber: String
    ) async throws -> GiftCardInfo {
        let input = LoyaltyUXLGraph.HrtCommercePaymentGiftCardInfoInput(
            cardInformation: .init(
                cardISO: cardISO,
                securityCode: .from(securityCode),
                serialNumber: serialNumber
            ),
            customerInformation: .init(customerId: altCustomerId)
        )
        let query = LoyaltyUXLGraph.IOSChinaHrtGiftCardInfoQuery(input: input)
        let result = try await fetch(query: query, cachePolicy: .networkOnly)
        let giftCardInfo = result.data?.commerce.payment.giftcard.hrtGiftCardInfo
        if let responseStatus = giftCardInfo?.asResponseStatus {
            throw error(from: responseStatus)
        }
        guard let success = giftCardInfo?.asHrtCommercePaymentGiftCardInfoSuccess else {
            throw UXLError.badServer("No Data")
        }
        return GiftCardInfo(cardNumber: success.cardNumber, securityCode: success.securityCode)
    }

    func fetchGiftCardTransactionHistory(
        altCustomerId: String,
        cardISO: String,
        endDate: String?,
        offset: Int?,
        serialNumber: String,
        showCurrency: Bool?,
        startDate: String?
    ) async throws -> GiftCardTransactionHistory {
        let cardInformation = LoyaltyUXLGraph.CommercePaymentGiftCardCertificateTransactionHistoryCardInformationInput(
            cardISO: cardISO,
            endDate: .from(endDate),
            offset: .from(offset.map(Int32.init)),
            serialNumber: serialNumber,
            showCurrency: .from(showCurrency),
            startDate: .from(startDate)
        )
        let input = LoyaltyUXLGraph.CommercePaymentGiftCardCertificateTransactionHistoryInput(
            cardInformation: cardInformation,
            customerInformation: .some(customerInformation(altCustomerId: altCustomerId))
        )
        let query = LoyaltyUXLGraph.IOSChinaGiftCardTransactionHistoryQuery(input: input)
        let result = try await fetch(query: query, cachePolicy: .networkOnly)
        let transactionHistory = result.data?.commerce.payment.giftcard.certificateTransactionHistory
        if let responseStatus = transactionHistory?.asResponseStatus {
            throw error(from: responseStatus)
        }
        guard let success = transactionHistory?.asCommercePaymentGiftCardCertificateTransactionHistorySuccess else {
            throw UXLError.badServer("No Data")
        }
        return GiftCardTransactionHistory(
            totalRows: success.totalRows,
            transactions: success.transactionHistory.edges.map(\.node.giftCardTransaction)
        )
    }

    func manageGiftCard(
        altCustomerId: String,
        actionType: GiftCardActionType,
        cardISO: String,
        securityCode: String?,
        serialNumber: String
    ) async throws -> GiftCardOperationResult {
        let input = LoyaltyUXLGraph.CommercePaymentGiftCardManageCardInput(
            cardInformation: .init(
                actionType: .case(actionType.graphQLActionType),
                cardISO: cardISO,
                securityCode: .from(securityCode),
                serialNumber: serialNumber
            ),
            customerInformation: customerInformation(altCustomerId: altCustomerId)
        )
        let mutation = LoyaltyUXLGraph.IOSChinaManageGiftCardMutation(input: input)
        let result = try await perform(mutation: mutation)
        let manageCard = result.data?.commerce.payment.giftcard.manageCard
        if let responseStatus = manageCard?.asResponseStatus {
            throw error(from: responseStatus)
        }
        guard let success = manageCard?.asCommercePaymentGiftCardManageCardResponseSuccess else {
            throw UXLError.badServer("No Data")
        }
        return GiftCardOperationResult(
            cardISO: success.cardISO,
            serialNumber: success.serialNumber,
            certificateBalance: success.certificateBalance
        )
    }

    func markGiftCardsAsSeen(altCustomerId: String, cards: [GiftCard]) async throws -> Bool {
        let cardInformation = cards.compactMap { card -> LoyaltyUXLGraph.CommercePaymentGiftCardMarkCardsAsSeenCardInformationInput? in
            guard let cardISO = card.cardISO?.nilIfBlank(),
                  let serialNumber = card.serialNumber?.nilIfBlank() else {
                return nil
            }
            return .init(cardISO: cardISO, serialNumber: serialNumber)
        }
        let input = LoyaltyUXLGraph.CommercePaymentGiftCardMarkCardsAsSeenInput(
            cardInformation: cardInformation,
            customerInformation: customerInformation(altCustomerId: altCustomerId)
        )
        let mutation = LoyaltyUXLGraph.IOSChinaMarkGiftCardsAsSeenMutation(input: input)
        let result = try await perform(mutation: mutation)
        let markCardsAsSeen = result.data?.commerce.payment.giftcard.markCardsAsSeen
        if let responseStatus = markCardsAsSeen?.asResponseStatus {
            throw error(from: responseStatus)
        }
        guard let success = markCardsAsSeen?.asCommercePaymentGiftCardMarkCardsAsSeenSuccess?.success else {
            throw UXLError.badServer("No Data")
        }
        return success
    }
}

private extension UXLGiftCardService {
    func giftCardFAQs(from content: UXLGraph.JSON) throws -> [GiftCardFAQ] {
        let data = try jsonData(from: content.value)
        let decodedContent = try JSONDecoder().decode(AEMGiftCardFAQContent.self, from: data)
        return decodedContent.giftCardFAQs
    }

    func jsonData(from value: JSONValue) throws -> Data {
        guard let object = value as? AnyHashable as? JSONObject else {
            throw UXLError.badServer("Invalid FAQ Data")
        }
        return try JSONSerialization.data(withJSONObject: object)
    }

    func cardInformation(cardISO: String, serialNumber: String) -> LoyaltyUXLGraph.CommercePaymentGiftCardCardInformationInput {
        .init(cardISO: cardISO, serialNumber: serialNumber)
    }

    func customerInformation(altCustomerId: String) -> LoyaltyUXLGraph.CommercePaymentGiftCardCustomerInformationInput {
        .init(customerId: altCustomerId)
    }

    func error(from responseStatus: AnyResponseStatus) -> UXLError {
        if let httpStatus = responseStatus.httpStatus {
            return .httpError(statusCode: httpStatus, errorMessage: responseStatus.errorMessage ?? responseStatus.code)
        }
        return .badServer(responseStatus.errorMessage ?? responseStatus.code)
    }

    static func addCardError(
        from responseStatus: LoyaltyUXLGraph.IOSChinaAddGiftCardMutation.Data.Commerce.Payment.Giftcard.AddCard.AsResponseStatus
    ) -> UXLError {
        let domainError = responseStatus.errors?.first
        let message = domainError?.code == AddGiftCardConstants.genericFailureErrorCode
            ? nil
            : domainError?.message
        if let httpStatus = responseStatus.httpStatus {
            return .httpError(statusCode: httpStatus, errorMessage: message)
        }
        return .badServer(message)
    }
}

private enum AddGiftCardConstants {
    /// Generic add failure; UI should show the localized default message instead.
    static let genericFailureErrorCode = "PAY-INT-GC-2"
}

private protocol AnyResponseStatus {
    var code: String { get }
    var httpStatus: Int? { get }
    var errorMessage: String? { get }
}

private extension AnyResponseStatus {
    var errorMessage: String? {
        nil
    }
}

extension LoyaltyUXLGraph.IOSChinaGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.AsResponseStatus: AnyResponseStatus {
    fileprivate var errorMessage: String? {
        errors?.first?.message
    }
}

extension LoyaltyUXLGraph.IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.AsResponseStatus: AnyResponseStatus {
    fileprivate var errorMessage: String? {
        errors?.first?.message
    }
}

extension LoyaltyUXLGraph.IOSChinaAddGiftCardMutation.Data.Commerce.Payment.Giftcard.AddCard.AsResponseStatus: AnyResponseStatus {
    fileprivate var errorMessage: String? {
        errors?.first?.message
    }
}

extension LoyaltyUXLGraph.IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard.AsResponseStatus: AnyResponseStatus {
    fileprivate var errorMessage: String? {
        errors?.first?.message
    }
}

extension LoyaltyUXLGraph.IOSChinaReportLostGiftCardMutation.Data.Commerce.Payment.Giftcard.ReportLostCard.AsResponseStatus: AnyResponseStatus {
    fileprivate var errorMessage: String? {
        errors?.first?.message
    }
}

extension LoyaltyUXLGraph.IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo.AsResponseStatus: AnyResponseStatus {
    fileprivate var errorMessage: String? {
        errors?.first?.message
    }
}

extension LoyaltyUXLGraph.IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory.AsResponseStatus: AnyResponseStatus {
    fileprivate var errorMessage: String? {
        errors?.first?.message
    }
}

extension LoyaltyUXLGraph.IOSChinaManageGiftCardMutation.Data.Commerce.Payment.Giftcard.ManageCard.AsResponseStatus: AnyResponseStatus {
    fileprivate var errorMessage: String? {
        errors?.first?.message
    }
}

extension LoyaltyUXLGraph.IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.Payment.Giftcard.MarkCardsAsSeen.AsResponseStatus: AnyResponseStatus {
    fileprivate var errorMessage: String? {
        errors?.first?.message
    }
}

extension UXLGraph.IOSChinaAemContentByQueryNameQuery.Data.Content.AemContentByQueryName.AsResponseStatus: AnyResponseStatus {
    fileprivate var errorMessage: String? {
        messages.first?.user?.message
    }
}

private extension LoyaltyUXLGraph.IOSChinaGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.Cards.Edge.Node {
    var giftCard: GiftCard {
        GiftCard(
            cardType: .existing,
            cardCurrency: cardCurrency,
            cardCurrencyCode: cardCurrencyCode,
            cardISO: cardISO,
            cardStatus: cardStatus?.giftCardStatus ?? .unknown,
            certificateBalance: certificateBalance,
            certificateExpirationDate: certificateExpirationDate,
            hasHoldNotLost: hasHoldNotLost,
            isStoredValue: isStoredValue,
            message: nil,
            senderName: nil,
            serialNumber: serialNumber,
            cardSeen: true
        )
    }
}

private extension LoyaltyUXLGraph.IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.Cards.Edge.Node {
    var newGiftCard: GiftCard {
        GiftCard(
            cardType: .new,
            cardCurrency: cardCurrency,
            cardCurrencyCode: cardCurrencyCode,
            cardISO: cardISO,
            cardStatus: nil,
            certificateBalance: certificateBalance,
            certificateExpirationDate: certificateExpirationDate,
            hasHoldNotLost: nil,
            isStoredValue: nil,
            message: entryGreetingMessage?.body,
            senderName: senderName,
            serialNumber: serialNumber,
            cardSeen: false
        )
    }
}

private extension LoyaltyUXLGraph.IOSChinaAddGiftCardMutation.Data.Commerce.Payment.Giftcard.AddCard.AsCommercePaymentGiftCardAddCardSuccess.Cards.Edge.Node {
    var giftCard: GiftCard {
        GiftCard(
            cardType: .existing,
            cardCurrency: cardCurrency,
            cardCurrencyCode: cardCurrencyCode,
            cardISO: cardISO,
            cardStatus: cardStatus?.giftCardStatus ?? .unknown,
            certificateBalance: certificateBalance,
            certificateExpirationDate: certificateExpirationDate,
            hasHoldNotLost: hasHoldNotLost,
            isStoredValue: isStoredValue,
            message: nil,
            senderName: nil,
            serialNumber: serialNumber,
            cardSeen: true
        )
    }
}

private extension LoyaltyUXLGraph.IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard.AsCommercePaymentGiftCardRemoveCardSuccess.Cards.Edge.Node {
    var giftCard: GiftCard {
        GiftCard(
            cardType: .existing,
            cardCurrency: cardCurrency,
            cardCurrencyCode: cardCurrencyCode,
            cardISO: cardISO,
            cardStatus: cardStatus?.giftCardStatus ?? .unknown,
            certificateBalance: certificateBalance,
            certificateExpirationDate: certificateExpirationDate,
            hasHoldNotLost: hasHoldNotLost,
            isStoredValue: isStoredValue,
            message: nil,
            senderName: nil,
            serialNumber: serialNumber,
            cardSeen: true
        )
    }
}

private extension LoyaltyUXLGraph.IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory.AsCommercePaymentGiftCardCertificateTransactionHistorySuccess.TransactionHistory.Edge.Node {
    var giftCardTransaction: GiftCardTransaction {
        GiftCardTransaction(
            amount: amount,
            storeName: storeName,
            transactionLocalDate: transactionLocalDate,
            transactionLocalTime: transactionLocalTime
        )
    }
}

private extension GiftCardActionType {
    var graphQLActionType: LoyaltyUXLGraph.CommercePaymentGiftCardActionType {
        switch self {
        case .cancel:
            return .cancel
        case .hold:
            return .hold
        case .report:
            return .report
        case .restore:
            return .restore
        }
    }
}

private extension GraphQLEnum<LoyaltyUXLGraph.CommercePaymentGiftCardStatus> {
    var giftCardStatus: GiftCardStatus {
        switch self {
        case .case(.active):
            return .active
        case .case(.canceled):
            return .canceled
        case .case(.cancelledForRemittance):
            return .cancelledForRemittance
        case .case(.dead):
            return .dead
        case .case(.expired):
            return .expired
        case .case(.fraud):
            return .fraud
        case .case(.inactive):
            return .inactive
        case .case(.onHold):
            return .onHold
        case .case(.reissued):
            return .reissued
        case .case(.unknown):
            return .unknown
        case .unknown:
            return .unknown
        }
    }
}

struct AEMGiftCardFAQContent: Decodable {
    let faqList: FAQList

    enum CodingKeys: String, CodingKey {
        case faqList = "FAQList"
    }

    struct FAQList: Decodable {
        let items: [Item]
    }

    struct Item: Decodable {
        let question: String?
        let answer: Answer?
        let order: Int?
        let category: [String]?

        var giftCardFAQ: GiftCardFAQ? {
            guard let question,
                  let answer = answer?.plaintext else {
                return nil
            }
            return GiftCardFAQ(
                question: question,
                answer: answer,
                order: order ?? 0
            )
        }
    }

    struct Answer: Decodable {
        let html: String?
        let markdown: String?
        let plaintext: String?
    }

    var giftCardFAQs: [GiftCardFAQ] {
        faqList.items
            .compactMap(\.giftCardFAQ)
            .sorted { lhs, rhs in
                if lhs.order == rhs.order {
                    return lhs.question < rhs.question
                }
                return lhs.order < rhs.order
            }
    }
}

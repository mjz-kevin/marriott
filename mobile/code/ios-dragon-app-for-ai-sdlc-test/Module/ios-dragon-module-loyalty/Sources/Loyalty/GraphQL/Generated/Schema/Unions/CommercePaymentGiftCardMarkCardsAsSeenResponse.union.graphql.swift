// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  /// Response for the markCardsAsSeen mutation.
  /// Success is indicated by CommercePaymentGiftCardMarkCardsAsSeenSuccess,
  /// and errors are indicated by ResponseError.
  static let CommercePaymentGiftCardMarkCardsAsSeenResponse = Union(
    name: "CommercePaymentGiftCardMarkCardsAsSeenResponse",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.CommercePaymentGiftCardMarkCardsAsSeenSuccess.self,
      LoyaltyUXLGraph.Objects.ResponseError.self
    ]
  )
}
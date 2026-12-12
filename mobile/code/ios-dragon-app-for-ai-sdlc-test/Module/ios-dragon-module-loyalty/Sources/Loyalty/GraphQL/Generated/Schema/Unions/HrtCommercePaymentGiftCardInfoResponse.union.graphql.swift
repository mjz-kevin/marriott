// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  /// The response for the card info operation
  static let HrtCommercePaymentGiftCardInfoResponse = Union(
    name: "HrtCommercePaymentGiftCardInfoResponse",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.ElevatedTokenRequiredError.self,
      LoyaltyUXLGraph.Objects.HrtCommercePaymentGiftCardInfoSuccess.self,
      LoyaltyUXLGraph.Objects.ResponseError.self
    ]
  )
}
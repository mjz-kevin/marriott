// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  /// This represents all possible response statuses for wishlist flow
  static let CreateCustomerWishlistResponseStatus = Union(
    name: "CreateCustomerWishlistResponseStatus",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.ResponseSuccess.self,
      LoyaltyUXLGraph.Objects.ResponseError.self,
      LoyaltyUXLGraph.Objects.UserInputError.self
    ]
  )
}
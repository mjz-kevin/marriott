// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  /// Add Customer feature Custom error
  static let AddCustomerFeaturesResponseStatus = Union(
    name: "AddCustomerFeaturesResponseStatus",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.ResponseError.self,
      LoyaltyUXLGraph.Objects.ResponseSuccess.self,
      LoyaltyUXLGraph.Objects.UserInputError.self
    ]
  )
}
// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  static let CustomerSubscriptionsStatus = Union(
    name: "CustomerSubscriptionsStatus",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.UserInputError.self,
      LoyaltyUXLGraph.Objects.StaleDataError.self,
      LoyaltyUXLGraph.Objects.DeviceIdRequiredError.self,
      LoyaltyUXLGraph.Objects.NonConformingContentError.self,
      LoyaltyUXLGraph.Objects.CustomerDefaultError.self,
      LoyaltyUXLGraph.Objects.ResponseError.self,
      LoyaltyUXLGraph.Objects.ResponseSuccess.self
    ]
  )
}
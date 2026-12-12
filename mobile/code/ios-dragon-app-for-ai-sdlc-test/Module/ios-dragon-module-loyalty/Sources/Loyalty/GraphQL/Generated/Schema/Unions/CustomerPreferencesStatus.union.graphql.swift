// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  static let CustomerPreferencesStatus = Union(
    name: "CustomerPreferencesStatus",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.UserInputError.self,
      LoyaltyUXLGraph.Objects.StaleDataError.self,
      LoyaltyUXLGraph.Objects.InvalidBrandIdError.self,
      LoyaltyUXLGraph.Objects.CustomerDefaultError.self,
      LoyaltyUXLGraph.Objects.InvalidPreferencePriorityError.self,
      LoyaltyUXLGraph.Objects.PreconditionFailedError.self,
      LoyaltyUXLGraph.Objects.ResponseError.self,
      LoyaltyUXLGraph.Objects.ResponseSuccess.self
    ]
  )
}
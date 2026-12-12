// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  static let UpdateCustomerPersonalInformationStatus = Union(
    name: "UpdateCustomerPersonalInformationStatus",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.UserInputError.self,
      LoyaltyUXLGraph.Objects.StaleDataError.self,
      LoyaltyUXLGraph.Objects.CustomerDefaultError.self,
      LoyaltyUXLGraph.Objects.PreconditionFailedError.self,
      LoyaltyUXLGraph.Objects.ResponseError.self,
      LoyaltyUXLGraph.Objects.ResponseSuccess.self
    ]
  )
}
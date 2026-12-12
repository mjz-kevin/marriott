// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  /// This represents all possible response statuses for Hrt AuthPreference flow
  static let HrtUpdateCustomerAuthPreferenceResponse = Union(
    name: "HrtUpdateCustomerAuthPreferenceResponse",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.HrtUpdateCustomerAuthPreferenceSuccessResponse.self,
      LoyaltyUXLGraph.Objects.ElevatedTokenRequiredError.self,
      LoyaltyUXLGraph.Objects.ResponseError.self,
      LoyaltyUXLGraph.Objects.UserInputError.self
    ]
  )
}
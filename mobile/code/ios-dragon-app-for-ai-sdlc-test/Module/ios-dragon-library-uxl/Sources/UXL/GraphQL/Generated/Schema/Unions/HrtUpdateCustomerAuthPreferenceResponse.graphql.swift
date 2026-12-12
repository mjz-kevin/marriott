// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  /// This represents all possible response statuses for Hrt AuthPreference flow
  nonisolated static let HrtUpdateCustomerAuthPreferenceResponse = Union(
    name: "HrtUpdateCustomerAuthPreferenceResponse",
    possibleTypes: [
      UXLGraph.Objects.HrtUpdateCustomerAuthPreferenceSuccessResponse.self,
      UXLGraph.Objects.ElevatedTokenRequiredError.self,
      UXLGraph.Objects.ResponseError.self,
      UXLGraph.Objects.UserInputError.self
    ]
  )
}
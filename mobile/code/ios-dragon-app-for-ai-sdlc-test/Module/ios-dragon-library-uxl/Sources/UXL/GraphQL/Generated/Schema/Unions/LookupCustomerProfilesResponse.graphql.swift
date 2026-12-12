// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  /// This represents all possible response scenarios for Look up Customer profiles
  nonisolated static let LookupCustomerProfilesResponse = Union(
    name: "LookupCustomerProfilesResponse",
    possibleTypes: [
      UXLGraph.Objects.CustomerProfileFound.self,
      UXLGraph.Objects.UserInputError.self
    ]
  )
}
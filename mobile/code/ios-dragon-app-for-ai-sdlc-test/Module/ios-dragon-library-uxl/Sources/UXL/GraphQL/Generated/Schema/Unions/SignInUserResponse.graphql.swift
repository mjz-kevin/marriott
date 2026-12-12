// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  /// Sign in user final response
  nonisolated static let SignInUserResponse = Union(
    name: "SignInUserResponse",
    possibleTypes: [
      UXLGraph.Objects.ForcePasswordChangeResponse.self,
      UXLGraph.Objects.AuthenticatedUser.self,
      UXLGraph.Objects.OneTimePasswordRequiredResponse.self,
      UXLGraph.Objects.AuthenticatedThirdPartyUser.self
    ]
  )
}
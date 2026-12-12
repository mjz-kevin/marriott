// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  /// This represents all possible response statuses for refresh access token flow
  nonisolated static let RefreshAccessTokenStatus = Union(
    name: "RefreshAccessTokenStatus",
    possibleTypes: [
      UXLGraph.Objects.InvalidRefreshAccessTokenError.self,
      UXLGraph.Objects.RefreshAccessTokenInactiveUserError.self,
      UXLGraph.Objects.ResponseError.self,
      UXLGraph.Objects.ResponseSuccess.self,
      UXLGraph.Objects.UserInputError.self
    ]
  )
}
// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Objects {
  /// If regular access token is passed then api will throw forbidden error"
  /// Only when Hrt-403 = true is present in header in that case call translate token api [POST /v3/auth/translate-token]
  nonisolated static let ElevatedTokenRequiredError = ApolloAPI.Object(
    typename: "ElevatedTokenRequiredError",
    implementedInterfaces: [],
    keyFields: nil
  )
}
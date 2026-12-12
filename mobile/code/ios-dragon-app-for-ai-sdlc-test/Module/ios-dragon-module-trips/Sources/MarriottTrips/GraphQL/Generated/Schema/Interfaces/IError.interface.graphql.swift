// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Interfaces {
  /// A base error definition which can be extended to be more specific.
  static let IError = ApolloAPI.Interface(
    name: "IError",
    keyFields: nil,
    implementingObjects: [
      "MissingDataError",
      "PmsError",
      "TAPError",
      "UnauthorizedError",
      "UpstreamDataError"
    ]
  )
}
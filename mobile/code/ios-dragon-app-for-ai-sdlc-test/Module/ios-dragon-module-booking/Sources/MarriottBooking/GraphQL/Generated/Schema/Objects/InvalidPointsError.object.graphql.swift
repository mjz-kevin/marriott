// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Objects {
  /// This error occurs when invalid points are passed per our terms and conditions. Not enough Points for Transfer, Amount must be between 1,000 and 100,000, Points should be in multiple of 1000, A member may give or receive points in a max of 2 transactions per month
  static let InvalidPointsError = ApolloAPI.Object(
    typename: "InvalidPointsError",
    implementedInterfaces: [BookingUXLGraph.Interfaces.ResponseStatus.self],
    keyFields: nil
  )
}
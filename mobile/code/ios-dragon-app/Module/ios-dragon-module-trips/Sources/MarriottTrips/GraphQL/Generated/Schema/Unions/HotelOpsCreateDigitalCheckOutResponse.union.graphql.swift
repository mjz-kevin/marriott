// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// Union of successful guest stay or errors response for the digital check out mutation
  static let HotelOpsCreateDigitalCheckOutResponse = Union(
    name: "HotelOpsCreateDigitalCheckOutResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.HotelOpsCreateDigitalCheckOut.self,
      TripsUXLGraph.Objects.HotelOpsCreateDigitalCheckOutResponseErrors.self
    ]
  )
}
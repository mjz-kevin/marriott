// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// Union of successful guest stay or errors response for the guest stay query
  static let HotelOpsStayResponse = Union(
    name: "HotelOpsStayResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.HotelOpsStay.self,
      TripsUXLGraph.Objects.HotelOpsStayResponseErrors.self
    ]
  )
}
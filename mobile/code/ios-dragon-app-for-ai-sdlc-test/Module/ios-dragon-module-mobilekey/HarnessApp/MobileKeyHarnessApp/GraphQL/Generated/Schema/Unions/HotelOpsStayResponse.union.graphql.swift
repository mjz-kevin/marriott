// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension HarnessAppGraph.Unions {
  /// Union of successful guest stay or errors response for the guest stay query
  static let HotelOpsStayResponse = Union(
    name: "HotelOpsStayResponse",
    possibleTypes: [
      HarnessAppGraph.Objects.HotelOpsStay.self,
      HarnessAppGraph.Objects.HotelOpsStayResponseErrors.self
    ]
  )
}
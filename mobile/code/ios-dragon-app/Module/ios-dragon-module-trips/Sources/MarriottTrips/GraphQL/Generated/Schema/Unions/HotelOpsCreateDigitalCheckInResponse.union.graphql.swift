// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// Union of successful guest stay or errors response for the digital check in mutation
  static let HotelOpsCreateDigitalCheckInResponse = Union(
    name: "HotelOpsCreateDigitalCheckInResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.HotelOpsCreateDigitalCheckIn.self,
      TripsUXLGraph.Objects.HotelOpsCreateDigitalCheckInResponseErrors.self
    ]
  )
}
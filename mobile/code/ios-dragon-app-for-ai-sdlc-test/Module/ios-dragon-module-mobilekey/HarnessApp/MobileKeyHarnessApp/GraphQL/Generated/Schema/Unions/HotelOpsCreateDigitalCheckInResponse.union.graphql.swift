// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension HarnessAppGraph.Unions {
  /// Union of successful guest stay or errors response for the digital check in mutation
  static let HotelOpsCreateDigitalCheckInResponse = Union(
    name: "HotelOpsCreateDigitalCheckInResponse",
    possibleTypes: [
      HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckIn.self,
      HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckInResponseErrors.self
    ]
  )
}
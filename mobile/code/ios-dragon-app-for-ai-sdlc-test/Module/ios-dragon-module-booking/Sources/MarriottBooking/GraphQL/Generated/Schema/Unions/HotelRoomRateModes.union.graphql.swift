// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// All possible rate amounts modes for rates
  static let HotelRoomRateModes = Union(
    name: "HotelRoomRateModes",
    possibleTypes: [
      BookingUXLGraph.Objects.HotelRoomRateModesCash.self,
      BookingUXLGraph.Objects.HotelRoomRateModesPoints.self,
      BookingUXLGraph.Objects.HotelRoomRateModesCashAndPoints.self,
      BookingUXLGraph.Objects.HotelRoomRateModesPointsPlusCashUpgrade.self
    ]
  )
}
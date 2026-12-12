// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// All possible rate amounts modes for rate details
  static let HotelRoomRateDetailsRateModes = Union(
    name: "HotelRoomRateDetailsRateModes",
    possibleTypes: [
      BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesCash.self,
      BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesPoints.self,
      BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesCashAndPoints.self,
      BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesPointsPlusCashUpgrade.self
    ]
  )
}
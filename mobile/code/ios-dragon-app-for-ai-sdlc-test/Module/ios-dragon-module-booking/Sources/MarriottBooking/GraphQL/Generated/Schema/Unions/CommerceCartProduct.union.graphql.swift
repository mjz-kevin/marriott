// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// Product for this segment such as a hotel room or roll-away bed
  static let CommerceCartProduct = Union(
    name: "CommerceCartProduct",
    possibleTypes: [
      BookingUXLGraph.Objects.CommerceCartProductHotelRoom.self,
      BookingUXLGraph.Objects.HotelRoomNrpAddOns.self
    ]
  )
}
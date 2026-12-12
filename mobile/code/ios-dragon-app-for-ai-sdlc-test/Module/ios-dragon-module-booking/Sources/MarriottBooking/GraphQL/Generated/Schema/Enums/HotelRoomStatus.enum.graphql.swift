// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension BookingUXLGraph {
  /// Represents whether a rate is available
  enum HotelRoomStatus: String, EnumType {
    case availableForSale = "AVAILABLE_FOR_SALE"
    case notAvailable = "NOT_AVAILABLE"
    case otherAvailable = "OTHER_AVAILABLE"
    case changeDuringStay = "CHANGE_DURING_STAY"
    case closedDueToMaxOccupancy = "CLOSED_DUE_TO_MAX_OCCUPANCY"
  }

}
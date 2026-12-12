// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension HarnessAppGraph {
  /// Status of the guest reservation
  enum HotelOpsStayReservationStatus: String, EnumType {
    /// Guest has already checked in
    case checkedInHouse = "CHECKED_IN_HOUSE"
    /// Guest has completed their stay and checked out
    case checkedOut = "CHECKED_OUT"
    /// The period before the guest’s arrival
    case preArrival = "PRE_ARRIVAL"
  }

}
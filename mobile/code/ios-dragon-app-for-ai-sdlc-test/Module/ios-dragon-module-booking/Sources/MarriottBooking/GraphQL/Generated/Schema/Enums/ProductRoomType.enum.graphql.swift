// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension BookingUXLGraph {
  /// This indicates possible product room types
  enum ProductRoomType: String, EnumType {
    /// All-rooms
    case all = "ALL"
    /// Forcesellable-rooms
    case forceSellable = "FORCE_SELLABLE"
    /// Representative-rooms
    case representative = "REPRESENTATIVE"
    /// Fully-available DSP Room Types
    case fullyAvailable = "FULLY_AVAILABLE"
    /// Partially-available DSP Room Types
    case partiallyAvailable = "PARTIALLY_AVAILABLE"
    /// Available DSP Room Types which are descendants of the specified @roomTypeCode
    case children = "CHILDREN"
    /// Cash Optimized, Points Optimized, and User-Defined Itinerary
    case cashAndPoints = "CASH_AND_POINTS"
    /// Availability for given User Defined Itinerary only
    case userDefined = "USER_DEFINED"
    /// Only member
    case onlyMember = "ONLY_MEMBER"
    /// Non member
    case nonMember = "NON_MEMBER"
  }

}
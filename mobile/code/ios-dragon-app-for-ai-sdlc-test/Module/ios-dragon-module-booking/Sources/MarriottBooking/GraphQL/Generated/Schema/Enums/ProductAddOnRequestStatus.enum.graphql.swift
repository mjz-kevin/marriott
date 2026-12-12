// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension BookingUXLGraph {
  /// Status of the requested add-ons or the special request codes
  enum ProductAddOnRequestStatus: String, EnumType {
    /// Request has been denied
    case denied = "DENIED"
    /// Request is guaranteed as part of this reservation
    case guaranteed = "GUARANTEED"
    /// Mios recommended
    case miosRecommended = "MIOS_RECOMMENDED"
    /// Request is noted but not offered at the property
    case notOffered = "NOT_OFFERED"
    /// The request cannot be guaranteed
    case onRequest = "ON_REQUEST"
    /// Purchased
    case purchased = "PURCHASED"
    case noted = "NOTED"
  }

}
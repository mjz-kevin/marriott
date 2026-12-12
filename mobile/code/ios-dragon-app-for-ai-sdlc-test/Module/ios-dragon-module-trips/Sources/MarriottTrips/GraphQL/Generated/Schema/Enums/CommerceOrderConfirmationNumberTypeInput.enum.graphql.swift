// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension TripsUXLGraph {
  /// Types of reservation numbers
  enum CommerceOrderConfirmationNumberTypeInput: String, EnumType {
    /// Reservation number for upcoming and active reservations
    case confirmation = "CONFIRMATION"
    /// Reservation number for cancelled reservations
    case cancellation = "CANCELLATION"
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension UXLGraph {
  /// The site that a customer is using to reach the system
  nonisolated enum CustomerAccountFrontDoor: String, EnumType {
    /// Honored Guest Awards - the name is for the old loyalty program.
    /// This is the one to be used for Marriott sites and apps.
    case hga = "HGA"
    /// Starwood Preferred Guests
    case spg = "SPG"
  }

}
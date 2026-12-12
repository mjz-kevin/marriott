// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension BookingUXLGraph {
  /// Shop based on whether rooms are accessible
  enum ProductSearchOptionsDisabilityRequestInput: String, EnumType {
    case accessible = "ACCESSIBLE"
    case accessibleAndNonAccessible = "ACCESSIBLE_AND_NON_ACCESSIBLE"
    case accessibleIfNoAvail = "ACCESSIBLE_IF_NO_AVAIL"
    case nonAccessible = "NON_ACCESSIBLE"
  }

}
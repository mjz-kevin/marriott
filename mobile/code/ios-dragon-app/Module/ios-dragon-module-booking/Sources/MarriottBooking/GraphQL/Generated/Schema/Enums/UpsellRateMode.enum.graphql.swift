// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension BookingUXLGraph {
  /// This indicates possible rate mode types for generic upsells, can be appended with time
  enum UpsellRateMode: String, EnumType {
    /// Average Nightly Rate Per Unit
    case averageNightlyRatePerUnit = "AVERAGE_NIGHTLY_RATE_PER_UNIT"
    /// First Night Rate Per Unit
    case firstNightPerUnit = "FIRST_NIGHT_PER_UNIT"
    /// Prevailing comparative non-member rate
    case nonMemberRatePerUnit = "NON_MEMBER_RATE_PER_UNIT"
    /// Sub-total Per Unit
    case subtotalPerUnit = "SUBTOTAL_PER_UNIT"
  }

}
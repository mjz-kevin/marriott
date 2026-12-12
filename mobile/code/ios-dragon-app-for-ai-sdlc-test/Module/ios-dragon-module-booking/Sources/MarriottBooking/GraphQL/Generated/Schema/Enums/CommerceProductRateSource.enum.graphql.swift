// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension BookingUXLGraph {
  /// The reservation system the this rate is coming from
  enum CommerceProductRateSource: String, EnumType {
    /// Rate is from the Amadeus Central Reservation System
    case acrs = "ACRS"
    /// Rate is from the Distributed Shopping Platform (ERS properties)
    case dsp = "DSP"
    /// Rate is from MARSHA
    case marsha = "MARSHA"
  }

}
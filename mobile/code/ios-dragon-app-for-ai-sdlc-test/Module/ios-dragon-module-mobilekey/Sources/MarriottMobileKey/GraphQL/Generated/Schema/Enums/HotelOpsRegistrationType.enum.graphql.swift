// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Represents the type of the flow in which the registration is happening.
  enum HotelOpsRegistrationType: String, EnumType {
    /// Represents registration during the Check-In process.
    case mci = "MCI"
    /// Represents registration of the recipient device when accepting a shared key invitation.
    case share = "SHARE"
    /// Represents registration from the Mobile Key page.
    case card = "CARD"
    /// Represents registration during an In-Stay Mobile Key request.
    case `is` = "IS"
  }

}
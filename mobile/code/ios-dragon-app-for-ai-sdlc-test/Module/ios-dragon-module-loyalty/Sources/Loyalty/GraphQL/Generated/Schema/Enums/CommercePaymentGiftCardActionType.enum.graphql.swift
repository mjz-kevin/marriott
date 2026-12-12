// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Enum for card management action types
  enum CommercePaymentGiftCardActionType: String, EnumType {
    /// Permanently deactivates the card
    case cancel = "CANCEL"
    /// Temporarily disables the card from being used
    case hold = "HOLD"
    /// Flags the card as fraudulent
    case report = "REPORT"
    /// Re-enables a previously held card
    case restore = "RESTORE"
  }

}
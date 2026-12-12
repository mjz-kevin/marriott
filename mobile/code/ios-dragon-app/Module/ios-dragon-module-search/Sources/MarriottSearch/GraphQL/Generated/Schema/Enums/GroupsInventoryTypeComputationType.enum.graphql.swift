// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension ShopUXLGraph {
  /// Inventory computation types
  /// Indicates how the amount rule's value is used for the
  /// amount computation. Flat is the default value.
  enum GroupsInventoryTypeComputationType: String, EnumType {
    /// AmountAdd
    case amountAdd = "AMOUNT_ADD"
    /// AmountOff
    case amountOff = "AMOUNT_OFF"
    /// BuyAndGet
    case buyAndGet = "BUY_AND_GET"
    /// Flat
    case flat = "FLAT"
    /// Flexible
    case flexible = "FLEXIBLE"
    /// PercentAdd
    case percentAdd = "PERCENT_ADD"
    /// PercentOff
    case percentOff = "PERCENT_OFF"
  }

}
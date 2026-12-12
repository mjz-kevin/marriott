// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input type for the card info operation
  struct HrtCommercePaymentGiftCardCustomerInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID
    ) {
      __data = InputDict([
        "customerId": customerId
      ])
    }

    /// Customer Login
    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }
  }

}
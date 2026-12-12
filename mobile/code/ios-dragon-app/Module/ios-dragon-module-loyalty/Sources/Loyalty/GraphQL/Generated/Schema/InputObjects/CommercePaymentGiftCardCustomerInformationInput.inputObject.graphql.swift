// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input to take customer ID
  struct CommercePaymentGiftCardCustomerInformationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: String
    ) {
      __data = InputDict([
        "customerId": customerId
      ])
    }

    /// Customer login Id
    public var customerId: String {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }
  }

}
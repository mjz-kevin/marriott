// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input type for customer information
  struct CommercePaymentGiftCardAddCardInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cardInformation: CommercePaymentGiftCardAddCardInformationInput,
      customerInformation: CommercePaymentGiftCardCustomerInformationInput
    ) {
      __data = InputDict([
        "cardInformation": cardInformation,
        "customerInformation": customerInformation
      ])
    }

    /// Card Information input
    public var cardInformation: CommercePaymentGiftCardAddCardInformationInput {
      get { __data["cardInformation"] }
      set { __data["cardInformation"] = newValue }
    }

    /// Customer information input
    public var customerInformation: CommercePaymentGiftCardCustomerInformationInput {
      get { __data["customerInformation"] }
      set { __data["customerInformation"] = newValue }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// The data input for the card info operation
  struct HrtCommercePaymentGiftCardInfoInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cardInformation: HrtCommercePaymentGiftCardInfoRequestInformationInput,
      customerInformation: HrtCommercePaymentGiftCardCustomerInput
    ) {
      __data = InputDict([
        "cardInformation": cardInformation,
        "customerInformation": customerInformation
      ])
    }

    public var cardInformation: HrtCommercePaymentGiftCardInfoRequestInformationInput {
      get { __data["cardInformation"] }
      set { __data["cardInformation"] = newValue }
    }

    public var customerInformation: HrtCommercePaymentGiftCardCustomerInput {
      get { __data["customerInformation"] }
      set { __data["customerInformation"] = newValue }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input type for reporting a lost card.
  struct CommercePaymentGiftCardReportLostCardInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cardInformation: CommercePaymentGiftCardCardInformationInput,
      customerInformation: CommercePaymentGiftCardCustomerInformationInput
    ) {
      __data = InputDict([
        "cardInformation": cardInformation,
        "customerInformation": customerInformation
      ])
    }

    /// Card information for the lost card.
    public var cardInformation: CommercePaymentGiftCardCardInformationInput {
      get { __data["cardInformation"] }
      set { __data["cardInformation"] = newValue }
    }

    /// Customer information for the account.
    public var customerInformation: CommercePaymentGiftCardCustomerInformationInput {
      get { __data["customerInformation"] }
      set { __data["customerInformation"] = newValue }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input payload for the markCardsAsSeen mutation.
  struct CommercePaymentGiftCardMarkCardsAsSeenInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cardInformation: [CommercePaymentGiftCardMarkCardsAsSeenCardInformationInput],
      customerInformation: CommercePaymentGiftCardCustomerInformationInput
    ) {
      __data = InputDict([
        "cardInformation": cardInformation,
        "customerInformation": customerInformation
      ])
    }

    /// Cards that should have the new card indicator cleared.
    public var cardInformation: [CommercePaymentGiftCardMarkCardsAsSeenCardInformationInput] {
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
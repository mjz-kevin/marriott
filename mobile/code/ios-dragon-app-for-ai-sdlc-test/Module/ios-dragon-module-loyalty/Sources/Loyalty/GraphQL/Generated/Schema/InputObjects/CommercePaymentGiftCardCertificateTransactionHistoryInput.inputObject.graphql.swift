// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input for certificate transaction history
  struct CommercePaymentGiftCardCertificateTransactionHistoryInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cardInformation: CommercePaymentGiftCardCertificateTransactionHistoryCardInformationInput,
      customerInformation: GraphQLNullable<CommercePaymentGiftCardCustomerInformationInput> = nil
    ) {
      __data = InputDict([
        "cardInformation": cardInformation,
        "customerInformation": customerInformation
      ])
    }

    /// Card information
    public var cardInformation: CommercePaymentGiftCardCertificateTransactionHistoryCardInformationInput {
      get { __data["cardInformation"] }
      set { __data["cardInformation"] = newValue }
    }

    /// Customer information required to retrieve transaction history.
    public var customerInformation: GraphQLNullable<CommercePaymentGiftCardCustomerInformationInput> {
      get { __data["customerInformation"] }
      set { __data["customerInformation"] = newValue }
    }
  }

}
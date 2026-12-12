// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Card information input for marking cards as seen.
  struct CommercePaymentGiftCardMarkCardsAsSeenCardInformationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cardISO: String,
      serialNumber: String
    ) {
      __data = InputDict([
        "cardISO": cardISO,
        "serialNumber": serialNumber
      ])
    }

    /// Card ISO number.
    public var cardISO: String {
      get { __data["cardISO"] }
      set { __data["cardISO"] = newValue }
    }

    /// Serial number of the card.
    public var serialNumber: String {
      get { __data["serialNumber"] }
      set { __data["serialNumber"] = newValue }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input type for the card info operation
  struct HrtCommercePaymentGiftCardInfoRequestInformationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cardISO: String,
      securityCode: GraphQLNullable<String> = nil,
      serialNumber: String
    ) {
      __data = InputDict([
        "cardISO": cardISO,
        "securityCode": securityCode,
        "serialNumber": serialNumber
      ])
    }

    /// Card ISO
    public var cardISO: String {
      get { __data["cardISO"] }
      set { __data["cardISO"] = newValue }
    }

    /// The securityCode is to validate the PIN value for the existing card
    public var securityCode: GraphQLNullable<String> {
      get { __data["securityCode"] }
      set { __data["securityCode"] = newValue }
    }

    /// Serial number
    public var serialNumber: String {
      get { __data["serialNumber"] }
      set { __data["serialNumber"] = newValue }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Card information for manage card operation.
  struct CommercePaymentGiftCardManageCardCardInformationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      actionType: GraphQLEnum<CommercePaymentGiftCardActionType>,
      cardISO: String,
      securityCode: GraphQLNullable<String> = nil,
      serialNumber: String
    ) {
      __data = InputDict([
        "actionType": actionType,
        "cardISO": cardISO,
        "securityCode": securityCode,
        "serialNumber": serialNumber
      ])
    }

    /// Action type for managing the card
    public var actionType: GraphQLEnum<CommercePaymentGiftCardActionType> {
      get { __data["actionType"] }
      set { __data["actionType"] = newValue }
    }

    /// Card ISO
    public var cardISO: String {
      get { __data["cardISO"] }
      set { __data["cardISO"] = newValue }
    }

    /// Security code (optional)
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
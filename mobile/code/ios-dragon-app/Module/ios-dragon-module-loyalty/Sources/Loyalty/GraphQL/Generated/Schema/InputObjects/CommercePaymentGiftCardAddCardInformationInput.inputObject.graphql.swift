// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input to get the Card Information
  struct CommercePaymentGiftCardAddCardInformationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cardDescription: GraphQLNullable<String> = nil,
      cardNumber: String,
      newSecurityCode: GraphQLNullable<String> = nil,
      securityCode: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "cardDescription": cardDescription,
        "cardNumber": cardNumber,
        "newSecurityCode": newSecurityCode,
        "securityCode": securityCode
      ])
    }

    /// Card Description
    public var cardDescription: GraphQLNullable<String> {
      get { __data["cardDescription"] }
      set { __data["cardDescription"] = newValue }
    }

    /// Givex Number
    public var cardNumber: String {
      get { __data["cardNumber"] }
      set { __data["cardNumber"] = newValue }
    }

    /// New Security Code
    public var newSecurityCode: GraphQLNullable<String> {
      get { __data["newSecurityCode"] }
      set { __data["newSecurityCode"] = newValue }
    }

    /// Security Code
    public var securityCode: GraphQLNullable<String> {
      get { __data["securityCode"] }
      set { __data["securityCode"] = newValue }
    }
  }

}
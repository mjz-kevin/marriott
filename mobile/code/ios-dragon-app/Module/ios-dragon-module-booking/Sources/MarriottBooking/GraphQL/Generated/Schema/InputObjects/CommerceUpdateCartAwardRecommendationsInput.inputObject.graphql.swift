// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// The award recommendations which needs to applied to a cart for redemption flow
  struct CommerceUpdateCartAwardRecommendationsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      awardNumber: String,
      awardTypeCode: String,
      redeemCurrencyType: GraphQLEnum<CommerceCartRedeemCurrencyType>
    ) {
      __data = InputDict([
        "awardNumber": awardNumber,
        "awardTypeCode": awardTypeCode,
        "redeemCurrencyType": redeemCurrencyType
      ])
    }

    /// Certificate number
    public var awardNumber: String {
      get { __data["awardNumber"] }
      set { __data["awardNumber"] = newValue }
    }

    /// Award type code
    public var awardTypeCode: String {
      get { __data["awardTypeCode"] }
      set { __data["awardTypeCode"] = newValue }
    }

    /// Type of currency (example: Points / Certificate)
    public var redeemCurrencyType: GraphQLEnum<CommerceCartRedeemCurrencyType> {
      get { __data["redeemCurrencyType"] }
      set { __data["redeemCurrencyType"] = newValue }
    }
  }

}
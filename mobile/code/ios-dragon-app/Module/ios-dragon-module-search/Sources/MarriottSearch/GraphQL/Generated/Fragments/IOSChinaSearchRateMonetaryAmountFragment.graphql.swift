// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  struct IOSChinaSearchRateMonetaryAmountFragment: ShopUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaSearchRateMonetaryAmountFragment on MonetaryAmount { __typename amount currency decimalPoint }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.MonetaryAmount }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("amount", ShopUXLGraph.BigInt?.self),
      .field("currency", String.self),
      .field("decimalPoint", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaSearchRateMonetaryAmountFragment.self
    ] }

    /// Big Value
    public var amount: ShopUXLGraph.BigInt? { __data["amount"] }
    /// Currency for the value
    public var currency: String { __data["currency"] }
    /// Number of decimal points to apply to the value
    public var decimalPoint: Int? { __data["decimalPoint"] }

    public init(
      amount: ShopUXLGraph.BigInt? = nil,
      currency: String,
      decimalPoint: Int? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": ShopUXLGraph.Objects.MonetaryAmount.typename,
        "amount": amount,
        "currency": currency,
        "decimalPoint": decimalPoint,
      ])
    }
  }

}
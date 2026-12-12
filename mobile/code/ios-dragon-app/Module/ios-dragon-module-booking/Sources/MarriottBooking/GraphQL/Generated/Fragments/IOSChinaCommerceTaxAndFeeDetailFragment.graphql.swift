// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceTaxAndFeeDetailFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceTaxAndFeeDetailFragment on CommerceTaxAndFeeDetail { __typename code description amount { __typename ...iOSChinaDttMonetaryAmountFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceTaxAndFeeDetail }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String?.self),
      .field("description", String?.self),
      .field("amount", Amount?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommerceTaxAndFeeDetailFragment.self
    ] }

    /// Tax and fee code
    public var code: String? { __data["code"] }
    /// Tax and fee description
    public var description: String? { __data["description"] }
    /// The amount for tax and fee
    public var amount: Amount? { __data["amount"] }

    public init(
      code: String? = nil,
      description: String? = nil,
      amount: Amount? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.CommerceTaxAndFeeDetail.typename,
        "code": code,
        "description": description,
        "amount": amount._fieldData,
      ])
    }

    /// Amount
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Amount: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaDttMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceTaxAndFeeDetailFragment.Amount.self,
        IOSChinaDttMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: BookingUXLGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaDttMonetaryAmountFragment: IOSChinaDttMonetaryAmountFragment { _toFragment() }
      }

      public init(
        amount: BookingUXLGraph.BigInt? = nil,
        currency: String,
        decimalPoint: Int? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.MonetaryAmount.typename,
          "amount": amount,
          "currency": currency,
          "decimalPoint": decimalPoint,
        ])
      }
    }
  }

}
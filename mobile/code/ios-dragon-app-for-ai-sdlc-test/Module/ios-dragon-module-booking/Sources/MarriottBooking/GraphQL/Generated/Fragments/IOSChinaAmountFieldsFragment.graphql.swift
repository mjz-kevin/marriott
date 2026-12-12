// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaAmountFieldsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaAmountFieldsFragment on MonetaryAmountValues { __typename origin { __typename ...iOSChinaDttMonetaryAmountFragment } locale { __typename ...iOSChinaDttMonetaryAmountFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmountValues }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("origin", Origin?.self),
      .field("locale", Locale?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaAmountFieldsFragment.self
    ] }

    /// Value based on origin
    public var origin: Origin? { __data["origin"] }
    /// Value based on locale
    public var locale: Locale? { __data["locale"] }

    public init(
      origin: Origin? = nil,
      locale: Locale? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.MonetaryAmountValues.typename,
        "origin": origin._fieldData,
        "locale": locale._fieldData,
      ])
    }

    /// Origin
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Origin: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaDttMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaAmountFieldsFragment.Origin.self,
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

    /// Locale
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Locale: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaDttMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaAmountFieldsFragment.Locale.self,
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
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderTotalPricingFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderTotalPricingFragment on CommerceOrderTotalPricing { __typename fees { __typename ...iOSChinaTripsMonetaryAmountFragment } grandTotal { __typename ...iOSChinaTripsMonetaryAmountFragment } subtotal { __typename ...iOSChinaTripsMonetaryAmountFragment } taxes { __typename ...iOSChinaTripsMonetaryAmountFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderTotalPricing }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("fees", Fees?.self),
      .field("grandTotal", GrandTotal?.self),
      .field("subtotal", Subtotal?.self),
      .field("taxes", Taxes?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderTotalPricingFragment.self
    ] }

    /// Amount of fees to be added to subtotal for the order
    public var fees: Fees? { __data["fees"] }
    /// Price of order with taxes and fees
    public var grandTotal: GrandTotal? { __data["grandTotal"] }
    /// Price of the order before taxes and fees
    public var subtotal: Subtotal? { __data["subtotal"] }
    /// Amount of tax to be added to subtotal for the order
    public var taxes: Taxes? { __data["taxes"] }

    /// Fees
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Fees: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderTotalPricingFragment.Fees.self,
        IOSChinaTripsMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
      }
    }

    /// GrandTotal
    ///
    /// Parent Type: `MonetaryAmount`
    public struct GrandTotal: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderTotalPricingFragment.GrandTotal.self,
        IOSChinaTripsMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
      }
    }

    /// Subtotal
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Subtotal: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderTotalPricingFragment.Subtotal.self,
        IOSChinaTripsMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
      }
    }

    /// Taxes
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Taxes: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderTotalPricingFragment.Taxes.self,
        IOSChinaTripsMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
      }
    }
  }

}
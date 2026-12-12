// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment on CommerceOrderProductHotelRoomTotalPricing { __typename feeDetails { __typename ...iOSChinaTripsCommerceTaxAndFeeDetailFragment } fees { __typename ...iOSChinaTripsMonetaryAmountFragment } subtotal { __typename ...iOSChinaTripsMonetaryAmountFragment } taxDetails { __typename ...iOSChinaTripsCommerceTaxAndFeeDetailFragment } taxes { __typename ...iOSChinaTripsMonetaryAmountFragment } total { __typename ...iOSChinaTripsMonetaryAmountFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomTotalPricing }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("feeDetails", [FeeDetail?]?.self),
      .field("fees", Fees?.self),
      .field("subtotal", Subtotal?.self),
      .field("taxDetails", [TaxDetail?]?.self),
      .field("taxes", Taxes?.self),
      .field("total", Total?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.self
    ] }

    /// Fee related information for an offer or product
    public var feeDetails: [FeeDetail?]? { __data["feeDetails"] }
    /// Amount of fees to be added to subtotal
    public var fees: Fees? { __data["fees"] }
    /// Price product before taxes and fees
    public var subtotal: Subtotal? { __data["subtotal"] }
    /// Tax related information for an offer or product
    public var taxDetails: [TaxDetail?]? { __data["taxDetails"] }
    /// Amount of tax to be added to subtotal
    public var taxes: Taxes? { __data["taxes"] }
    /// Price of product with taxes and fees
    public var total: Total? { __data["total"] }

    /// FeeDetail
    ///
    /// Parent Type: `CommerceTaxAndFeeDetail`
    public struct FeeDetail: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceTaxAndFeeDetail }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceTaxAndFeeDetailFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.FeeDetail.self,
        IOSChinaTripsCommerceTaxAndFeeDetailFragment.self
      ] }

      /// The amount for tax and fee
      public var amount: Amount? { __data["amount"] }
      /// Tax and fee code
      public var code: String? { __data["code"] }
      /// Tax and fee description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceTaxAndFeeDetailFragment: IOSChinaTripsCommerceTaxAndFeeDetailFragment { _toFragment() }
      }

      public typealias Amount = IOSChinaTripsCommerceTaxAndFeeDetailFragment.Amount
    }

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
        IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Fees.self,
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
        IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Subtotal.self,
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

    /// TaxDetail
    ///
    /// Parent Type: `CommerceTaxAndFeeDetail`
    public struct TaxDetail: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceTaxAndFeeDetail }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceTaxAndFeeDetailFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.TaxDetail.self,
        IOSChinaTripsCommerceTaxAndFeeDetailFragment.self
      ] }

      /// The amount for tax and fee
      public var amount: Amount? { __data["amount"] }
      /// Tax and fee code
      public var code: String? { __data["code"] }
      /// Tax and fee description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceTaxAndFeeDetailFragment: IOSChinaTripsCommerceTaxAndFeeDetailFragment { _toFragment() }
      }

      public typealias Amount = IOSChinaTripsCommerceTaxAndFeeDetailFragment.Amount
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
        IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Taxes.self,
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

    /// Total
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Total: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Total.self,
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
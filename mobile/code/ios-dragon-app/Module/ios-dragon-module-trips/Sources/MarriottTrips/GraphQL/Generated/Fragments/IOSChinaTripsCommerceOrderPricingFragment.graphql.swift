// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderPricingFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderPricingFragment on CommerceOrder { __typename totalPricing { __typename ...iOSChinaTripsCommerceOrderTotalPricingFragment } items { __typename ...iOSChinaTripsCommerceOrderItemPricingFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrder }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("totalPricing", TotalPricing?.self),
      .field("items", [Item?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderPricingFragment.self
    ] }

    /// Total pricing of order
    public var totalPricing: TotalPricing? { __data["totalPricing"] }
    /// Line items in the order
    public var items: [Item?]? { __data["items"] }

    /// TotalPricing
    ///
    /// Parent Type: `CommerceOrderTotalPricing`
    public struct TotalPricing: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderTotalPricing }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceOrderTotalPricingFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderPricingFragment.TotalPricing.self,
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

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceOrderTotalPricingFragment: IOSChinaTripsCommerceOrderTotalPricingFragment { _toFragment() }
      }

      public typealias Fees = IOSChinaTripsCommerceOrderTotalPricingFragment.Fees

      public typealias GrandTotal = IOSChinaTripsCommerceOrderTotalPricingFragment.GrandTotal

      public typealias Subtotal = IOSChinaTripsCommerceOrderTotalPricingFragment.Subtotal

      public typealias Taxes = IOSChinaTripsCommerceOrderTotalPricingFragment.Taxes
    }

    /// Item
    ///
    /// Parent Type: `CommerceOrderItem`
    public struct Item: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceOrderItemPricingFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderPricingFragment.Item.self,
        IOSChinaTripsCommerceOrderItemPricingFragment.self
      ] }

      /// Total pricing of order line item
      public var totalPricing: TotalPricing? { __data["totalPricing"] }
      /// The type of product whether room reservation, insurance, etc
      public var productType: ProductType? { __data["productType"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceOrderItemPricingFragment: IOSChinaTripsCommerceOrderItemPricingFragment { _toFragment() }
      }

      public typealias TotalPricing = IOSChinaTripsCommerceOrderItemPricingFragment.TotalPricing

      public typealias ProductType = IOSChinaTripsCommerceOrderItemPricingFragment.ProductType
    }
  }

}
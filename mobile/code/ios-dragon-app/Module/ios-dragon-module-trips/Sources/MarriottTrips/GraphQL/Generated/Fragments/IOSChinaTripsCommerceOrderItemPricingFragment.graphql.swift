// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderItemPricingFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderItemPricingFragment on CommerceOrderItem { __typename totalPricing { __typename ...iOSChinaTripsCommerceOrderItemTotalPricingFragment } productType { __typename ... on CommerceOrderItemProductTypeHotelRoom { sleepingRoomSegment { __typename product { __typename totalPricing { __typename ...iOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment } } } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("totalPricing", TotalPricing?.self),
      .field("productType", ProductType?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderItemPricingFragment.self
    ] }

    /// Total pricing of order line item
    public var totalPricing: TotalPricing? { __data["totalPricing"] }
    /// The type of product whether room reservation, insurance, etc
    public var productType: ProductType? { __data["productType"] }

    /// TotalPricing
    ///
    /// Parent Type: `CommerceOrderItemTotalPricing`
    public struct TotalPricing: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemTotalPricing }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceOrderItemTotalPricingFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemPricingFragment.TotalPricing.self,
        IOSChinaTripsCommerceOrderItemTotalPricingFragment.self
      ] }

      /// Amount of fees to be added to subtotal for the order line item
      public var fees: Fees? { __data["fees"] }
      /// Price of order line item with taxes and fees
      public var grandTotal: GrandTotal? { __data["grandTotal"] }
      /// How many points this order line item cost
      public var points: TripsUXLGraph.BigInt? { __data["points"] }
      /// Price of order line item before taxes and fees
      public var subtotal: Subtotal? { __data["subtotal"] }
      /// Amount of tax to be added to subtotal for the order line item
      public var taxes: Taxes? { __data["taxes"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceOrderItemTotalPricingFragment: IOSChinaTripsCommerceOrderItemTotalPricingFragment { _toFragment() }
      }

      public typealias Fees = IOSChinaTripsCommerceOrderItemTotalPricingFragment.Fees

      public typealias GrandTotal = IOSChinaTripsCommerceOrderItemTotalPricingFragment.GrandTotal

      public typealias Subtotal = IOSChinaTripsCommerceOrderItemTotalPricingFragment.Subtotal

      public typealias Taxes = IOSChinaTripsCommerceOrderItemTotalPricingFragment.Taxes
    }

    /// ProductType
    ///
    /// Parent Type: `CommerceOrderItemProductType`
    public struct ProductType: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceOrderItemProductType }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCommerceOrderItemProductTypeHotelRoom.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemPricingFragment.ProductType.self
      ] }

      public var asCommerceOrderItemProductTypeHotelRoom: AsCommerceOrderItemProductTypeHotelRoom? { _asInlineFragment() }

      /// ProductType.AsCommerceOrderItemProductTypeHotelRoom
      ///
      /// Parent Type: `CommerceOrderItemProductTypeHotelRoom`
      public struct AsCommerceOrderItemProductTypeHotelRoom: TripsUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaTripsCommerceOrderItemPricingFragment.ProductType
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductTypeHotelRoom }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("sleepingRoomSegment", SleepingRoomSegment?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemPricingFragment.ProductType.self,
          IOSChinaTripsCommerceOrderItemPricingFragment.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self
        ] }

        /// Sleeping room segment, can be used as a shortcut in queries that only need data from the room
        public var sleepingRoomSegment: SleepingRoomSegment? { __data["sleepingRoomSegment"] }

        /// ProductType.AsCommerceOrderItemProductTypeHotelRoom.SleepingRoomSegment
        ///
        /// Parent Type: `CommerceOrderItemProductHotelSleepingRoomSegment`
        public struct SleepingRoomSegment: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelSleepingRoomSegment }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("product", Product?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemPricingFragment.ProductType.AsCommerceOrderItemProductTypeHotelRoom.SleepingRoomSegment.self
          ] }

          /// Product for this segment such as a hotel room
          public var product: Product? { __data["product"] }

          /// ProductType.AsCommerceOrderItemProductTypeHotelRoom.SleepingRoomSegment.Product
          ///
          /// Parent Type: `CommerceOrderProductHotelRoom`
          public struct Product: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoom }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("totalPricing", TotalPricing?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCommerceOrderItemPricingFragment.ProductType.AsCommerceOrderItemProductTypeHotelRoom.SleepingRoomSegment.Product.self
            ] }

            /// Cost of the hotel room
            public var totalPricing: TotalPricing? { __data["totalPricing"] }

            /// ProductType.AsCommerceOrderItemProductTypeHotelRoom.SleepingRoomSegment.Product.TotalPricing
            ///
            /// Parent Type: `CommerceOrderProductHotelRoomTotalPricing`
            public struct TotalPricing: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomTotalPricing }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderItemPricingFragment.ProductType.AsCommerceOrderItemProductTypeHotelRoom.SleepingRoomSegment.Product.TotalPricing.self,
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

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment: IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment { _toFragment() }
              }

              public typealias FeeDetail = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.FeeDetail

              public typealias Fees = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Fees

              public typealias Subtotal = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Subtotal

              public typealias TaxDetail = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.TaxDetail

              public typealias Taxes = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Taxes

              public typealias Total = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Total
            }
          }
        }
      }
    }
  }

}
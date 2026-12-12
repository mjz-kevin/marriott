// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceUpdateCartRedemptionRecommendationsResults: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceUpdateCartRedemptionRecommendationsResults on CommerceUpdateCartRedemptionRecommendationsResults { __typename cart { __typename ...iOSChinaCommerceCartFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceUpdateCartRedemptionRecommendationsResults }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("cart", Cart.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommerceUpdateCartRedemptionRecommendationsResults.self
    ] }

    /// The response of the entire cart by id
    public var cart: Cart { __data["cart"] }

    public init(
      cart: Cart
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.CommerceUpdateCartRedemptionRecommendationsResults.typename,
        "cart": cart._fieldData,
      ])
    }

    /// Cart
    ///
    /// Parent Type: `CommerceCartByIdResponse`
    public struct Cart: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceCartByIdResponse }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCommerceCart.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceUpdateCartRedemptionRecommendationsResults.Cart.self
      ] }

      public var asCommerceCart: AsCommerceCart? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Cart.AsCommerceCart
      ///
      /// Parent Type: `CommerceCart`
      public struct AsCommerceCart: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaCommerceUpdateCartRedemptionRecommendationsResults.Cart
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCart }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaCommerceCartFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceUpdateCartRedemptionRecommendationsResults.Cart.self,
          IOSChinaCommerceUpdateCartRedemptionRecommendationsResults.Cart.AsCommerceCart.self,
          IOSChinaCommerceCartFragment.self
        ] }

        /// Unique identifier for the cart
        public var id: BookingUXLGraph.ID { __data["id"] }
        /// Grouping of line items. Note: currently only a single item group can be used to create an order.
        public var itemGroups: [ItemGroup?]? { __data["itemGroups"] }
        /// Redemptions details for the entire cart
        public var redemptionDetail: RedemptionDetail? { __data["redemptionDetail"] }
        /// Total cost of all items groups in the cart
        public var totalPricing: TotalPricing? { __data["totalPricing"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaCommerceCartFragment: IOSChinaCommerceCartFragment { _toFragment() }
        }

        public init(
          id: BookingUXLGraph.ID,
          itemGroups: [ItemGroup?]? = nil,
          redemptionDetail: RedemptionDetail? = nil,
          totalPricing: TotalPricing? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceCart.typename,
            "id": id,
            "itemGroups": itemGroups._fieldData,
            "redemptionDetail": redemptionDetail._fieldData,
            "totalPricing": totalPricing._fieldData,
          ])
        }

        public typealias ItemGroup = IOSChinaCommerceCartFragment.ItemGroup

        public typealias RedemptionDetail = IOSChinaCommerceCartFragment.RedemptionDetail

        public typealias TotalPricing = IOSChinaCommerceCartFragment.TotalPricing
      }
    }
  }

}
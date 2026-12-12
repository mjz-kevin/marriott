// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceCreateCartToModifyOrderResponse: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceCreateCartToModifyOrderResponse on CommerceCreateCartToModifyOrderResponse { __typename cart { __typename ...iOSChinaCommerceCartFragment ...iOSChinaDttResponseStatusFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCreateCartToModifyOrderResponse }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("cart", Cart?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommerceCreateCartToModifyOrderResponse.self
    ] }

    /// Cart that is created
    public var cart: Cart? { __data["cart"] }

    public init(
      cart: Cart? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.CommerceCreateCartToModifyOrderResponse.typename,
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
        .inlineFragment(AsResponseStatus.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCreateCartToModifyOrderResponse.Cart.self
      ] }

      public var asCommerceCart: AsCommerceCart? { _asInlineFragment() }
      public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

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

        public typealias RootEntityType = IOSChinaCommerceCreateCartToModifyOrderResponse.Cart
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCart }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaCommerceCartFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCreateCartToModifyOrderResponse.Cart.self,
          IOSChinaCommerceCreateCartToModifyOrderResponse.Cart.AsCommerceCart.self,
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

      /// Cart.AsResponseStatus
      ///
      /// Parent Type: `ResponseStatus`
      public struct AsResponseStatus: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaCommerceCreateCartToModifyOrderResponse.Cart
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaDttResponseStatusFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCreateCartToModifyOrderResponse.Cart.self,
          IOSChinaCommerceCreateCartToModifyOrderResponse.Cart.AsResponseStatus.self,
          IOSChinaDttResponseStatusFragment.self
        ] }

        /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
        public var code: String { __data["code"] }
        /// httpStatus code like 422
        public var httpStatus: Int? { __data["httpStatus"] }
        /// Errors from MGP domain services
        public var errors: [Error_SelectionSet]? { __data["errors"] }
        /// DTT warnings
        public var warnings: [Warning]? { __data["warnings"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaDttResponseStatusFragment: IOSChinaDttResponseStatusFragment { _toFragment() }
        }

        public init(
          __typename: String,
          code: String,
          httpStatus: Int? = nil,
          errors: [Error_SelectionSet]? = nil,
          warnings: [Warning]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
            "code": code,
            "httpStatus": httpStatus,
            "errors": errors._fieldData,
            "warnings": warnings._fieldData,
          ])
        }

        public typealias Error_SelectionSet = IOSChinaDttResponseStatusFragment.Error_SelectionSet

        public typealias Warning = IOSChinaDttResponseStatusFragment.Warning
      }
    }
  }

}
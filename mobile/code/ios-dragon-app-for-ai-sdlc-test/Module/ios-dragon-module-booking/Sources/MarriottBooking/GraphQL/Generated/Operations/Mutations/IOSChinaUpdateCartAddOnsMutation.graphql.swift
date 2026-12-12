// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaUpdateCartAddOnsMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaUpdateCartAddOns"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaUpdateCartAddOns($input: CommerceUpdateCartAddOnsInput!) { commerce { __typename cart { __typename updateCartAddOns(input: $input) { __typename ... on CommerceUpdateCartAddOns { cart { __typename ...iOSChinaCommerceCartFragment } } ...iOSChinaDttResponseStatusFragment } } } }"#,
        fragments: [IOSChinaCommerceCartFragment.self, IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.self, IOSChinaCommerceCartItemRedemptionDetailsFragment.self, IOSChinaCommerceCartProductHotelRoomFragment.self, IOSChinaCommerceCartProductTypeHotelRoomFragment.self, IOSChinaCommerceTaxAndFeeDetailFragment.self, IOSChinaDttMonetaryAmountFragment.self, IOSChinaDttResponseStatusFragment.self, IOSChinaHotelRoomAcceptedPaymentMethodFragment.self, IOSChinaHotelRoomNrpAddOnsFragment.self, IOSChinaLookupFragment.self, IOSChinaRateAmountCashAndPointsFragment.self, IOSChinaRateAmountCashFragment.self, IOSChinaRateAmountPointsFragment.self]
      ))

    public var input: CommerceUpdateCartAddOnsInput

    public init(input: CommerceUpdateCartAddOnsInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUpdateCartAddOnsMutation.Data.self
      ] }

      /// Commerce related mutations
      public var commerce: Commerce { __data["commerce"] }

      public init(
        commerce: Commerce
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Mutation.typename,
          "commerce": commerce._fieldData,
        ])
      }

      /// Commerce
      ///
      /// Parent Type: `CommerceMutation`
      public struct Commerce: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("cart", Cart.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUpdateCartAddOnsMutation.Data.Commerce.self
        ] }

        /// Commerce cart related mutations
        public var cart: Cart { __data["cart"] }

        public init(
          cart: Cart
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceMutation.typename,
            "cart": cart._fieldData,
          ])
        }

        /// Commerce.Cart
        ///
        /// Parent Type: `CommerceCartMutation`
        public struct Cart: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("updateCartAddOns", UpdateCartAddOns.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.self
          ] }

          /// Update cart addons
          public var updateCartAddOns: UpdateCartAddOns { __data["updateCartAddOns"] }

          public init(
            updateCartAddOns: UpdateCartAddOns
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceCartMutation.typename,
              "updateCartAddOns": updateCartAddOns._fieldData,
            ])
          }

          /// Commerce.Cart.UpdateCartAddOns
          ///
          /// Parent Type: `CommerceUpdateCartAddOnsResponse`
          public struct UpdateCartAddOns: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceUpdateCartAddOnsResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsCommerceUpdateCartAddOns.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns.self
            ] }

            public var asCommerceUpdateCartAddOns: AsCommerceUpdateCartAddOns? { _asInlineFragment() }
            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Commerce.Cart.UpdateCartAddOns.AsCommerceUpdateCartAddOns
            ///
            /// Parent Type: `CommerceUpdateCartAddOns`
            public struct AsCommerceUpdateCartAddOns: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceUpdateCartAddOns }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("cart", Cart?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns.self,
                IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns.AsCommerceUpdateCartAddOns.self
              ] }

              /// The response of the entire cart by id
              public var cart: Cart? { __data["cart"] }

              public init(
                cart: Cart? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.CommerceUpdateCartAddOns.typename,
                  "cart": cart._fieldData,
                ])
              }

              /// Commerce.Cart.UpdateCartAddOns.AsCommerceUpdateCartAddOns.Cart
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
                  IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns.AsCommerceUpdateCartAddOns.Cart.self
                ] }

                public var asCommerceCart: AsCommerceCart? { _asInlineFragment() }

                public init(
                  __typename: String
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": __typename,
                  ])
                }

                /// Commerce.Cart.UpdateCartAddOns.AsCommerceUpdateCartAddOns.Cart.AsCommerceCart
                ///
                /// Parent Type: `CommerceCart`
                public struct AsCommerceCart: BookingUXLGraph.InlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns.AsCommerceUpdateCartAddOns.Cart
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCart }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .fragment(IOSChinaCommerceCartFragment.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns.AsCommerceUpdateCartAddOns.Cart.self,
                    IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns.AsCommerceUpdateCartAddOns.Cart.AsCommerceCart.self,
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

            /// Commerce.Cart.UpdateCartAddOns.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaDttResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns.self,
                IOSChinaUpdateCartAddOnsMutation.Data.Commerce.Cart.UpdateCartAddOns.AsResponseStatus.self,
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
    }
  }

}
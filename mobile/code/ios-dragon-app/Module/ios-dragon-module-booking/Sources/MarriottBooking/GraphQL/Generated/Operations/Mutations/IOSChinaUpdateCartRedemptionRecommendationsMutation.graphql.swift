// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaUpdateCartRedemptionRecommendationsMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaUpdateCartRedemptionRecommendations"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaUpdateCartRedemptionRecommendations($cartId: ID!, $input: [CommerceUpdateCartRedemptionRecommendationsInput!]!) { commerce { __typename cart { __typename updateCartRedemptionRecommendations(cartId: $cartId, input: $input) { __typename ...iOSChinaCommerceUpdateCartRedemptionRecommendationsResults ...iOSChinaDttResponseStatusFragment } } } }"#,
        fragments: [IOSChinaCommerceCartFragment.self, IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.self, IOSChinaCommerceCartItemRedemptionDetailsFragment.self, IOSChinaCommerceCartProductHotelRoomFragment.self, IOSChinaCommerceCartProductTypeHotelRoomFragment.self, IOSChinaCommerceTaxAndFeeDetailFragment.self, IOSChinaCommerceUpdateCartRedemptionRecommendationsResults.self, IOSChinaDttMonetaryAmountFragment.self, IOSChinaDttResponseStatusFragment.self, IOSChinaHotelRoomAcceptedPaymentMethodFragment.self, IOSChinaHotelRoomNrpAddOnsFragment.self, IOSChinaLookupFragment.self, IOSChinaRateAmountCashAndPointsFragment.self, IOSChinaRateAmountCashFragment.self, IOSChinaRateAmountPointsFragment.self]
      ))

    public var cartId: ID
    public var input: [CommerceUpdateCartRedemptionRecommendationsInput]

    public init(
      cartId: ID,
      input: [CommerceUpdateCartRedemptionRecommendationsInput]
    ) {
      self.cartId = cartId
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "cartId": cartId,
      "input": input
    ] }

    public struct Data: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUpdateCartRedemptionRecommendationsMutation.Data.self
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
          IOSChinaUpdateCartRedemptionRecommendationsMutation.Data.Commerce.self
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
            .field("updateCartRedemptionRecommendations", UpdateCartRedemptionRecommendations.self, arguments: [
              "cartId": .variable("cartId"),
              "input": .variable("input")
            ]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaUpdateCartRedemptionRecommendationsMutation.Data.Commerce.Cart.self
          ] }

          /// Updates the recommendations in the specified cart
          public var updateCartRedemptionRecommendations: UpdateCartRedemptionRecommendations { __data["updateCartRedemptionRecommendations"] }

          public init(
            updateCartRedemptionRecommendations: UpdateCartRedemptionRecommendations
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceCartMutation.typename,
              "updateCartRedemptionRecommendations": updateCartRedemptionRecommendations._fieldData,
            ])
          }

          /// Commerce.Cart.UpdateCartRedemptionRecommendations
          ///
          /// Parent Type: `CommerceUpdateCartRedemptionRecommendationsResponse`
          public struct UpdateCartRedemptionRecommendations: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceUpdateCartRedemptionRecommendationsResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsCommerceUpdateCartRedemptionRecommendationsResults.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaUpdateCartRedemptionRecommendationsMutation.Data.Commerce.Cart.UpdateCartRedemptionRecommendations.self
            ] }

            public var asCommerceUpdateCartRedemptionRecommendationsResults: AsCommerceUpdateCartRedemptionRecommendationsResults? { _asInlineFragment() }
            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Commerce.Cart.UpdateCartRedemptionRecommendations.AsCommerceUpdateCartRedemptionRecommendationsResults
            ///
            /// Parent Type: `CommerceUpdateCartRedemptionRecommendationsResults`
            public struct AsCommerceUpdateCartRedemptionRecommendationsResults: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaUpdateCartRedemptionRecommendationsMutation.Data.Commerce.Cart.UpdateCartRedemptionRecommendations
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceUpdateCartRedemptionRecommendationsResults }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaCommerceUpdateCartRedemptionRecommendationsResults.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaUpdateCartRedemptionRecommendationsMutation.Data.Commerce.Cart.UpdateCartRedemptionRecommendations.self,
                IOSChinaUpdateCartRedemptionRecommendationsMutation.Data.Commerce.Cart.UpdateCartRedemptionRecommendations.AsCommerceUpdateCartRedemptionRecommendationsResults.self,
                IOSChinaCommerceUpdateCartRedemptionRecommendationsResults.self
              ] }

              /// The response of the entire cart by id
              public var cart: Cart { __data["cart"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaCommerceUpdateCartRedemptionRecommendationsResults: IOSChinaCommerceUpdateCartRedemptionRecommendationsResults { _toFragment() }
              }

              public init(
                cart: Cart
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.CommerceUpdateCartRedemptionRecommendationsResults.typename,
                  "cart": cart._fieldData,
                ])
              }

              public typealias Cart = IOSChinaCommerceUpdateCartRedemptionRecommendationsResults.Cart
            }

            /// Commerce.Cart.UpdateCartRedemptionRecommendations.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaUpdateCartRedemptionRecommendationsMutation.Data.Commerce.Cart.UpdateCartRedemptionRecommendations
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaDttResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaUpdateCartRedemptionRecommendationsMutation.Data.Commerce.Cart.UpdateCartRedemptionRecommendations.self,
                IOSChinaUpdateCartRedemptionRecommendationsMutation.Data.Commerce.Cart.UpdateCartRedemptionRecommendations.AsResponseStatus.self,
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
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCreateCartToModifyOrderMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaCreateCartToModifyOrderMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaCreateCartToModifyOrderMutation($input: CommerceCreateCartToModifyOrderInput!) { commerce { __typename cart { __typename createCartToModifyOrder(input: $input) { __typename ...iOSChinaCommerceCreateCartToModifyOrderResponse } } } }"#,
        fragments: [IOSChinaCommerceCartFragment.self, IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.self, IOSChinaCommerceCartItemRedemptionDetailsFragment.self, IOSChinaCommerceCartProductHotelRoomFragment.self, IOSChinaCommerceCartProductTypeHotelRoomFragment.self, IOSChinaCommerceCreateCartToModifyOrderResponse.self, IOSChinaCommerceTaxAndFeeDetailFragment.self, IOSChinaDttMonetaryAmountFragment.self, IOSChinaDttResponseStatusFragment.self, IOSChinaHotelRoomAcceptedPaymentMethodFragment.self, IOSChinaHotelRoomNrpAddOnsFragment.self, IOSChinaLookupFragment.self, IOSChinaRateAmountCashAndPointsFragment.self, IOSChinaRateAmountCashFragment.self, IOSChinaRateAmountPointsFragment.self]
      ))

    public var input: CommerceCreateCartToModifyOrderInput

    public init(input: CommerceCreateCartToModifyOrderInput) {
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
        IOSChinaCreateCartToModifyOrderMutation.Data.self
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
          IOSChinaCreateCartToModifyOrderMutation.Data.Commerce.self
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
            .field("createCartToModifyOrder", CreateCartToModifyOrder.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCreateCartToModifyOrderMutation.Data.Commerce.Cart.self
          ] }

          /// Create a cart using a confirmation number of an existing reservation
          public var createCartToModifyOrder: CreateCartToModifyOrder { __data["createCartToModifyOrder"] }

          public init(
            createCartToModifyOrder: CreateCartToModifyOrder
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceCartMutation.typename,
              "createCartToModifyOrder": createCartToModifyOrder._fieldData,
            ])
          }

          /// Commerce.Cart.CreateCartToModifyOrder
          ///
          /// Parent Type: `CommerceCreateCartToModifyOrderResponse`
          public struct CreateCartToModifyOrder: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCreateCartToModifyOrderResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaCommerceCreateCartToModifyOrderResponse.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCreateCartToModifyOrderMutation.Data.Commerce.Cart.CreateCartToModifyOrder.self,
              IOSChinaCommerceCreateCartToModifyOrderResponse.self
            ] }

            /// Cart that is created
            public var cart: Cart? { __data["cart"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaCommerceCreateCartToModifyOrderResponse: IOSChinaCommerceCreateCartToModifyOrderResponse { _toFragment() }
            }

            public init(
              cart: Cart? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.CommerceCreateCartToModifyOrderResponse.typename,
                "cart": cart._fieldData,
              ])
            }

            public typealias Cart = IOSChinaCommerceCreateCartToModifyOrderResponse.Cart
          }
        }
      }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCreateCartMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaCreateCartMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaCreateCartMutation($input: CommerceCreateCartInput!) { commerce { __typename cart { __typename createCart(input: $input) { __typename ...iOSChinaCommerceCreateCartResultsFragment ...iOSChinaDttResponseStatusFragment } } } }"#,
        fragments: [IOSChinaCommerceCartFragment.self, IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.self, IOSChinaCommerceCartItemRedemptionDetailsFragment.self, IOSChinaCommerceCartProductHotelRoomFragment.self, IOSChinaCommerceCartProductTypeHotelRoomFragment.self, IOSChinaCommerceCreateCartResultsFragment.self, IOSChinaCommerceTaxAndFeeDetailFragment.self, IOSChinaDttMonetaryAmountFragment.self, IOSChinaDttResponseStatusFragment.self, IOSChinaHotelRoomAcceptedPaymentMethodFragment.self, IOSChinaHotelRoomNrpAddOnsFragment.self, IOSChinaLookupFragment.self, IOSChinaRateAmountCashAndPointsFragment.self, IOSChinaRateAmountCashFragment.self, IOSChinaRateAmountPointsFragment.self]
      ))

    public var input: CommerceCreateCartInput

    public init(input: CommerceCreateCartInput) {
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
        IOSChinaCreateCartMutation.Data.self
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
          IOSChinaCreateCartMutation.Data.Commerce.self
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
            .field("createCart", CreateCart.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCreateCartMutation.Data.Commerce.Cart.self
          ] }

          /// Create a cart using a product Id or Offer Id
          public var createCart: CreateCart { __data["createCart"] }

          public init(
            createCart: CreateCart
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceCartMutation.typename,
              "createCart": createCart._fieldData,
            ])
          }

          /// Commerce.Cart.CreateCart
          ///
          /// Parent Type: `CommerceCreateCartResponse`
          public struct CreateCart: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceCreateCartResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsCommerceCreateCartResults.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCreateCartMutation.Data.Commerce.Cart.CreateCart.self
            ] }

            public var asCommerceCreateCartResults: AsCommerceCreateCartResults? { _asInlineFragment() }
            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Commerce.Cart.CreateCart.AsCommerceCreateCartResults
            ///
            /// Parent Type: `CommerceCreateCartResults`
            public struct AsCommerceCreateCartResults: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaCreateCartMutation.Data.Commerce.Cart.CreateCart
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCreateCartResults }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaCommerceCreateCartResultsFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaCreateCartMutation.Data.Commerce.Cart.CreateCart.self,
                IOSChinaCreateCartMutation.Data.Commerce.Cart.CreateCart.AsCommerceCreateCartResults.self,
                IOSChinaCommerceCreateCartResultsFragment.self
              ] }

              /// The response of the entire cart by id
              public var cart: Cart? { __data["cart"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaCommerceCreateCartResultsFragment: IOSChinaCommerceCreateCartResultsFragment { _toFragment() }
              }

              public init(
                cart: Cart? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.CommerceCreateCartResults.typename,
                  "cart": cart._fieldData,
                ])
              }

              public typealias Cart = IOSChinaCommerceCreateCartResultsFragment.Cart
            }

            /// Commerce.Cart.CreateCart.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaCreateCartMutation.Data.Commerce.Cart.CreateCart
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaDttResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaCreateCartMutation.Data.Commerce.Cart.CreateCart.self,
                IOSChinaCreateCartMutation.Data.Commerce.Cart.CreateCart.AsResponseStatus.self,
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
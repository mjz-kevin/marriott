// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaProductByIdTermsAndConditionsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaProductByIdTermsAndConditionsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaProductByIdTermsAndConditionsQuery($productId: ID!) { commerce { __typename product { __typename productById(id: $productId) { __typename ...iOSChinaHotelRoomTermsAndConditionsFragment ...iOSChinaDttResponseStatusFragment } } } }"#,
        fragments: [IOSChinaDttMonetaryAmountFragment.self, IOSChinaDttResponseStatusFragment.self, IOSChinaHotelRoomTermsAndConditionsAmountPercentFragment.self, IOSChinaHotelRoomTermsAndConditionsDeadlineFragment.self, IOSChinaHotelRoomTermsAndConditionsFragment.self, IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment.self, IOSChinaLocaleFragment.self, IOSChinaLookupFragment.self, IOSChinaRateAmountCashFragment.self]
      ))

    public var productId: ID

    public init(productId: ID) {
      self.productId = productId
    }

    @_spi(Unsafe) public var __variables: Variables? { ["productId": productId] }

    public struct Data: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaProductByIdTermsAndConditionsQuery.Data.self
      ] }

      /// Commerce related queries
      public var commerce: Commerce { __data["commerce"] }

      public init(
        commerce: Commerce
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Query.typename,
          "commerce": commerce._fieldData,
        ])
      }

      /// Commerce
      ///
      /// Parent Type: `CommerceQuery`
      public struct Commerce: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceQuery }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("product", Product.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaProductByIdTermsAndConditionsQuery.Data.Commerce.self
        ] }

        /// Queries related to products being sold
        public var product: Product { __data["product"] }

        public init(
          product: Product
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceQuery.typename,
            "product": product._fieldData,
          ])
        }

        /// Commerce.Product
        ///
        /// Parent Type: `CommerceProductQuery`
        public struct Product: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceProductQuery }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("productById", ProductById?.self, arguments: ["id": .variable("productId")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaProductByIdTermsAndConditionsQuery.Data.Commerce.Product.self
          ] }

          /// Retrieve a single product by ID
          public var productById: ProductById? { __data["productById"] }

          public init(
            productById: ProductById? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceProductQuery.typename,
              "productById": productById._fieldData,
            ])
          }

          /// Commerce.Product.ProductById
          ///
          /// Parent Type: `CommerceProductByIdResponse`
          public struct ProductById: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceProductByIdResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsHotelRoom.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaProductByIdTermsAndConditionsQuery.Data.Commerce.Product.ProductById.self
            ] }

            public var asHotelRoom: AsHotelRoom? { _asInlineFragment() }
            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Commerce.Product.ProductById.AsHotelRoom
            ///
            /// Parent Type: `HotelRoom`
            public struct AsHotelRoom: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaProductByIdTermsAndConditionsQuery.Data.Commerce.Product.ProductById
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoom }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaHotelRoomTermsAndConditionsFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaProductByIdTermsAndConditionsQuery.Data.Commerce.Product.ProductById.self,
                IOSChinaProductByIdTermsAndConditionsQuery.Data.Commerce.Product.ProductById.AsHotelRoom.self,
                IOSChinaHotelRoomTermsAndConditionsFragment.self
              ] }

              /// Hotel room terms & conditions. Not advised to be used with searchProductsByProperty query. Optionally pass in segment (for eapi), only if necessary as it's an expensive operation
              public var termsAndConditions: TermsAndConditions? { __data["termsAndConditions"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaHotelRoomTermsAndConditionsFragment: IOSChinaHotelRoomTermsAndConditionsFragment { _toFragment() }
              }

              public init(
                termsAndConditions: TermsAndConditions? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.HotelRoom.typename,
                  "termsAndConditions": termsAndConditions._fieldData,
                ])
              }

              public typealias TermsAndConditions = IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions
            }

            /// Commerce.Product.ProductById.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaProductByIdTermsAndConditionsQuery.Data.Commerce.Product.ProductById
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaDttResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaProductByIdTermsAndConditionsQuery.Data.Commerce.Product.ProductById.self,
                IOSChinaProductByIdTermsAndConditionsQuery.Data.Commerce.Product.ProductById.AsResponseStatus.self,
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
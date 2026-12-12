// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaSearchProductsByPropertyQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaSearchProductsByPropertyQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaSearchProductsByPropertyQuery($offset: Int, $limit: Int, $search: ProductByPropertySearchInput!) { commerce { __typename product { __typename searchProductsByProperty(offset: $offset, limit: $limit, search: $search) { __typename ...iOSChinaProductSearchByPropertyConnectionFragment ...iOSChinaDttResponseStatusFragment } } } }"#,
        fragments: [IOSChinaDttMonetaryAmountFragment.self, IOSChinaDttResponseStatusFragment.self, IOSChinaHotelRoomAttributeFragment.self, IOSChinaHotelRoomAvailabilityAttributesFragment.self, IOSChinaHotelRoomBasicInformationFragment.self, IOSChinaHotelRoomFragment.self, IOSChinaHotelRoomRateDetailsFragment.self, IOSChinaHotelRoomRateDetailsRateModesCashAndPointsFragment.self, IOSChinaHotelRoomRateDetailsRateModesCashFragment.self, IOSChinaHotelRoomRateDetailsRateModesPointsFragment.self, IOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment.self, IOSChinaHotelRoomRateFragment.self, IOSChinaHotelRoomRateModesCashAndPointsFragment.self, IOSChinaHotelRoomRateModesCashFragment.self, IOSChinaHotelRoomRateModesPointsFragment.self, IOSChinaHotelRoomRateModesPointsPlusCashUpgradeFragment.self, IOSChinaHotelRoomRoomDetailsFragment.self, IOSChinaHotelRoomTotalPricingFragment.self, IOSChinaLookupFragment.self, IOSChinaProductSearchByPropertyConnectionFragment.self, IOSChinaRateAmountCashAndPointsFragment.self, IOSChinaRateAmountCashFragment.self, IOSChinaRateAmountPointsFragment.self]
      ))

    public var offset: GraphQLNullable<Int32>
    public var limit: GraphQLNullable<Int32>
    public var search: ProductByPropertySearchInput

    public init(
      offset: GraphQLNullable<Int32>,
      limit: GraphQLNullable<Int32>,
      search: ProductByPropertySearchInput
    ) {
      self.offset = offset
      self.limit = limit
      self.search = search
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "offset": offset,
      "limit": limit,
      "search": search
    ] }

    public struct Data: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchProductsByPropertyQuery.Data.self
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
          IOSChinaSearchProductsByPropertyQuery.Data.Commerce.self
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
            .field("searchProductsByProperty", SearchProductsByProperty?.self, arguments: [
              "offset": .variable("offset"),
              "limit": .variable("limit"),
              "search": .variable("search")
            ]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSearchProductsByPropertyQuery.Data.Commerce.Product.self
          ] }

          public var searchProductsByProperty: SearchProductsByProperty? { __data["searchProductsByProperty"] }

          public init(
            searchProductsByProperty: SearchProductsByProperty? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceProductQuery.typename,
              "searchProductsByProperty": searchProductsByProperty._fieldData,
            ])
          }

          /// Commerce.Product.SearchProductsByProperty
          ///
          /// Parent Type: `ProductSearchByPropertyResponse`
          public struct SearchProductsByProperty: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.ProductSearchByPropertyResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsProductSearchByPropertyConnection.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaSearchProductsByPropertyQuery.Data.Commerce.Product.SearchProductsByProperty.self
            ] }

            public var asProductSearchByPropertyConnection: AsProductSearchByPropertyConnection? { _asInlineFragment() }
            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Commerce.Product.SearchProductsByProperty.AsProductSearchByPropertyConnection
            ///
            /// Parent Type: `ProductSearchByPropertyConnection`
            public struct AsProductSearchByPropertyConnection: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaSearchProductsByPropertyQuery.Data.Commerce.Product.SearchProductsByProperty
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductSearchByPropertyConnection }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaProductSearchByPropertyConnectionFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaSearchProductsByPropertyQuery.Data.Commerce.Product.SearchProductsByProperty.self,
                IOSChinaSearchProductsByPropertyQuery.Data.Commerce.Product.SearchProductsByProperty.AsProductSearchByPropertyConnection.self,
                IOSChinaProductSearchByPropertyConnectionFragment.self
              ] }

              /// Total number of products found
              public var total: Int { __data["total"] }
              /// Pagination information
              public var edges: [Edge?] { __data["edges"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaProductSearchByPropertyConnectionFragment: IOSChinaProductSearchByPropertyConnectionFragment { _toFragment() }
              }

              public init(
                total: Int,
                edges: [Edge?]
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.ProductSearchByPropertyConnection.typename,
                  "total": total,
                  "edges": edges._fieldData,
                ])
              }

              public typealias Edge = IOSChinaProductSearchByPropertyConnectionFragment.Edge
            }

            /// Commerce.Product.SearchProductsByProperty.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaSearchProductsByPropertyQuery.Data.Commerce.Product.SearchProductsByProperty
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaDttResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaSearchProductsByPropertyQuery.Data.Commerce.Product.SearchProductsByProperty.self,
                IOSChinaSearchProductsByPropertyQuery.Data.Commerce.Product.SearchProductsByProperty.AsResponseStatus.self,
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
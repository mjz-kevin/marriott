// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaLowestAvailableRateByPropertyIdsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaLowestAvailableRateByPropertyIdsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaLowestAvailableRateByPropertyIdsQuery($search: SearchLowestAvailableRatesByPropertyIdsInput!, $limit: Int, $sort: SearchLowestAvailableRatesSort, $offset: Int) { search { __typename lowestAvailableRates { __typename searchByPropertyIds( search: $search limit: $limit sort: $sort offset: $offset ) { __typename ...iOSChinaSearchLowestAvailableRateConnectionFragment status { __typename ...iOSChinaShopResponseStatusFragment } } } } }"#,
        fragments: [IOSChinaSearchLowestAvailableRateConnectionFragment.self, IOSChinaSearchLowestAvailableRateFragment.self, IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.self, IOSChinaSearchRateMonetaryAmountFragment.self, IOSChinaShopResponseStatusFragment.self]
      ))

    public var search: SearchLowestAvailableRatesByPropertyIdsInput
    public var limit: GraphQLNullable<Int32>
    public var sort: GraphQLNullable<SearchLowestAvailableRatesSort>
    public var offset: GraphQLNullable<Int32>

    public init(
      search: SearchLowestAvailableRatesByPropertyIdsInput,
      limit: GraphQLNullable<Int32>,
      sort: GraphQLNullable<SearchLowestAvailableRatesSort>,
      offset: GraphQLNullable<Int32>
    ) {
      self.search = search
      self.limit = limit
      self.sort = sort
      self.offset = offset
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "search": search,
      "limit": limit,
      "sort": sort,
      "offset": offset
    ] }

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("search", Search?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaLowestAvailableRateByPropertyIdsQuery.Data.self
      ] }

      /// Search related queries grouped under search namespace for mgp
      public var search: Search? { __data["search"] }

      /// Search
      ///
      /// Parent Type: `SearchQuery`
      public struct Search: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchQuery }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("lowestAvailableRates", LowestAvailableRates?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaLowestAvailableRateByPropertyIdsQuery.Data.Search.self
        ] }

        /// Search Lowest available rates
        public var lowestAvailableRates: LowestAvailableRates? { __data["lowestAvailableRates"] }

        /// Search.LowestAvailableRates
        ///
        /// Parent Type: `SearchLowestAvailableRatesQuery`
        public struct LowestAvailableRates: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRatesQuery }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("searchByPropertyIds", SearchByPropertyIds?.self, arguments: [
              "search": .variable("search"),
              "limit": .variable("limit"),
              "sort": .variable("sort"),
              "offset": .variable("offset")
            ]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaLowestAvailableRateByPropertyIdsQuery.Data.Search.LowestAvailableRates.self
          ] }

          /// Search lowest available rates by a property Ids
          public var searchByPropertyIds: SearchByPropertyIds? { __data["searchByPropertyIds"] }

          /// Search.LowestAvailableRates.SearchByPropertyIds
          ///
          /// Parent Type: `SearchLowestAvailableRatesByPropertyIdsConnection`
          public struct SearchByPropertyIds: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRatesByPropertyIdsConnection }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("status", [Status?]?.self),
              .fragment(IOSChinaSearchLowestAvailableRateConnectionFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaLowestAvailableRateByPropertyIdsQuery.Data.Search.LowestAvailableRates.SearchByPropertyIds.self,
              IOSChinaSearchLowestAvailableRateConnectionFragment.self
            ] }

            /// Error or success status
            public var status: [Status?]? { __data["status"] }
            /// Total number of properties found
            public var total: Int? { __data["total"] }
            /// The list of lowest available rates wrapped by an edge
            public var edges: [Edge?] { __data["edges"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaSearchLowestAvailableRateConnectionFragment: IOSChinaSearchLowestAvailableRateConnectionFragment { _toFragment() }
            }

            /// Search.LowestAvailableRates.SearchByPropertyIds.Status
            ///
            /// Parent Type: `SearchLowestAvailableRatesByPropertyIdsStatus`
            public struct Status: UXLCommonGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Unions.SearchLowestAvailableRatesByPropertyIdsStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsResponseStatus.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaLowestAvailableRateByPropertyIdsQuery.Data.Search.LowestAvailableRates.SearchByPropertyIds.Status.self
              ] }

              public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

              /// Search.LowestAvailableRates.SearchByPropertyIds.Status.AsResponseStatus
              ///
              /// Parent Type: `ResponseStatus`
              public struct AsResponseStatus: UXLCommonGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaLowestAvailableRateByPropertyIdsQuery.Data.Search.LowestAvailableRates.SearchByPropertyIds.Status
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.ResponseStatus }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaShopResponseStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaLowestAvailableRateByPropertyIdsQuery.Data.Search.LowestAvailableRates.SearchByPropertyIds.Status.self,
                  IOSChinaLowestAvailableRateByPropertyIdsQuery.Data.Search.LowestAvailableRates.SearchByPropertyIds.Status.AsResponseStatus.self,
                  IOSChinaShopResponseStatusFragment.self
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

                  public var iOSChinaShopResponseStatusFragment: IOSChinaShopResponseStatusFragment { _toFragment() }
                }

                public typealias Error_SelectionSet = IOSChinaShopResponseStatusFragment.Error_SelectionSet

                public typealias Warning = IOSChinaShopResponseStatusFragment.Warning
              }
            }

            public typealias Edge = IOSChinaSearchLowestAvailableRateConnectionFragment.Edge
          }
        }
      }
    }
  }

}
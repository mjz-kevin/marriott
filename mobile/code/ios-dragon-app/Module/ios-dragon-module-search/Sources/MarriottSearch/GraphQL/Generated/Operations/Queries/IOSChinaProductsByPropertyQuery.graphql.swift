// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  struct IOSChinaProductsByPropertyQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaProductsByPropertyQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaProductsByPropertyQuery($search: CalendarSearchByPropertyInput!) { search { __typename calendarSearchByProperty(search: $search) { __typename edges { __typename node { __typename startDate endDate rateModes { __typename lowestAverageRate { __typename amount { __typename ...iOSChinaSearchRateMonetaryAmountFragment } } totalRate { __typename amount { __typename ...iOSChinaSearchRateMonetaryAmountFragment } } pointsPerQuantity { __typename points } sourceOfRate } } } total status { __typename ...iOSChinaShopResponseStatusFragment } } } }"#,
        fragments: [IOSChinaSearchRateMonetaryAmountFragment.self, IOSChinaShopResponseStatusFragment.self]
      ))

    public var search: CalendarSearchByPropertyInput

    public init(search: CalendarSearchByPropertyInput) {
      self.search = search
    }

    @_spi(Unsafe) public var __variables: Variables? { ["search": search] }

    public struct Data: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("search", Search?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaProductsByPropertyQuery.Data.self
      ] }

      /// Search related queries grouped under search namespace for mgp
      public var search: Search? { __data["search"] }

      public init(
        search: Search? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.Query.typename,
          "search": search._fieldData,
        ])
      }

      /// Search
      ///
      /// Parent Type: `SearchQuery`
      public struct Search: ShopUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.SearchQuery }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("calendarSearchByProperty", CalendarSearchByProperty?.self, arguments: ["search": .variable("search")]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaProductsByPropertyQuery.Data.Search.self
        ] }

        /// Calendar Search - Returns Lowest Available Rate amount for a Stay pattern at a specific hotel, for each Arrival Date, across a specified range of Arrival Dates
        public var calendarSearchByProperty: CalendarSearchByProperty? { __data["calendarSearchByProperty"] }

        public init(
          calendarSearchByProperty: CalendarSearchByProperty? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": ShopUXLGraph.Objects.SearchQuery.typename,
            "calendarSearchByProperty": calendarSearchByProperty._fieldData,
          ])
        }

        /// Search.CalendarSearchByProperty
        ///
        /// Parent Type: `CalendarSearchByPropertyConnection`
        public struct CalendarSearchByProperty: ShopUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.CalendarSearchByPropertyConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("edges", [Edge?].self),
            .field("total", Int.self),
            .field("status", [Status?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.self
          ] }

          /// List of Lowest Available Rate amounts for a Stay pattern at a specific hotel, for each Arrival Date
          public var edges: [Edge?] { __data["edges"] }
          /// Total number of products found
          public var total: Int { __data["total"] }
          /// Error or success status
          public var status: [Status?]? { __data["status"] }

          public init(
            edges: [Edge?],
            total: Int,
            status: [Status?]? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": ShopUXLGraph.Objects.CalendarSearchByPropertyConnection.typename,
              "edges": edges._fieldData,
              "total": total,
              "status": status._fieldData,
            ])
          }

          /// Search.CalendarSearchByProperty.Edge
          ///
          /// Parent Type: `CalendarSearchByPropertyEdge`
          public struct Edge: ShopUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.CalendarSearchByPropertyEdge }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("node", Node?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Edge.self
            ] }

            public var node: Node? { __data["node"] }

            public init(
              node: Node? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": ShopUXLGraph.Objects.CalendarSearchByPropertyEdge.typename,
                "node": node._fieldData,
              ])
            }

            /// Search.CalendarSearchByProperty.Edge.Node
            ///
            /// Parent Type: `CalendarProduct`
            public struct Node: ShopUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.CalendarProduct }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("startDate", ShopUXLGraph.Date?.self),
                .field("endDate", ShopUXLGraph.Date?.self),
                .field("rateModes", RateModes?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Edge.Node.self
              ] }

              /// Start date of stay
              public var startDate: ShopUXLGraph.Date? { __data["startDate"] }
              /// End date of stay
              public var endDate: ShopUXLGraph.Date? { __data["endDate"] }
              /// Rate Amounts By Mode
              public var rateModes: RateModes? { __data["rateModes"] }

              public init(
                startDate: ShopUXLGraph.Date? = nil,
                endDate: ShopUXLGraph.Date? = nil,
                rateModes: RateModes? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": ShopUXLGraph.Objects.CalendarProduct.typename,
                  "startDate": startDate,
                  "endDate": endDate,
                  "rateModes": rateModes._fieldData,
                ])
              }

              /// Search.CalendarSearchByProperty.Edge.Node.RateModes
              ///
              /// Parent Type: `CalendarSearchByPropertyRateModes`
              public struct RateModes: ShopUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.CalendarSearchByPropertyRateModes }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("lowestAverageRate", LowestAverageRate?.self),
                  .field("totalRate", TotalRate?.self),
                  .field("pointsPerQuantity", PointsPerQuantity?.self),
                  .field("sourceOfRate", GraphQLEnum<ShopUXLGraph.CalenderSearchProductRateSource>?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Edge.Node.RateModes.self
                ] }

                /// Average Nightly Rate Per Unit
                public var lowestAverageRate: LowestAverageRate? { __data["lowestAverageRate"] }
                /// Total Rate
                public var totalRate: TotalRate? { __data["totalRate"] }
                /// Points Per Quantity
                public var pointsPerQuantity: PointsPerQuantity? { __data["pointsPerQuantity"] }
                /// Indicates whether the rate is from MARSHA, DSP or ACRS
                public var sourceOfRate: GraphQLEnum<ShopUXLGraph.CalenderSearchProductRateSource>? { __data["sourceOfRate"] }

                public init(
                  lowestAverageRate: LowestAverageRate? = nil,
                  totalRate: TotalRate? = nil,
                  pointsPerQuantity: PointsPerQuantity? = nil,
                  sourceOfRate: GraphQLEnum<ShopUXLGraph.CalenderSearchProductRateSource>? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": ShopUXLGraph.Objects.CalendarSearchByPropertyRateModes.typename,
                    "lowestAverageRate": lowestAverageRate._fieldData,
                    "totalRate": totalRate._fieldData,
                    "pointsPerQuantity": pointsPerQuantity._fieldData,
                    "sourceOfRate": sourceOfRate,
                  ])
                }

                /// Search.CalendarSearchByProperty.Edge.Node.RateModes.LowestAverageRate
                ///
                /// Parent Type: `CalendarSearchByPropertyRateAmountCash`
                public struct LowestAverageRate: ShopUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.CalendarSearchByPropertyRateAmountCash }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("amount", Amount?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Edge.Node.RateModes.LowestAverageRate.self
                  ] }

                  /// Specific value amounts for this rate
                  public var amount: Amount? { __data["amount"] }

                  public init(
                    amount: Amount? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": ShopUXLGraph.Objects.CalendarSearchByPropertyRateAmountCash.typename,
                      "amount": amount._fieldData,
                    ])
                  }

                  /// Search.CalendarSearchByProperty.Edge.Node.RateModes.LowestAverageRate.Amount
                  ///
                  /// Parent Type: `MonetaryAmount`
                  public struct Amount: ShopUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.MonetaryAmount }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaSearchRateMonetaryAmountFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Edge.Node.RateModes.LowestAverageRate.Amount.self,
                      IOSChinaSearchRateMonetaryAmountFragment.self
                    ] }

                    /// Big Value
                    public var amount: ShopUXLGraph.BigInt? { __data["amount"] }
                    /// Currency for the value
                    public var currency: String { __data["currency"] }
                    /// Number of decimal points to apply to the value
                    public var decimalPoint: Int? { __data["decimalPoint"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaSearchRateMonetaryAmountFragment: IOSChinaSearchRateMonetaryAmountFragment { _toFragment() }
                    }

                    public init(
                      amount: ShopUXLGraph.BigInt? = nil,
                      currency: String,
                      decimalPoint: Int? = nil
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": ShopUXLGraph.Objects.MonetaryAmount.typename,
                        "amount": amount,
                        "currency": currency,
                        "decimalPoint": decimalPoint,
                      ])
                    }
                  }
                }

                /// Search.CalendarSearchByProperty.Edge.Node.RateModes.TotalRate
                ///
                /// Parent Type: `CalendarSearchByPropertyRateAmountCash`
                public struct TotalRate: ShopUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.CalendarSearchByPropertyRateAmountCash }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("amount", Amount?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Edge.Node.RateModes.TotalRate.self
                  ] }

                  /// Specific value amounts for this rate
                  public var amount: Amount? { __data["amount"] }

                  public init(
                    amount: Amount? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": ShopUXLGraph.Objects.CalendarSearchByPropertyRateAmountCash.typename,
                      "amount": amount._fieldData,
                    ])
                  }

                  /// Search.CalendarSearchByProperty.Edge.Node.RateModes.TotalRate.Amount
                  ///
                  /// Parent Type: `MonetaryAmount`
                  public struct Amount: ShopUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.MonetaryAmount }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaSearchRateMonetaryAmountFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Edge.Node.RateModes.TotalRate.Amount.self,
                      IOSChinaSearchRateMonetaryAmountFragment.self
                    ] }

                    /// Big Value
                    public var amount: ShopUXLGraph.BigInt? { __data["amount"] }
                    /// Currency for the value
                    public var currency: String { __data["currency"] }
                    /// Number of decimal points to apply to the value
                    public var decimalPoint: Int? { __data["decimalPoint"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaSearchRateMonetaryAmountFragment: IOSChinaSearchRateMonetaryAmountFragment { _toFragment() }
                    }

                    public init(
                      amount: ShopUXLGraph.BigInt? = nil,
                      currency: String,
                      decimalPoint: Int? = nil
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": ShopUXLGraph.Objects.MonetaryAmount.typename,
                        "amount": amount,
                        "currency": currency,
                        "decimalPoint": decimalPoint,
                      ])
                    }
                  }
                }

                /// Search.CalendarSearchByProperty.Edge.Node.RateModes.PointsPerQuantity
                ///
                /// Parent Type: `CalendarSearchByPropertyRateAmountPoints`
                public struct PointsPerQuantity: ShopUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.CalendarSearchByPropertyRateAmountPoints }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("points", Int?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Edge.Node.RateModes.PointsPerQuantity.self
                  ] }

                  /// Returns the point cost for the given offer
                  public var points: Int? { __data["points"] }

                  public init(
                    points: Int? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": ShopUXLGraph.Objects.CalendarSearchByPropertyRateAmountPoints.typename,
                      "points": points,
                    ])
                  }
                }
              }
            }
          }

          /// Search.CalendarSearchByProperty.Status
          ///
          /// Parent Type: `CalendarSearchByPropertyResponseStatus`
          public struct Status: ShopUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Unions.CalendarSearchByPropertyResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Status.self
            ] }

            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Search.CalendarSearchByProperty.Status.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: ShopUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Status
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaShopResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Status.self,
                IOSChinaProductsByPropertyQuery.Data.Search.CalendarSearchByProperty.Status.AsResponseStatus.self,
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

              public typealias Error_SelectionSet = IOSChinaShopResponseStatusFragment.Error_SelectionSet

              public typealias Warning = IOSChinaShopResponseStatusFragment.Warning
            }
          }
        }
      }
    }
  }

}
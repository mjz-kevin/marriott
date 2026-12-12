// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsUpsellsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaTripsUpsellsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaTripsUpsellsQuery($orderId: ID!, $itemId: ID!, $membersOnly: Boolean, $sort: OrderLineItemUpsellSort, $limit: Int, $offset: Int) { orderLineItem(orderId: $orderId, itemId: $itemId) { __typename id upsellConnection( membersOnly: $membersOnly sort: $sort limit: $limit offset: $offset ) { __typename ...iOSChinaTripsOrderItemUpsellConnectionFragment } } }"#,
        fragments: [IOSChinaTripsImageRenditionFragment.self, IOSChinaTripsLookupFragment.self, IOSChinaTripsMonetaryAmountFragment.self, IOSChinaTripsMonetaryAmountValuesFragment.self, IOSChinaTripsOrderItemUpsellConnectionFragment.self, IOSChinaTripsOrderLineItemUpsellFragment.self, IOSChinaTripsPageInfoFragment.self, IOSChinaTripsProductImageFragment.self, IOSChinaTripsRateAmountFragment.self]
      ))

    public var orderId: ID
    public var itemId: ID
    public var membersOnly: GraphQLNullable<Bool>
    public var sort: GraphQLNullable<OrderLineItemUpsellSort>
    public var limit: GraphQLNullable<Int32>
    public var offset: GraphQLNullable<Int32>

    public init(
      orderId: ID,
      itemId: ID,
      membersOnly: GraphQLNullable<Bool>,
      sort: GraphQLNullable<OrderLineItemUpsellSort>,
      limit: GraphQLNullable<Int32>,
      offset: GraphQLNullable<Int32>
    ) {
      self.orderId = orderId
      self.itemId = itemId
      self.membersOnly = membersOnly
      self.sort = sort
      self.limit = limit
      self.offset = offset
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "orderId": orderId,
      "itemId": itemId,
      "membersOnly": membersOnly,
      "sort": sort,
      "limit": limit,
      "offset": offset
    ] }

    public struct Data: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("orderLineItem", OrderLineItem?.self, arguments: [
          "orderId": .variable("orderId"),
          "itemId": .variable("itemId")
        ]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsUpsellsQuery.Data.self
      ] }

      public var orderLineItem: OrderLineItem? { __data["orderLineItem"] }

      /// OrderLineItem
      ///
      /// Parent Type: `OrderLineItem`
      public struct OrderLineItem: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.OrderLineItem }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("id", TripsUXLGraph.ID.self),
          .field("upsellConnection", UpsellConnection?.self, arguments: [
            "membersOnly": .variable("membersOnly"),
            "sort": .variable("sort"),
            "limit": .variable("limit"),
            "offset": .variable("offset")
          ]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsUpsellsQuery.Data.OrderLineItem.self
        ] }

        /// Item Id
        public var id: TripsUXLGraph.ID { __data["id"] }
        /// Returns products that are upsells to the trip item's held product. membersOnly maps from upsells.basic-information
        public var upsellConnection: UpsellConnection? { __data["upsellConnection"] }

        /// OrderLineItem.UpsellConnection
        ///
        /// Parent Type: `OrderLineItemUpsellConnection`
        public struct UpsellConnection: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.OrderLineItemUpsellConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaTripsOrderItemUpsellConnectionFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsUpsellsQuery.Data.OrderLineItem.UpsellConnection.self,
            IOSChinaTripsOrderItemUpsellConnectionFragment.self
          ] }

          /// Returns total number of product upsells available, after applying filters (if any), not directly mapped to API total
          public var total: Int { __data["total"] }
          /// Pagination information
          public var pageInfo: PageInfo? { __data["pageInfo"] }
          public var edges: [Edge?] { __data["edges"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsOrderItemUpsellConnectionFragment: IOSChinaTripsOrderItemUpsellConnectionFragment { _toFragment() }
          }

          public typealias PageInfo = IOSChinaTripsOrderItemUpsellConnectionFragment.PageInfo

          public typealias Edge = IOSChinaTripsOrderItemUpsellConnectionFragment.Edge
        }
      }
    }
  }

}
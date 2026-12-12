// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsOrderItemUpsellConnectionFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsOrderItemUpsellConnectionFragment on OrderLineItemUpsellConnection { __typename total pageInfo { __typename ...iOSChinaTripsPageInfoFragment } edges { __typename node { __typename ...iOSChinaTripsOrderLineItemUpsellFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.OrderLineItemUpsellConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("total", Int.self),
      .field("pageInfo", PageInfo?.self),
      .field("edges", [Edge?].self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsOrderItemUpsellConnectionFragment.self
    ] }

    /// Returns total number of product upsells available, after applying filters (if any), not directly mapped to API total
    public var total: Int { __data["total"] }
    /// Pagination information
    public var pageInfo: PageInfo? { __data["pageInfo"] }
    public var edges: [Edge?] { __data["edges"] }

    /// PageInfo
    ///
    /// Parent Type: `PageInfo`
    public struct PageInfo: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PageInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsPageInfoFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsOrderItemUpsellConnectionFragment.PageInfo.self,
        IOSChinaTripsPageInfoFragment.self
      ] }

      /// When paginating, the current offset for the request.
      public var currentOffset: Int? { __data["currentOffset"] }
      /// When paginating forwards, are there more items?
      public var hasNextPage: Bool? { __data["hasNextPage"] }
      /// When paginating backwards, are there more items?
      public var hasPreviousPage: Bool? { __data["hasPreviousPage"] }
      /// When paginating forwards, the offset to continue.
      public var nextOffset: Int? { __data["nextOffset"] }
      /// When paginating backwards, the offset to continue.
      public var previousOffset: Int? { __data["previousOffset"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsPageInfoFragment: IOSChinaTripsPageInfoFragment { _toFragment() }
      }
    }

    /// Edge
    ///
    /// Parent Type: `OrderLineItemUpsellEdge`
    public struct Edge: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.OrderLineItemUpsellEdge }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("node", Node?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsOrderItemUpsellConnectionFragment.Edge.self
      ] }

      /// Order line item upsell
      public var node: Node? { __data["node"] }

      /// Edge.Node
      ///
      /// Parent Type: `OrderLineItemUpsell`
      public struct Node: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.OrderLineItemUpsell }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsOrderLineItemUpsellFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsOrderItemUpsellConnectionFragment.Edge.Node.self,
          IOSChinaTripsOrderLineItemUpsellFragment.self
        ] }

        /// Associated product id
        public var productId: TripsUXLGraph.ID? { __data["productId"] }
        /// Upsell basic information - comes from the underlying product
        public var basicInformation: BasicInformation? { __data["basicInformation"] }
        /// Upsell rate details - comes from the underlying product
        public var rates: Rates? { __data["rates"] }
        public var roomType: RoomType? { __data["roomType"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsOrderLineItemUpsellFragment: IOSChinaTripsOrderLineItemUpsellFragment { _toFragment() }
        }

        public typealias BasicInformation = IOSChinaTripsOrderLineItemUpsellFragment.BasicInformation

        public typealias Rates = IOSChinaTripsOrderLineItemUpsellFragment.Rates

        public typealias RoomType = IOSChinaTripsOrderLineItemUpsellFragment.RoomType
      }
    }
  }

}
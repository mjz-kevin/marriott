// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaSearchLowestAvailableRateConnectionFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaSearchLowestAvailableRateConnectionFragment on SearchLowestAvailableRatesConnection { __typename total edges { __typename node { __typename property { __typename id } distance rates { __typename ...iOSChinaSearchLowestAvailableRateFragment } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.SearchLowestAvailableRatesConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("total", Int?.self),
      .field("edges", [Edge?].self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaSearchLowestAvailableRateConnectionFragment.self
    ] }

    /// Total number of properties found
    public var total: Int? { __data["total"] }
    /// The list of lowest available rates wrapped by an edge
    public var edges: [Edge?] { __data["edges"] }

    /// Edge
    ///
    /// Parent Type: `SearchLowestAvailableRatesSearchEdge`
    public struct Edge: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRatesSearchEdge }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("node", Node?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchLowestAvailableRateConnectionFragment.Edge.self
      ] }

      /// Property's lowest available rates
      public var node: Node? { __data["node"] }

      /// Edge.Node
      ///
      /// Parent Type: `SearchLowestAvailableRates`
      public struct Node: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRates }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("property", Property?.self),
          .field("distance", Double?.self),
          .field("rates", [Rate?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaSearchLowestAvailableRateConnectionFragment.Edge.Node.self
        ] }

        /// Property details for these rates
        public var property: Property? { __data["property"] }
        /// Distance of property from requested search point
        public var distance: Double? { __data["distance"] }
        /// Lowest available rates for this property
        public var rates: [Rate?]? { __data["rates"] }

        /// Edge.Node.Property
        ///
        /// Parent Type: `Property`
        public struct Property: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("id", UXLCommonGraph.ID.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSearchLowestAvailableRateConnectionFragment.Edge.Node.Property.self
          ] }

          /// Unique property code
          public var id: UXLCommonGraph.ID { __data["id"] }
        }

        /// Edge.Node.Rate
        ///
        /// Parent Type: `SearchLowestAvailableRate`
        public struct Rate: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRate }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaSearchLowestAvailableRateFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSearchLowestAvailableRateConnectionFragment.Edge.Node.Rate.self,
            IOSChinaSearchLowestAvailableRateFragment.self
          ] }

          /// Start date
          public var startDate: UXLCommonGraph.Date? { __data["startDate"] }
          /// End date
          public var endDate: UXLCommonGraph.Date? { __data["endDate"] }
          /// Length of stay
          public var lengthOfStay: Int? { __data["lengthOfStay"] }
          /// Rate category
          public var rateCategory: RateCategory? { __data["rateCategory"] }
          /// Rate Modes
          public var rateModes: RateModes? { __data["rateModes"] }
          /// Status
          public var status: Status? { __data["status"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaSearchLowestAvailableRateFragment: IOSChinaSearchLowestAvailableRateFragment { _toFragment() }
          }

          public typealias RateCategory = IOSChinaSearchLowestAvailableRateFragment.RateCategory

          public typealias RateModes = IOSChinaSearchLowestAvailableRateFragment.RateModes

          public typealias Status = IOSChinaSearchLowestAvailableRateFragment.Status
        }
      }
    }
  }

}
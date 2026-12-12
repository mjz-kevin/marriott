// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsLoyaltyInformationFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsLoyaltyInformationFragment on LoyaltyInformation { __typename accountActivity(sort: $sort, numberOfMonths: $numberOfMonths) { __typename edges { __typename node { __typename ... on LoyaltyAccountActivity { ...iOSChinaTripsAccountActivityFragment } } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.LoyaltyInformation }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("accountActivity", AccountActivity?.self, arguments: [
        "sort": .variable("sort"),
        "numberOfMonths": .variable("numberOfMonths")
      ]),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsLoyaltyInformationFragment.self
    ] }

    /// Account Activity details
    public var accountActivity: AccountActivity? { __data["accountActivity"] }

    /// AccountActivity
    ///
    /// Parent Type: `LoyaltyAccountActivityConnection`
    public struct AccountActivity: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.LoyaltyAccountActivityConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("edges", [Edge?].self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsLoyaltyInformationFragment.AccountActivity.self
      ] }

      /// array of details, consists of  nodes
      public var edges: [Edge?] { __data["edges"] }

      /// AccountActivity.Edge
      ///
      /// Parent Type: `LoyaltyAccountActivityEdge`
      public struct Edge: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.LoyaltyAccountActivityEdge }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("node", Node?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsLoyaltyInformationFragment.AccountActivity.Edge.self
        ] }

        public var node: Node? { __data["node"] }

        /// AccountActivity.Edge.Node
        ///
        /// Parent Type: `LoyaltyAccountActivityInterface`
        public struct Node: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Interfaces.LoyaltyAccountActivityInterface }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsLoyaltyAccountActivity.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsLoyaltyInformationFragment.AccountActivity.Edge.Node.self
          ] }

          public var asLoyaltyAccountActivity: AsLoyaltyAccountActivity? { _asInlineFragment() }

          /// AccountActivity.Edge.Node.AsLoyaltyAccountActivity
          ///
          /// Parent Type: `LoyaltyAccountActivity`
          public struct AsLoyaltyAccountActivity: TripsUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaTripsLoyaltyInformationFragment.AccountActivity.Edge.Node
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.LoyaltyAccountActivity }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaTripsAccountActivityFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsLoyaltyInformationFragment.AccountActivity.Edge.Node.self,
              IOSChinaTripsLoyaltyInformationFragment.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.self,
              IOSChinaTripsAccountActivityFragment.self
            ] }

            /// start date of the activity
            public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
            /// end date of the activity
            public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
            /// list of properties
            public var properties: [Property?]? { __data["properties"] }
            /// consumer-account-activity-types
            public var type: Type_SelectionSet? { __data["type"] }
            /// total earning
            public var totalEarning: Double? { __data["totalEarning"] }
            /// base earning 
            public var baseEarning: Double? { __data["baseEarning"] }
            /// eliter Earning
            public var eliteEarning: Double? { __data["eliteEarning"] }
            /// extra earning
            public var extraEarning: Double? { __data["extraEarning"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaTripsAccountActivityFragment: IOSChinaTripsAccountActivityFragment { _toFragment() }
            }

            public typealias Property = IOSChinaTripsAccountActivityFragment.Property

            public typealias Type_SelectionSet = IOSChinaTripsAccountActivityFragment.Type_SelectionSet
          }
        }
      }
    }
  }

}
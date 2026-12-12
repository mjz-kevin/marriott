// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsAccountActivityFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsAccountActivityFragment on LoyaltyAccountActivity { __typename startDate endDate properties { __typename id } type { __typename code } totalEarning baseEarning eliteEarning extraEarning }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.LoyaltyAccountActivity }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("startDate", TripsUXLGraph.Date?.self),
      .field("endDate", TripsUXLGraph.Date?.self),
      .field("properties", [Property?]?.self),
      .field("type", Type_SelectionSet?.self),
      .field("totalEarning", Double?.self),
      .field("baseEarning", Double?.self),
      .field("eliteEarning", Double?.self),
      .field("extraEarning", Double?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// Property
    ///
    /// Parent Type: `Property`
    public struct Property: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Interfaces.Property }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", TripsUXLGraph.ID.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsAccountActivityFragment.Property.self
      ] }

      /// Unique property code
      public var id: TripsUXLGraph.ID { __data["id"] }
    }

    /// Type_SelectionSet
    ///
    /// Parent Type: `Lookup`
    public struct Type_SelectionSet: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsAccountActivityFragment.Type_SelectionSet.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
    }
  }

}
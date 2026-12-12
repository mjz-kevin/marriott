// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsHouseKeepingFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsHouseKeepingFragment on HotelOpsHouseKeeping { __typename optionSelected serviceLevel frequency source isModifiable plan }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsHouseKeeping }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("optionSelected", GraphQLEnum<TripsUXLGraph.HotelOpsHouseKeepingOption>?.self),
      .field("serviceLevel", GraphQLEnum<TripsUXLGraph.HotelOpsHouseKeepingService>?.self),
      .field("frequency", String?.self),
      .field("source", String?.self),
      .field("isModifiable", Bool?.self),
      .field("plan", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsHouseKeepingFragment.self
    ] }

    /// Code representing the selected option (e.g., HA, HD)
    public var optionSelected: GraphQLEnum<TripsUXLGraph.HotelOpsHouseKeepingOption>? { __data["optionSelected"] }
    /// Details of the housekeeping service level
    public var serviceLevel: GraphQLEnum<TripsUXLGraph.HotelOpsHouseKeepingService>? { __data["serviceLevel"] }
    /// Frequency of housekeeping service (e.g., Daily, Every Other Day)
    public var frequency: String? { __data["frequency"] }
    /// Source of the housekeeping option
    public var source: String? { __data["source"] }
    /// Indicates if the housekeeping option can be modified by the user
    public var isModifiable: Bool? { __data["isModifiable"] }
    /// Plan for housekeeping services (e.g., PLAN_A, PLAN_B)
    public var plan: String? { __data["plan"] }
  }

}
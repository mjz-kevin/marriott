// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayHousekeepingFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayHousekeepingFragment on HotelOpsStay { __typename houseKeeping { __typename ...iOSChinaTripsHotelOpsHouseKeepingFragment } eligibilityInfo { __typename isHouseKeepingServiceOffered } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("houseKeeping", HouseKeeping?.self),
      .field("eligibilityInfo", EligibilityInfo?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayHousekeepingFragment.self
    ] }

    /// House keeping service selected by the guest
    public var houseKeeping: HouseKeeping? { __data["houseKeeping"] }
    /// Guest eligibility information for the stay
    public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

    /// HouseKeeping
    ///
    /// Parent Type: `HotelOpsHouseKeeping`
    public struct HouseKeeping: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsHouseKeeping }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsHouseKeepingFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayHousekeepingFragment.HouseKeeping.self,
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

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsHouseKeepingFragment: IOSChinaTripsHotelOpsHouseKeepingFragment { _toFragment() }
      }
    }

    /// EligibilityInfo
    ///
    /// Parent Type: `HotelOpsEligibilityInfo`
    public struct EligibilityInfo: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsEligibilityInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("isHouseKeepingServiceOffered", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayHousekeepingFragment.EligibilityInfo.self
      ] }

      /// Indicator of whether the property offers housekeeping services for guests during their stay.
      public var isHouseKeepingServiceOffered: Bool? { __data["isHouseKeepingServiceOffered"] }
    }
  }

}
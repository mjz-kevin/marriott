// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment on HotelRoomTermsAndConditionsDeadline { __typename absoluteDateTime time }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("absoluteDateTime", TripsUXLGraph.DateTime?.self),
      .field("time", TripsUXLGraph.DateTime?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment.self
    ] }

    /// Exact time of the deadline in UTC
    public var absoluteDateTime: TripsUXLGraph.DateTime? { __data["absoluteDateTime"] }
    /// Time of the deadline in property timezone
    public var time: TripsUXLGraph.DateTime? { __data["time"] }
  }

}
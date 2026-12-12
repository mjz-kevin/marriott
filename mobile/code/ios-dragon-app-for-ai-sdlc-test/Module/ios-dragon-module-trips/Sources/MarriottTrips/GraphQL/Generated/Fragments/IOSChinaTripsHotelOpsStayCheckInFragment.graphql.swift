// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayCheckInFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayCheckInFragment on HotelOpsStay { __typename checkIn { __typename ...iOSChinaTripsHotelOpsCheckInFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("checkIn", CheckIn?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayCheckInFragment.self
    ] }

    /// CheckIn details for the current guest stay
    public var checkIn: CheckIn? { __data["checkIn"] }

    /// CheckIn
    ///
    /// Parent Type: `HotelOpsCheckIn`
    public struct CheckIn: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCheckIn }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsCheckInFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayCheckInFragment.CheckIn.self,
        IOSChinaTripsHotelOpsCheckInFragment.self
      ] }

      /// Guest estimated arrival date in the format of YYYY-MM-DD (example: 2024-01-27)
      public var estimatedArrivalDate: TripsUXLGraph.Date? { __data["estimatedArrivalDate"] }
      /// Guest estimated time of arrival in the format of HH:MM:SS (example: 12:01:30)
      public var estimatedArrivalTime: TripsUXLGraph.Time? { __data["estimatedArrivalTime"] }
      /// Indicator if guest has requested for late check out
      public var isLateCheckOutRequested: Bool? { __data["isLateCheckOutRequested"] }
      /// Guest provided time of check out in the format of HH:MM:SS (example: 12:01:30)
      public var lateCheckOutTime: TripsUXLGraph.Time? { __data["lateCheckOutTime"] }
      /// Indicator if late check out request is confirmed by the property
      public var isLateCheckOutConfirmed: Bool? { __data["isLateCheckOutConfirmed"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsCheckInFragment: IOSChinaTripsHotelOpsCheckInFragment { _toFragment() }
      }
    }
  }

}
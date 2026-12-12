// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayDigitalRoomFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayDigitalRoomFragment on HotelOpsStay { __typename digitalRooms { __typename ...iOSChinaTripsHotelOpsDigitalRoomFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("digitalRooms", [DigitalRoom?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayDigitalRoomFragment.self
    ] }

    /// Information about the rooms assigned to the guest for the stay
    public var digitalRooms: [DigitalRoom?]? { __data["digitalRooms"] }

    /// DigitalRoom
    ///
    /// Parent Type: `HotelOpsDigitalRoom`
    public struct DigitalRoom: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsDigitalRoom }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsDigitalRoomFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayDigitalRoomFragment.DigitalRoom.self,
        IOSChinaTripsHotelOpsDigitalRoomFragment.self
      ] }

      /// Directions to elevator from front entrance of the property
      public var directionsToElevatorsFromFrontEntrance: String? { __data["directionsToElevatorsFromFrontEntrance"] }
      /// Friendly room name for the room assigned
      public var friendlyRoom: String? { __data["friendlyRoom"] }
      /// Room number assigned for the stay
      public var roomNumber: String? { __data["roomNumber"] }
      /// Indicator to determine the room is assigned to primary guest
      public var isPrimary: Bool? { __data["isPrimary"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsDigitalRoomFragment: IOSChinaTripsHotelOpsDigitalRoomFragment { _toFragment() }
      }
    }
  }

}
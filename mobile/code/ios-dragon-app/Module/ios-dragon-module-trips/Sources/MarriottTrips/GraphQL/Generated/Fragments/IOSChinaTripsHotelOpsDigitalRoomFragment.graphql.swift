// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsDigitalRoomFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsDigitalRoomFragment on HotelOpsDigitalRoom { __typename directionsToElevatorsFromFrontEntrance friendlyRoom roomNumber isPrimary }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsDigitalRoom }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("directionsToElevatorsFromFrontEntrance", String?.self),
      .field("friendlyRoom", String?.self),
      .field("roomNumber", String?.self),
      .field("isPrimary", Bool?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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
  }

}
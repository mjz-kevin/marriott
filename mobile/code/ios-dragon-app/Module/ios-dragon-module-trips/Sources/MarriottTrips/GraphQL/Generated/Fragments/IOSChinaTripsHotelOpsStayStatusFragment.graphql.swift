// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayStatusFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayStatusFragment on HotelOpsStayStatus { __typename status skipTheDeskStatus reservationStatus hasGuestSkippedTheDesk }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStayStatus }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("status", GraphQLEnum<TripsUXLGraph.HotelOpsStayStatusType>?.self),
      .field("skipTheDeskStatus", GraphQLEnum<TripsUXLGraph.HotelOpsSkipTheDeskStatus>?.self),
      .field("reservationStatus", GraphQLEnum<TripsUXLGraph.HotelOpsStayReservationStatus>?.self),
      .field("hasGuestSkippedTheDesk", Bool?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayStatusFragment.self
    ] }

    /// Guest stay status
    public var status: GraphQLEnum<TripsUXLGraph.HotelOpsStayStatusType>? { __data["status"] }
    /// Guest stay status of desk process can be skipped
    public var skipTheDeskStatus: GraphQLEnum<TripsUXLGraph.HotelOpsSkipTheDeskStatus>? { __data["skipTheDeskStatus"] }
    /// Guest reservation status
    public var reservationStatus: GraphQLEnum<TripsUXLGraph.HotelOpsStayReservationStatus>? { __data["reservationStatus"] }
    /// Indicator if guest can skip the desk and proceed to the room directly
    public var hasGuestSkippedTheDesk: Bool? { __data["hasGuestSkippedTheDesk"] }
  }

}
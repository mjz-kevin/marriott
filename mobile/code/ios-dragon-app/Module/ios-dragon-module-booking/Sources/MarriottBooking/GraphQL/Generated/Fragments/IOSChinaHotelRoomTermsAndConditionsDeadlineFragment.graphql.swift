// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomTermsAndConditionsDeadlineFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomTermsAndConditionsDeadlineFragment on HotelRoomTermsAndConditionsDeadline { __typename absoluteDateTime time }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("absoluteDateTime", BookingUXLGraph.DateTime?.self),
      .field("time", BookingUXLGraph.DateTime?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomTermsAndConditionsDeadlineFragment.self
    ] }

    /// Exact time of the deadline in UTC
    public var absoluteDateTime: BookingUXLGraph.DateTime? { __data["absoluteDateTime"] }
    /// Time of the deadline in property timezone
    public var time: BookingUXLGraph.DateTime? { __data["time"] }

    public init(
      absoluteDateTime: BookingUXLGraph.DateTime? = nil,
      time: BookingUXLGraph.DateTime? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline.typename,
        "absoluteDateTime": absoluteDateTime,
        "time": time,
      ])
    }
  }

}
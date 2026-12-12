// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment on CommerceOrderProductHotelRoomBasicInformation { __typename name endDate description startDate roomsRequested isRedemption lengthOfStay longDescription sourceOfRate type }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomBasicInformation }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("name", String?.self),
      .field("endDate", TripsUXLGraph.Date?.self),
      .field("description", String?.self),
      .field("startDate", TripsUXLGraph.Date?.self),
      .field("roomsRequested", Int?.self),
      .field("isRedemption", Bool?.self),
      .field("lengthOfStay", Int?.self),
      .field("longDescription", String?.self),
      .field("sourceOfRate", GraphQLEnum<TripsUXLGraph.CommerceProductRateSource>?.self),
      .field("type", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment.self
    ] }

    /// Product name i.e. guest room
    public var name: String? { __data["name"] }
    /// Reservation end date in YYYY-MM-DD format
    public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
    /// Product description i.e. 1 queen
    public var description: String? { __data["description"] }
    /// Reservation start date in YYYY-MM-DD format
    public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
    /// Requested rooms
    public var roomsRequested: Int? { __data["roomsRequested"] }
    /// The product rate is a CRS redemption rate
    public var isRedemption: Bool? { __data["isRedemption"] }
    /// Number of nights in reservation
    public var lengthOfStay: Int? { __data["lengthOfStay"] }
    /// Name, description
    public var longDescription: String? { __data["longDescription"] }
    /// Indicates whether the rate is from MARSHA, DSP or ACRS
    public var sourceOfRate: GraphQLEnum<TripsUXLGraph.CommerceProductRateSource>? { __data["sourceOfRate"] }
    /// Inventory Type
    public var type: String? { __data["type"] }
  }

}
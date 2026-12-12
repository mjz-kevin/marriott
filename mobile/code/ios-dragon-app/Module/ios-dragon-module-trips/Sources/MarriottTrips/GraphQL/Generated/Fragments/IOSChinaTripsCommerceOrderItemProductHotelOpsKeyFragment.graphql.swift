// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment on CommerceOrderItemProductHotelOpsKey { __typename guestDeviceId arrivalDate confirmationNumber propertyCode source stayRequestedBy }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelOpsKey }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("guestDeviceId", String?.self),
      .field("arrivalDate", TripsUXLGraph.Date.self),
      .field("confirmationNumber", TripsUXLGraph.ID.self),
      .field("propertyCode", String.self),
      .field("source", GraphQLEnum<TripsUXLGraph.HotelOpsSourceChannel>.self),
      .field("stayRequestedBy", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment.self
    ] }

    /// Guest device id
    public var guestDeviceId: String? { __data["guestDeviceId"] }
    /// When the reservation begins
    public var arrivalDate: TripsUXLGraph.Date { __data["arrivalDate"] }
    /// Number used to look up a reservation
    public var confirmationNumber: TripsUXLGraph.ID { __data["confirmationNumber"] }
    /// Unique code assigned to the property
    public var propertyCode: String { __data["propertyCode"] }
    /// Source from where the information is provided
    public var source: GraphQLEnum<TripsUXLGraph.HotelOpsSourceChannel> { __data["source"] }
    /// Encoded/Encrypted token that represents a valid user. Will be sent to backend as x-requested-by header
    public var stayRequestedBy: String? { __data["stayRequestedBy"] }
  }

}
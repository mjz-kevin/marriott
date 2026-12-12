// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsCreateStayServiceRequestFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsCreateStayServiceRequestFragment on HotelOpsCreateStayServiceRequest { __typename items { __typename ...iOSChinaTripsHotelOpsStayServiceRequestItemFragment } status }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCreateStayServiceRequest }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("items", [Item?]?.self),
      .field("status", GraphQLEnum<TripsUXLGraph.HotelOpsServiceRequestStatusSummary>?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsCreateStayServiceRequestFragment.self
    ] }

    /// A list of the service request items that were added
    public var items: [Item?]? { __data["items"] }
    /// The overall status of the created service requests
    public var status: GraphQLEnum<TripsUXLGraph.HotelOpsServiceRequestStatusSummary>? { __data["status"] }

    /// Item
    ///
    /// Parent Type: `HotelOpsStayServiceRequestItem`
    public struct Item: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStayServiceRequestItem }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsStayServiceRequestItemFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsCreateStayServiceRequestFragment.Item.self,
        IOSChinaTripsHotelOpsStayServiceRequestItemFragment.self
      ] }

      /// The unique identifier for the service request created
      public var id: TripsUXLGraph.ID? { __data["id"] }
      /// The status messages associated with the service request
      public var status: [Status]? { __data["status"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsStayServiceRequestItemFragment: IOSChinaTripsHotelOpsStayServiceRequestItemFragment { _toFragment() }
      }

      public typealias Status = IOSChinaTripsHotelOpsStayServiceRequestItemFragment.Status
    }
  }

}
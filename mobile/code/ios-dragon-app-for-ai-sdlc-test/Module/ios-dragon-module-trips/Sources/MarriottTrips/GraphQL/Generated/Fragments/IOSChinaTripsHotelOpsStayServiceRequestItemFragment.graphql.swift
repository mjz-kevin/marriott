// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayServiceRequestItemFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayServiceRequestItemFragment on HotelOpsStayServiceRequestItem { __typename id status { __typename ...iOSChinaTripsResponseStatusFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStayServiceRequestItem }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID?.self),
      .field("status", [Status]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayServiceRequestItemFragment.self
    ] }

    /// The unique identifier for the service request created
    public var id: TripsUXLGraph.ID? { __data["id"] }
    /// The status messages associated with the service request
    public var status: [Status]? { __data["status"] }

    /// Status
    ///
    /// Parent Type: `ResponseStatus`
    public struct Status: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Interfaces.ResponseStatus }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsResponseStatusFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayServiceRequestItemFragment.Status.self,
        IOSChinaTripsResponseStatusFragment.self
      ] }

      /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
      public var code: String { __data["code"] }
      /// Errors from MGP domain services
      public var errors: [Error_SelectionSet]? { __data["errors"] }
      /// httpStatus code like 422
      public var httpStatus: Int? { __data["httpStatus"] }
      /// DTT warnings
      public var warnings: [Warning]? { __data["warnings"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsResponseStatusFragment: IOSChinaTripsResponseStatusFragment { _toFragment() }
      }

      public typealias Error_SelectionSet = IOSChinaTripsResponseStatusFragment.Error_SelectionSet

      public typealias Warning = IOSChinaTripsResponseStatusFragment.Warning
    }
  }

}
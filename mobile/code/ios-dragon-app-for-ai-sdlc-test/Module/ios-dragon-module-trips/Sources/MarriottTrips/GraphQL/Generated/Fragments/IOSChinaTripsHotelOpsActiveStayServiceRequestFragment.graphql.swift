// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsActiveStayServiceRequestFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsActiveStayServiceRequestFragment on HotelOpsActiveStayServiceRequest { __typename id issueDate dueDate quantity service { __typename id code description category { __typename code description } } status { __typename code description } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsActiveStayServiceRequest }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID?.self),
      .field("issueDate", TripsUXLGraph.Date?.self),
      .field("dueDate", TripsUXLGraph.DateTime?.self),
      .field("quantity", Int?.self),
      .field("service", Service?.self),
      .field("status", Status?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.self
    ] }

    /// Service request id
    public var id: TripsUXLGraph.ID? { __data["id"] }
    /// Service request created date in the format of YYYY-MM-DD (example: 2024-01-27)
    public var issueDate: TripsUXLGraph.Date? { __data["issueDate"] }
    /// Service request due date in the format of YYYY-MM-DD (example: 2024-01-27)
    public var dueDate: TripsUXLGraph.DateTime? { __data["dueDate"] }
    /// Number of items for the service requested
    public var quantity: Int? { __data["quantity"] }
    /// Details of the service
    public var service: Service? { __data["service"] }
    /// Status of the service request
    public var status: Status? { __data["status"] }

    /// Service
    ///
    /// Parent Type: `HotelOpsActiveStayService`
    public struct Service: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsActiveStayService }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", TripsUXLGraph.ID?.self),
        .field("code", GraphQLEnum<TripsUXLGraph.HotelOpsStayServiceCategoryType>?.self),
        .field("description", String?.self),
        .field("category", Category?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.Service.self
      ] }

      /// Guest service id
      public var id: TripsUXLGraph.ID? { __data["id"] }
      /// Service category type unique code
      public var code: GraphQLEnum<TripsUXLGraph.HotelOpsStayServiceCategoryType>? { __data["code"] }
      /// Service description
      public var description: String? { __data["description"] }
      /// Service category
      public var category: Category? { __data["category"] }

      /// Service.Category
      ///
      /// Parent Type: `HotelOpsActiveStayServiceCategory`
      public struct Category: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsActiveStayServiceCategory }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", GraphQLEnum<TripsUXLGraph.HotelOpsStayServiceCategoryType>?.self),
          .field("description", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.Service.Category.self
        ] }

        /// Service category type
        public var code: GraphQLEnum<TripsUXLGraph.HotelOpsStayServiceCategoryType>? { __data["code"] }
        /// Service category description
        public var description: String? { __data["description"] }
      }
    }

    /// Status
    ///
    /// Parent Type: `HotelOpsActiveStayServiceRequestStatus`
    public struct Status: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsActiveStayServiceRequestStatus }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String?.self),
        .field("description", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.Status.self
      ] }

      /// Service request status code
      public var code: String? { __data["code"] }
      /// Service request status description
      public var description: String? { __data["description"] }
    }
  }

}
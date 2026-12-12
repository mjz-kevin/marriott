// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment on HotelOpsCreateStayServiceRequestResponse { __typename ... on HotelOpsCreateStayServiceRequest { ...iOSChinaTripsHotelOpsCreateStayServiceRequestFragment } ... on HotelOpsCreateStayServiceRequestErrors { errors { __typename ...iOSChinaTripsResponseStatusFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.HotelOpsCreateStayServiceRequestResponse }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .inlineFragment(AsHotelOpsCreateStayServiceRequest.self),
      .inlineFragment(AsHotelOpsCreateStayServiceRequestErrors.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.self
    ] }

    public var asHotelOpsCreateStayServiceRequest: AsHotelOpsCreateStayServiceRequest? { _asInlineFragment() }
    public var asHotelOpsCreateStayServiceRequestErrors: AsHotelOpsCreateStayServiceRequestErrors? { _asInlineFragment() }

    /// AsHotelOpsCreateStayServiceRequest
    ///
    /// Parent Type: `HotelOpsCreateStayServiceRequest`
    public struct AsHotelOpsCreateStayServiceRequest: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCreateStayServiceRequest }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsHotelOpsCreateStayServiceRequestFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.self,
        IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.AsHotelOpsCreateStayServiceRequest.self,
        IOSChinaTripsHotelOpsCreateStayServiceRequestFragment.self
      ] }

      /// A list of the service request items that were added
      public var items: [Item?]? { __data["items"] }
      /// The overall status of the created service requests
      public var status: GraphQLEnum<TripsUXLGraph.HotelOpsServiceRequestStatusSummary>? { __data["status"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsCreateStayServiceRequestFragment: IOSChinaTripsHotelOpsCreateStayServiceRequestFragment { _toFragment() }
      }

      public typealias Item = IOSChinaTripsHotelOpsCreateStayServiceRequestFragment.Item
    }

    /// AsHotelOpsCreateStayServiceRequestErrors
    ///
    /// Parent Type: `HotelOpsCreateStayServiceRequestErrors`
    public struct AsHotelOpsCreateStayServiceRequestErrors: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCreateStayServiceRequestErrors }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("errors", [Error_SelectionSet].self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.self,
        IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.AsHotelOpsCreateStayServiceRequestErrors.self
      ] }

      public var errors: [Error_SelectionSet] { __data["errors"] }

      /// AsHotelOpsCreateStayServiceRequestErrors.Error_SelectionSet
      ///
      /// Parent Type: `ResponseError`
      public struct Error_SelectionSet: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ResponseError }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsResponseStatusFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.AsHotelOpsCreateStayServiceRequestErrors.Error_SelectionSet.self,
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

}
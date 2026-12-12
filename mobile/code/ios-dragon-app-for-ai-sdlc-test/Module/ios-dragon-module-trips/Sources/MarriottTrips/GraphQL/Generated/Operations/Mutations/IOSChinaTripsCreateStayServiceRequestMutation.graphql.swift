// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCreateStayServiceRequestMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaTripsCreateStayServiceRequestMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaTripsCreateStayServiceRequestMutation($input: HotelOpsCreateStayServiceRequestInput!) { hotelOperations { __typename guestServices { __typename createStayServiceRequest(input: $input) { __typename ...iOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment } } } }"#,
        fragments: [IOSChinaTripsHotelOpsCreateStayServiceRequestFragment.self, IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.self, IOSChinaTripsHotelOpsStayServiceRequestItemFragment.self, IOSChinaTripsResponseStatusErrorFragment.self, IOSChinaTripsResponseStatusFragment.self, IOSChinaTripsResponseStatusWarningFragment.self]
      ))

    public var input: HotelOpsCreateStayServiceRequestInput

    public init(input: HotelOpsCreateStayServiceRequestInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("hotelOperations", HotelOperations.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCreateStayServiceRequestMutation.Data.self
      ] }

      /// Namespace for the hotel operations department queries
      public var hotelOperations: HotelOperations { __data["hotelOperations"] }

      /// HotelOperations
      ///
      /// Parent Type: `HotelOperationsMutation`
      public struct HotelOperations: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOperationsMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("guestServices", GuestServices.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.self
        ] }

        /// Namespace for the guest services queries
        public var guestServices: GuestServices { __data["guestServices"] }

        /// HotelOperations.GuestServices
        ///
        /// Parent Type: `GuestServicesMutation`
        public struct GuestServices: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.GuestServicesMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("createStayServiceRequest", CreateStayServiceRequest.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.GuestServices.self
          ] }

          /// This mutation allows a guest to create a batch of service requests for a stay.
          public var createStayServiceRequest: CreateStayServiceRequest { __data["createStayServiceRequest"] }

          /// HotelOperations.GuestServices.CreateStayServiceRequest
          ///
          /// Parent Type: `HotelOpsCreateStayServiceRequestResponse`
          public struct CreateStayServiceRequest: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.HotelOpsCreateStayServiceRequestResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.GuestServices.CreateStayServiceRequest.self
            ] }

            public var asHotelOpsCreateStayServiceRequest: AsHotelOpsCreateStayServiceRequest? { _asInlineFragment() }
            public var asHotelOpsCreateStayServiceRequestErrors: AsHotelOpsCreateStayServiceRequestErrors? { _asInlineFragment() }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment: IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment { _toFragment() }
            }

            /// HotelOperations.GuestServices.CreateStayServiceRequest.AsHotelOpsCreateStayServiceRequest
            ///
            /// Parent Type: `HotelOpsCreateStayServiceRequest`
            public struct AsHotelOpsCreateStayServiceRequest: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.GuestServices.CreateStayServiceRequest
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCreateStayServiceRequest }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.GuestServices.CreateStayServiceRequest.self,
                IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.AsHotelOpsCreateStayServiceRequest.self,
                IOSChinaTripsHotelOpsCreateStayServiceRequestFragment.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.GuestServices.CreateStayServiceRequest.self,
                IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.GuestServices.CreateStayServiceRequest.AsHotelOpsCreateStayServiceRequest.self,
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

                public var iOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment: IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment { _toFragment() }
                public var iOSChinaTripsHotelOpsCreateStayServiceRequestFragment: IOSChinaTripsHotelOpsCreateStayServiceRequestFragment { _toFragment() }
              }

              public typealias Item = IOSChinaTripsHotelOpsCreateStayServiceRequestFragment.Item
            }

            /// HotelOperations.GuestServices.CreateStayServiceRequest.AsHotelOpsCreateStayServiceRequestErrors
            ///
            /// Parent Type: `HotelOpsCreateStayServiceRequestErrors`
            public struct AsHotelOpsCreateStayServiceRequestErrors: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.GuestServices.CreateStayServiceRequest
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCreateStayServiceRequestErrors }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.GuestServices.CreateStayServiceRequest.self,
                IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.AsHotelOpsCreateStayServiceRequestErrors.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.GuestServices.CreateStayServiceRequest.self,
                IOSChinaTripsCreateStayServiceRequestMutation.Data.HotelOperations.GuestServices.CreateStayServiceRequest.AsHotelOpsCreateStayServiceRequestErrors.self,
                IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.self,
                IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.AsHotelOpsCreateStayServiceRequestErrors.self
              ] }

              public var errors: [Error_SelectionSet] { __data["errors"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment: IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment { _toFragment() }
              }

              public typealias Error_SelectionSet = IOSChinaTripsHotelOpsCreateStayServiceRequestResponseFragment.AsHotelOpsCreateStayServiceRequestErrors.Error_SelectionSet
            }
          }
        }
      }
    }
  }

}
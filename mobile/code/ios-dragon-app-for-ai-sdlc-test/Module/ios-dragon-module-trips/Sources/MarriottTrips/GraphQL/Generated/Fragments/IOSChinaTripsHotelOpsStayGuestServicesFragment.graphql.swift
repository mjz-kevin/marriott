// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayGuestServicesFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayGuestServicesFragment on HotelOpsStay { __typename serviceRequests { __typename edges { __typename node { __typename ...iOSChinaTripsHotelOpsActiveStayServiceRequestFragment } } total } stayPropertyFeatures { __typename guestServices { __typename edges { __typename node { __typename ...iOSChinaTripsHotelOpsServiceFragment } } total } cmsInfo { __typename isChatEnabled cmsVendor } } eligibilityInfo { __typename isMobileDiningEnabled isServiceRequestEnabled } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("serviceRequests", ServiceRequests?.self),
      .field("stayPropertyFeatures", [StayPropertyFeature?]?.self),
      .field("eligibilityInfo", EligibilityInfo?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayGuestServicesFragment.self
    ] }

    /// Service requests raised by the guest for their current stay
    public var serviceRequests: ServiceRequests? { __data["serviceRequests"] }
    /// Features offering by the property based on stay status
    public var stayPropertyFeatures: [StayPropertyFeature?]? { __data["stayPropertyFeatures"] }
    /// Guest eligibility information for the stay
    public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

    /// ServiceRequests
    ///
    /// Parent Type: `HotelOpsActiveStayServiceRequestConnection`
    public struct ServiceRequests: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsActiveStayServiceRequestConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("edges", [Edge?].self),
        .field("total", Int?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayGuestServicesFragment.ServiceRequests.self
      ] }

      /// Service Request edges
      public var edges: [Edge?] { __data["edges"] }
      /// Total count of service requested
      public var total: Int? { __data["total"] }

      /// ServiceRequests.Edge
      ///
      /// Parent Type: `HotelOpsActiveStayServiceRequestEdge`
      public struct Edge: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsActiveStayServiceRequestEdge }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("node", Node?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelOpsStayGuestServicesFragment.ServiceRequests.Edge.self
        ] }

        /// Service Requested
        public var node: Node? { __data["node"] }

        /// ServiceRequests.Edge.Node
        ///
        /// Parent Type: `HotelOpsActiveStayServiceRequest`
        public struct Node: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsActiveStayServiceRequest }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsHotelOpsStayGuestServicesFragment.ServiceRequests.Edge.Node.self,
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

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsHotelOpsActiveStayServiceRequestFragment: IOSChinaTripsHotelOpsActiveStayServiceRequestFragment { _toFragment() }
          }

          public typealias Service = IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.Service

          public typealias Status = IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.Status
        }
      }
    }

    /// StayPropertyFeature
    ///
    /// Parent Type: `HotelOpsStayPropertyFeature`
    public struct StayPropertyFeature: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStayPropertyFeature }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("guestServices", GuestServices?.self),
        .field("cmsInfo", CmsInfo?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayGuestServicesFragment.StayPropertyFeature.self
      ] }

      /// List of services offered by the property, allowing guests to select their preferred service during their stay.
      public var guestServices: GuestServices? { __data["guestServices"] }
      /// Provide Case Management Information like chat enabled, vendor name etc
      public var cmsInfo: CmsInfo? { __data["cmsInfo"] }

      /// StayPropertyFeature.GuestServices
      ///
      /// Parent Type: `HotelOpsServiceConnection`
      public struct GuestServices: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsServiceConnection }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("edges", [Edge?].self),
          .field("total", Int?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelOpsStayGuestServicesFragment.StayPropertyFeature.GuestServices.self
        ] }

        /// Guest Service edges
        public var edges: [Edge?] { __data["edges"] }
        /// Total count of guest services
        public var total: Int? { __data["total"] }

        /// StayPropertyFeature.GuestServices.Edge
        ///
        /// Parent Type: `HotelOpsServiceEdge`
        public struct Edge: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsServiceEdge }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("node", Node?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsHotelOpsStayGuestServicesFragment.StayPropertyFeature.GuestServices.Edge.self
          ] }

          /// Guest Services
          public var node: Node? { __data["node"] }

          /// StayPropertyFeature.GuestServices.Edge.Node
          ///
          /// Parent Type: `HotelOpsService`
          public struct Node: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsService }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaTripsHotelOpsServiceFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsHotelOpsStayGuestServicesFragment.StayPropertyFeature.GuestServices.Edge.Node.self,
              IOSChinaTripsHotelOpsServiceFragment.self
            ] }

            /// Guest service code
            public var code: String? { __data["code"] }
            /// Service description
            public var description: String? { __data["description"] }
            /// Service category details
            public var category: Category? { __data["category"] }
            /// Whether the service request will be visible to the guest
            public var isGuestVisible: Bool? { __data["isGuestVisible"] }
            /// Indicator if due date is allowed
            public var isDueDateAllowed: Bool? { __data["isDueDateAllowed"] }
            /// Indicator if guest service request note/comment is required
            public var isRequestNoteRequired: Bool? { __data["isRequestNoteRequired"] }
            /// Minimum count of service request
            public var minCount: Int? { __data["minCount"] }
            /// Maximum count of service request
            public var maxCount: Int? { __data["maxCount"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaTripsHotelOpsServiceFragment: IOSChinaTripsHotelOpsServiceFragment { _toFragment() }
            }

            public typealias Category = IOSChinaTripsHotelOpsServiceFragment.Category
          }
        }
      }

      /// StayPropertyFeature.CmsInfo
      ///
      /// Parent Type: `HotelOpsStayCmsInfo`
      public struct CmsInfo: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStayCmsInfo }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("isChatEnabled", Bool?.self),
          .field("cmsVendor", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelOpsStayGuestServicesFragment.StayPropertyFeature.CmsInfo.self
        ] }

        /// Indicator if chat option available in the property
        public var isChatEnabled: Bool? { __data["isChatEnabled"] }
        /// Case management vendor name
        public var cmsVendor: String? { __data["cmsVendor"] }
      }
    }

    /// EligibilityInfo
    ///
    /// Parent Type: `HotelOpsEligibilityInfo`
    public struct EligibilityInfo: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsEligibilityInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("isMobileDiningEnabled", Bool?.self),
        .field("isServiceRequestEnabled", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayGuestServicesFragment.EligibilityInfo.self
      ] }

      /// Indicator of whether the property offers mobile dining to guests for the stay.
      public var isMobileDiningEnabled: Bool? { __data["isMobileDiningEnabled"] }
      /// Indicator of whether the property offers guests the ability to request services for their stay.
      public var isServiceRequestEnabled: Bool? { __data["isServiceRequestEnabled"] }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderItemNuaInformationFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderItemNuaInformationFragment on CommerceOrderItemNuaInformation { __typename confirmationNumber nuaEligibilityStatus { __typename edges { __typename node { __typename id index roomInformation { __typename ...iOSChinaTripsNUAPropertyRoomTypeFragment } } } eligibleForNuaUpgrade nuaTokensRequired } nuaRequestStatus { __typename nuaTokensAttached requestDate roomTypes { __typename id roomInformation { __typename ...iOSChinaTripsNUAPropertyRoomTypeFragment } } status } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemNuaInformation }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("confirmationNumber", String?.self),
      .field("nuaEligibilityStatus", NuaEligibilityStatus?.self),
      .field("nuaRequestStatus", NuaRequestStatus?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderItemNuaInformationFragment.self
    ] }

    /// NUA confirmation number
    public var confirmationNumber: String? { __data["confirmationNumber"] }
    /// NUA Eligibility Status for this confirmation number
    public var nuaEligibilityStatus: NuaEligibilityStatus? { __data["nuaEligibilityStatus"] }
    /// NUA Request status for this confirmation number
    public var nuaRequestStatus: NuaRequestStatus? { __data["nuaRequestStatus"] }

    /// NuaEligibilityStatus
    ///
    /// Parent Type: `NuaEligibilityStatusConnection`
    public struct NuaEligibilityStatus: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.NuaEligibilityStatusConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("edges", [Edge?].self),
        .field("eligibleForNuaUpgrade", Bool?.self),
        .field("nuaTokensRequired", Int?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemNuaInformationFragment.NuaEligibilityStatus.self
      ] }

      /// NUA eligible room types connection
      public var edges: [Edge?] { __data["edges"] }
      /// whether eligible for Nua upgrade
      public var eligibleForNuaUpgrade: Bool? { __data["eligibleForNuaUpgrade"] }
      /// This indicates if the reservation is eligible for NUA upgrade
      public var nuaTokensRequired: Int? { __data["nuaTokensRequired"] }

      /// NuaEligibilityStatus.Edge
      ///
      /// Parent Type: `NuaEligibleRoomTypesEdge`
      public struct Edge: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.NuaEligibleRoomTypesEdge }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("node", Node?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemNuaInformationFragment.NuaEligibilityStatus.Edge.self
        ] }

        /// Award room types
        public var node: Node? { __data["node"] }

        /// NuaEligibilityStatus.Edge.Node
        ///
        /// Parent Type: `NuaEligibleRoomType`
        public struct Node: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.NuaEligibleRoomType }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("id", String?.self),
            .field("index", Int?.self),
            .field("roomInformation", RoomInformation?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemNuaInformationFragment.NuaEligibilityStatus.Edge.Node.self
          ] }

          /// The identifier for the room, eg., exec, kste
          public var id: String? { __data["id"] }
          /// Index #
          public var index: Int? { __data["index"] }
          public var roomInformation: RoomInformation? { __data["roomInformation"] }

          /// NuaEligibilityStatus.Edge.Node.RoomInformation
          ///
          /// Parent Type: `PropertyRoomType`
          public struct RoomInformation: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PropertyRoomType }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaTripsNUAPropertyRoomTypeFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCommerceOrderItemNuaInformationFragment.NuaEligibilityStatus.Edge.Node.RoomInformation.self,
              IOSChinaTripsNUAPropertyRoomTypeFragment.self
            ] }

            /// Room type identifier
            public var id: TripsUXLGraph.ID { __data["id"] }
            /// Description of the room type
            public var description: String? { __data["description"] }
            /// Description of the room type
            public var longDescription: String? { __data["longDescription"] }
            /// Name of the room type
            public var name: String? { __data["name"] }
            /// Room type Code
            public var roomTypeCode: String? { __data["roomTypeCode"] }
            /// Category code for the room type e.g SR,NR. Sourced only from knowledge of products datasource. EAPI does not provide this information.
            public var categoryCode: String? { __data["categoryCode"] }
            /// Room type details
            public var details: [Detail?]? { __data["details"] }
            /// DAC Images
            public var photoGallery: PhotoGallery? { __data["photoGallery"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaTripsNUAPropertyRoomTypeFragment: IOSChinaTripsNUAPropertyRoomTypeFragment { _toFragment() }
            }

            public typealias Detail = IOSChinaTripsNUAPropertyRoomTypeFragment.Detail

            public typealias PhotoGallery = IOSChinaTripsNUAPropertyRoomTypeFragment.PhotoGallery
          }
        }
      }
    }

    /// NuaRequestStatus
    ///
    /// Parent Type: `NuaRequestStatus`
    public struct NuaRequestStatus: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.NuaRequestStatus }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("nuaTokensAttached", Int?.self),
        .field("requestDate", String?.self),
        .field("roomTypes", [RoomType?]?.self),
        .field("status", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemNuaInformationFragment.NuaRequestStatus.self
      ] }

      /// The count of NUAs
      public var nuaTokensAttached: Int? { __data["nuaTokensAttached"] }
      /// The date when the NUA was requested
      public var requestDate: String? { __data["requestDate"] }
      /// The types of room available for the property
      public var roomTypes: [RoomType?]? { __data["roomTypes"] }
      /// The status of the NUA request like “Requested” or “Approved”
      public var status: String? { __data["status"] }

      /// NuaRequestStatus.RoomType
      ///
      /// Parent Type: `NuaRequestRoomType`
      public struct RoomType: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.NuaRequestRoomType }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("id", String?.self),
          .field("roomInformation", RoomInformation?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemNuaInformationFragment.NuaRequestStatus.RoomType.self
        ] }

        /// The identifier for the room
        public var id: String? { __data["id"] }
        public var roomInformation: RoomInformation? { __data["roomInformation"] }

        /// NuaRequestStatus.RoomType.RoomInformation
        ///
        /// Parent Type: `PropertyRoomType`
        public struct RoomInformation: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PropertyRoomType }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaTripsNUAPropertyRoomTypeFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemNuaInformationFragment.NuaRequestStatus.RoomType.RoomInformation.self,
            IOSChinaTripsNUAPropertyRoomTypeFragment.self
          ] }

          /// Room type identifier
          public var id: TripsUXLGraph.ID { __data["id"] }
          /// Description of the room type
          public var description: String? { __data["description"] }
          /// Description of the room type
          public var longDescription: String? { __data["longDescription"] }
          /// Name of the room type
          public var name: String? { __data["name"] }
          /// Room type Code
          public var roomTypeCode: String? { __data["roomTypeCode"] }
          /// Category code for the room type e.g SR,NR. Sourced only from knowledge of products datasource. EAPI does not provide this information.
          public var categoryCode: String? { __data["categoryCode"] }
          /// Room type details
          public var details: [Detail?]? { __data["details"] }
          /// DAC Images
          public var photoGallery: PhotoGallery? { __data["photoGallery"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsNUAPropertyRoomTypeFragment: IOSChinaTripsNUAPropertyRoomTypeFragment { _toFragment() }
          }

          public typealias Detail = IOSChinaTripsNUAPropertyRoomTypeFragment.Detail

          public typealias PhotoGallery = IOSChinaTripsNUAPropertyRoomTypeFragment.PhotoGallery
        }
      }
    }
  }

}
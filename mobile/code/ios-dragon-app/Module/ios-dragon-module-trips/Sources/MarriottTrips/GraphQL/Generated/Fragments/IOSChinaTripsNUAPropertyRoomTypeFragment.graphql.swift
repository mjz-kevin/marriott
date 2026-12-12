// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsNUAPropertyRoomTypeFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsNUAPropertyRoomTypeFragment on PropertyRoomType { __typename id description longDescription name roomTypeCode categoryCode details { __typename type { __typename code description } descriptions } photoGallery(limit: $propertyRoomTypePhotoGalleryLimit) { __typename ... on HotelRoomProductImageConnection { edges { __typename node { __typename ...iOSChinaTripsProductImageFragment } } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PropertyRoomType }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID.self),
      .field("description", String?.self),
      .field("longDescription", String?.self),
      .field("name", String?.self),
      .field("roomTypeCode", String?.self),
      .field("categoryCode", String?.self),
      .field("details", [Detail?]?.self),
      .field("photoGallery", PhotoGallery?.self, arguments: ["limit": .variable("propertyRoomTypePhotoGalleryLimit")]),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// Detail
    ///
    /// Parent Type: `PropertyRoomTypeDescription`
    public struct Detail: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PropertyRoomTypeDescription }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("type", Type_SelectionSet?.self),
        .field("descriptions", [String?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsNUAPropertyRoomTypeFragment.Detail.self
      ] }

      /// Type of property room type descriptions
      public var type: Type_SelectionSet? { __data["type"] }
      /// Descriptions of property room type descriptions
      public var descriptions: [String?]? { __data["descriptions"] }

      /// Detail.Type_SelectionSet
      ///
      /// Parent Type: `Lookup`
      public struct Type_SelectionSet: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
          .field("description", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsNUAPropertyRoomTypeFragment.Detail.Type_SelectionSet.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language description
        public var description: String? { __data["description"] }
      }
    }

    /// PhotoGallery
    ///
    /// Parent Type: `PropertyRoomTypePhotoGalleryResponse`
    public struct PhotoGallery: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.PropertyRoomTypePhotoGalleryResponse }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsHotelRoomProductImageConnection.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsNUAPropertyRoomTypeFragment.PhotoGallery.self
      ] }

      public var asHotelRoomProductImageConnection: AsHotelRoomProductImageConnection? { _asInlineFragment() }

      /// PhotoGallery.AsHotelRoomProductImageConnection
      ///
      /// Parent Type: `HotelRoomProductImageConnection`
      public struct AsHotelRoomProductImageConnection: TripsUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaTripsNUAPropertyRoomTypeFragment.PhotoGallery
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomProductImageConnection }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("edges", [Edge?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsNUAPropertyRoomTypeFragment.PhotoGallery.self,
          IOSChinaTripsNUAPropertyRoomTypeFragment.PhotoGallery.AsHotelRoomProductImageConnection.self
        ] }

        /// Product images fetched from DAC
        public var edges: [Edge?]? { __data["edges"] }

        /// PhotoGallery.AsHotelRoomProductImageConnection.Edge
        ///
        /// Parent Type: `ProductImageConnectionEdge`
        public struct Edge: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ProductImageConnectionEdge }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("node", Node?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsNUAPropertyRoomTypeFragment.PhotoGallery.AsHotelRoomProductImageConnection.Edge.self
          ] }

          public var node: Node? { __data["node"] }

          /// PhotoGallery.AsHotelRoomProductImageConnection.Edge.Node
          ///
          /// Parent Type: `ProductImage`
          public struct Node: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ProductImage }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaTripsProductImageFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsNUAPropertyRoomTypeFragment.PhotoGallery.AsHotelRoomProductImageConnection.Edge.Node.self,
              IOSChinaTripsProductImageFragment.self
            ] }

            /// id of the asset in DAC (only returned by specific DAC apis)
            /// ex. L2NvbnRlbnQvZGFtL21hcnJpb3R0LWRpZ2l0YWwvbWMvZ2xvYmFsLXByb3BlcnR5LXNoYXJlZC9lbl91cy9waG90by91bmxpbWl0ZWQvYXNzZXRzL21jLXRyb3BpY2FsLXN1bnNldC0zMDc4Mi5qcGc=
            public var id: TripsUXLGraph.ID? { __data["id"] }
            public var imageSrc: String? { __data["imageSrc"] }
            public var imageUrls: ImageUrls? { __data["imageUrls"] }
            public var isPrimary: Bool? { __data["isPrimary"] }
            /// ex. 'SELMM'
            public var propertyId: String? { __data["propertyId"] }
            public var title: String? { __data["title"] }
            public var sortOrder: Int? { __data["sortOrder"] }
            public var caption: String? { __data["caption"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaTripsProductImageFragment: IOSChinaTripsProductImageFragment { _toFragment() }
            }

            public typealias ImageUrls = IOSChinaTripsProductImageFragment.ImageUrls
          }
        }
      }
    }
  }

}
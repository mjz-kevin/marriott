// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaPropertyMediaQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaPropertyMediaQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaPropertyMediaQuery($marshaCode: ID!) { property(id: $marshaCode) { __typename media { __typename photoGallery { __typename ...iOSChinaMediaGalleryFragment } primaryImage { __typename ...iOSChinaProductImageFragment } } } }"#,
        fragments: [IOSChinaDacImageFragment.self, IOSChinaMediaGalleryFragment.self, IOSChinaProductImageFragment.self]
      ))

    public var marshaCode: ID

    public init(marshaCode: ID) {
      self.marshaCode = marshaCode
    }

    @_spi(Unsafe) public var __variables: Variables? { ["marshaCode": marshaCode] }

    public struct Data: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("property", Property?.self, arguments: ["id": .variable("marshaCode")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyMediaQuery.Data.self
      ] }

      /// Retrieve data on a single property
      public var property: Property? { __data["property"] }

      public init(
        property: Property? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Query.typename,
          "property": property._fieldData,
        ])
      }

      /// Property
      ///
      /// Parent Type: `Property`
      public struct Property: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.Property }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("media", Media?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyMediaQuery.Data.Property.self
        ] }

        /// Media content for the property
        public var media: Media? { __data["media"] }

        public init(
          __typename: String,
          media: Media? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
            "media": media._fieldData,
          ])
        }

        /// Property.Media
        ///
        /// Parent Type: `HotelMediaContent`
        public struct Media: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelMediaContent }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("photoGallery", PhotoGallery?.self),
            .field("primaryImage", PrimaryImage?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyMediaQuery.Data.Property.Media.self
          ] }

          /// Property Images from DAC API
          public var photoGallery: PhotoGallery? { __data["photoGallery"] }
          /// The primary image of the property from DAC API
          public var primaryImage: PrimaryImage? { __data["primaryImage"] }

          public init(
            photoGallery: PhotoGallery? = nil,
            primaryImage: PrimaryImage? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelMediaContent.typename,
              "photoGallery": photoGallery._fieldData,
              "primaryImage": primaryImage._fieldData,
            ])
          }

          /// Property.Media.PhotoGallery
          ///
          /// Parent Type: `PhotoGalleryImageConnection`
          public struct PhotoGallery: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PhotoGalleryImageConnection }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaMediaGalleryFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaPropertyMediaQuery.Data.Property.Media.PhotoGallery.self,
              IOSChinaMediaGalleryFragment.self
            ] }

            public var activities: Activities? { __data["activities"] }
            public var dining: Dining? { __data["dining"] }
            public var guestRoomFloorPlan: GuestRoomFloorPlan? { __data["guestRoomFloorPlan"] }
            public var guestRooms: GuestRooms? { __data["guestRooms"] }
            public var hotelView: HotelView? { __data["hotelView"] }
            public var eventsAndMeetings: EventsAndMeetings? { __data["eventsAndMeetings"] }
            public var features: Features? { __data["features"] }
            public var golf: Golf? { __data["golf"] }
            public var nearbyAttractions: NearbyAttractions? { __data["nearbyAttractions"] }
            public var recreationAndFitness: RecreationAndFitness? { __data["recreationAndFitness"] }
            public var services: Services? { __data["services"] }
            public var spa: Spa? { __data["spa"] }
            public var suites: Suites? { __data["suites"] }
            public var villas: Villas? { __data["villas"] }
            public var weddings: Weddings? { __data["weddings"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaMediaGalleryFragment: IOSChinaMediaGalleryFragment { _toFragment() }
            }

            public init(
              activities: Activities? = nil,
              dining: Dining? = nil,
              guestRoomFloorPlan: GuestRoomFloorPlan? = nil,
              guestRooms: GuestRooms? = nil,
              hotelView: HotelView? = nil,
              eventsAndMeetings: EventsAndMeetings? = nil,
              features: Features? = nil,
              golf: Golf? = nil,
              nearbyAttractions: NearbyAttractions? = nil,
              recreationAndFitness: RecreationAndFitness? = nil,
              services: Services? = nil,
              spa: Spa? = nil,
              suites: Suites? = nil,
              villas: Villas? = nil,
              weddings: Weddings? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.PhotoGalleryImageConnection.typename,
                "activities": activities._fieldData,
                "dining": dining._fieldData,
                "guestRoomFloorPlan": guestRoomFloorPlan._fieldData,
                "guestRooms": guestRooms._fieldData,
                "hotelView": hotelView._fieldData,
                "eventsAndMeetings": eventsAndMeetings._fieldData,
                "features": features._fieldData,
                "golf": golf._fieldData,
                "nearbyAttractions": nearbyAttractions._fieldData,
                "recreationAndFitness": recreationAndFitness._fieldData,
                "services": services._fieldData,
                "spa": spa._fieldData,
                "suites": suites._fieldData,
                "villas": villas._fieldData,
                "weddings": weddings._fieldData,
              ])
            }

            public typealias Activities = IOSChinaMediaGalleryFragment.Activities

            public typealias Dining = IOSChinaMediaGalleryFragment.Dining

            public typealias GuestRoomFloorPlan = IOSChinaMediaGalleryFragment.GuestRoomFloorPlan

            public typealias GuestRooms = IOSChinaMediaGalleryFragment.GuestRooms

            public typealias HotelView = IOSChinaMediaGalleryFragment.HotelView

            public typealias EventsAndMeetings = IOSChinaMediaGalleryFragment.EventsAndMeetings

            public typealias Features = IOSChinaMediaGalleryFragment.Features

            public typealias Golf = IOSChinaMediaGalleryFragment.Golf

            public typealias NearbyAttractions = IOSChinaMediaGalleryFragment.NearbyAttractions

            public typealias RecreationAndFitness = IOSChinaMediaGalleryFragment.RecreationAndFitness

            public typealias Services = IOSChinaMediaGalleryFragment.Services

            public typealias Spa = IOSChinaMediaGalleryFragment.Spa

            public typealias Suites = IOSChinaMediaGalleryFragment.Suites

            public typealias Villas = IOSChinaMediaGalleryFragment.Villas

            public typealias Weddings = IOSChinaMediaGalleryFragment.Weddings
          }

          /// Property.Media.PrimaryImage
          ///
          /// Parent Type: `ProductImageConnection`
          public struct PrimaryImage: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaProductImageFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaPropertyMediaQuery.Data.Property.Media.PrimaryImage.self,
              IOSChinaProductImageFragment.self
            ] }

            public var edges: [Edge?]? { __data["edges"] }
            /// Photo gallery lookup description
            public var description: String? { __data["description"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaProductImageFragment: IOSChinaProductImageFragment { _toFragment() }
            }

            public init(
              edges: [Edge?]? = nil,
              description: String? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.ProductImageConnection.typename,
                "edges": edges._fieldData,
                "description": description,
              ])
            }

            public typealias Edge = IOSChinaProductImageFragment.Edge
          }
        }
      }
    }
  }

}
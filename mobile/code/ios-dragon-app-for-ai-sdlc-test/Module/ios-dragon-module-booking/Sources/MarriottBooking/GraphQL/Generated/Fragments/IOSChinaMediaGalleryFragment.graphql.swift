// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaMediaGalleryFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaMediaGalleryFragment on PhotoGalleryImageConnection { __typename activities { __typename ...iOSChinaProductImageFragment } dining { __typename ...iOSChinaProductImageFragment } guestRoomFloorPlan { __typename ...iOSChinaProductImageFragment } guestRooms { __typename ...iOSChinaProductImageFragment } hotelView { __typename ...iOSChinaProductImageFragment } eventsAndMeetings { __typename ...iOSChinaProductImageFragment } features { __typename ...iOSChinaProductImageFragment } golf { __typename ...iOSChinaProductImageFragment } nearbyAttractions { __typename ...iOSChinaProductImageFragment } recreationAndFitness { __typename ...iOSChinaProductImageFragment } services { __typename ...iOSChinaProductImageFragment } spa { __typename ...iOSChinaProductImageFragment } suites { __typename ...iOSChinaProductImageFragment } villas { __typename ...iOSChinaProductImageFragment } weddings { __typename ...iOSChinaProductImageFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PhotoGalleryImageConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("activities", Activities?.self),
      .field("dining", Dining?.self),
      .field("guestRoomFloorPlan", GuestRoomFloorPlan?.self),
      .field("guestRooms", GuestRooms?.self),
      .field("hotelView", HotelView?.self),
      .field("eventsAndMeetings", EventsAndMeetings?.self),
      .field("features", Features?.self),
      .field("golf", Golf?.self),
      .field("nearbyAttractions", NearbyAttractions?.self),
      .field("recreationAndFitness", RecreationAndFitness?.self),
      .field("services", Services?.self),
      .field("spa", Spa?.self),
      .field("suites", Suites?.self),
      .field("villas", Villas?.self),
      .field("weddings", Weddings?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// Activities
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Activities: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.Activities.self,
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

    /// Dining
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Dining: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.Dining.self,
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

    /// GuestRoomFloorPlan
    ///
    /// Parent Type: `ProductImageConnection`
    public struct GuestRoomFloorPlan: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.GuestRoomFloorPlan.self,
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

    /// GuestRooms
    ///
    /// Parent Type: `ProductImageConnection`
    public struct GuestRooms: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.GuestRooms.self,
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

    /// HotelView
    ///
    /// Parent Type: `ProductImageConnection`
    public struct HotelView: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.HotelView.self,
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

    /// EventsAndMeetings
    ///
    /// Parent Type: `ProductImageConnection`
    public struct EventsAndMeetings: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.EventsAndMeetings.self,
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

    /// Features
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Features: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.Features.self,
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

    /// Golf
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Golf: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.Golf.self,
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

    /// NearbyAttractions
    ///
    /// Parent Type: `ProductImageConnection`
    public struct NearbyAttractions: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.NearbyAttractions.self,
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

    /// RecreationAndFitness
    ///
    /// Parent Type: `ProductImageConnection`
    public struct RecreationAndFitness: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.RecreationAndFitness.self,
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

    /// Services
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Services: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.Services.self,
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

    /// Spa
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Spa: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.Spa.self,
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

    /// Suites
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Suites: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.Suites.self,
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

    /// Villas
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Villas: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.Villas.self,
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

    /// Weddings
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Weddings: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryFragment.Weddings.self,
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
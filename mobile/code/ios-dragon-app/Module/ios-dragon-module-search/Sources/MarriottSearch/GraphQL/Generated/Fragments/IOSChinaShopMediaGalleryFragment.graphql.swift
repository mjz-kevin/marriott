// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  struct IOSChinaShopMediaGalleryFragment: ShopUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaShopMediaGalleryFragment on PhotoGalleryImageConnection { __typename activities { __typename ...iOSChinaShopProductImageFragment } dining { __typename ...iOSChinaShopProductImageFragment } guestRoomFloorPlan { __typename ...iOSChinaShopProductImageFragment } guestRooms { __typename ...iOSChinaShopProductImageFragment } hotelView { __typename ...iOSChinaShopProductImageFragment } eventsAndMeetings { __typename ...iOSChinaShopProductImageFragment } features { __typename ...iOSChinaShopProductImageFragment } golf { __typename ...iOSChinaShopProductImageFragment } nearbyAttractions { __typename ...iOSChinaShopProductImageFragment } recreationAndFitness { __typename ...iOSChinaShopProductImageFragment } services { __typename ...iOSChinaShopProductImageFragment } spa { __typename ...iOSChinaShopProductImageFragment } suites { __typename ...iOSChinaShopProductImageFragment } villas { __typename ...iOSChinaShopProductImageFragment } weddings { __typename ...iOSChinaShopProductImageFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.PhotoGalleryImageConnection }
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
      IOSChinaShopMediaGalleryFragment.self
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
        "__typename": ShopUXLGraph.Objects.PhotoGalleryImageConnection.typename,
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
    public struct Activities: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.Activities.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// Dining
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Dining: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.Dining.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// GuestRoomFloorPlan
    ///
    /// Parent Type: `ProductImageConnection`
    public struct GuestRoomFloorPlan: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.GuestRoomFloorPlan.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// GuestRooms
    ///
    /// Parent Type: `ProductImageConnection`
    public struct GuestRooms: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.GuestRooms.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// HotelView
    ///
    /// Parent Type: `ProductImageConnection`
    public struct HotelView: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.HotelView.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// EventsAndMeetings
    ///
    /// Parent Type: `ProductImageConnection`
    public struct EventsAndMeetings: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.EventsAndMeetings.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// Features
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Features: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.Features.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// Golf
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Golf: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.Golf.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// NearbyAttractions
    ///
    /// Parent Type: `ProductImageConnection`
    public struct NearbyAttractions: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.NearbyAttractions.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// RecreationAndFitness
    ///
    /// Parent Type: `ProductImageConnection`
    public struct RecreationAndFitness: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.RecreationAndFitness.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// Services
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Services: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.Services.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// Spa
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Spa: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.Spa.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// Suites
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Suites: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.Suites.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// Villas
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Villas: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.Villas.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }

    /// Weddings
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Weddings: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaShopProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopMediaGalleryFragment.Weddings.self,
        IOSChinaShopProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaShopProductImageFragment: IOSChinaShopProductImageFragment { _toFragment() }
      }

      public init(
        edges: [Edge?]? = nil,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.ProductImageConnection.typename,
          "edges": edges._fieldData,
          "description": description,
        ])
      }

      public typealias Edge = IOSChinaShopProductImageFragment.Edge
    }
  }

}
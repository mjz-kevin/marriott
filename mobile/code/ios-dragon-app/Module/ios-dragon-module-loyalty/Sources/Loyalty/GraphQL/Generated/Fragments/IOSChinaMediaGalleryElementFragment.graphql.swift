// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMediaGalleryElementFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaMediaGalleryElementFragment on PhotoGalleryImageConnection { __typename activities { __typename ...iOSChinaProductImageElementFragment } dining { __typename ...iOSChinaProductImageElementFragment } guestRoomFloorPlan { __typename ...iOSChinaProductImageElementFragment } guestRooms { __typename ...iOSChinaProductImageElementFragment } hotelView { __typename ...iOSChinaProductImageElementFragment } eventsAndMeetings { __typename ...iOSChinaProductImageElementFragment } features { __typename ...iOSChinaProductImageElementFragment } golf { __typename ...iOSChinaProductImageElementFragment } nearbyAttractions { __typename ...iOSChinaProductImageElementFragment } recreationAndFitness { __typename ...iOSChinaProductImageElementFragment } services { __typename ...iOSChinaProductImageElementFragment } spa { __typename ...iOSChinaProductImageElementFragment } suites { __typename ...iOSChinaProductImageElementFragment } videoTour { __typename ...iOSChinaProductImageElementFragment } villas { __typename ...iOSChinaProductImageElementFragment } weddings { __typename ...iOSChinaProductImageElementFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PhotoGalleryImageConnection }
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
      .field("videoTour", VideoTour?.self),
      .field("villas", Villas?.self),
      .field("weddings", Weddings?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaMediaGalleryElementFragment.self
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
    public var videoTour: VideoTour? { __data["videoTour"] }
    public var villas: Villas? { __data["villas"] }
    public var weddings: Weddings? { __data["weddings"] }

    /// Activities
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Activities: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.Activities.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// Dining
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Dining: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.Dining.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// GuestRoomFloorPlan
    ///
    /// Parent Type: `ProductImageConnection`
    public struct GuestRoomFloorPlan: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.GuestRoomFloorPlan.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// GuestRooms
    ///
    /// Parent Type: `ProductImageConnection`
    public struct GuestRooms: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.GuestRooms.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// HotelView
    ///
    /// Parent Type: `ProductImageConnection`
    public struct HotelView: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.HotelView.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// EventsAndMeetings
    ///
    /// Parent Type: `ProductImageConnection`
    public struct EventsAndMeetings: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.EventsAndMeetings.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// Features
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Features: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.Features.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// Golf
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Golf: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.Golf.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// NearbyAttractions
    ///
    /// Parent Type: `ProductImageConnection`
    public struct NearbyAttractions: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.NearbyAttractions.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// RecreationAndFitness
    ///
    /// Parent Type: `ProductImageConnection`
    public struct RecreationAndFitness: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.RecreationAndFitness.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// Services
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Services: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.Services.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// Spa
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Spa: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.Spa.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// Suites
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Suites: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.Suites.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// VideoTour
    ///
    /// Parent Type: `ProductImageConnection`
    public struct VideoTour: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.VideoTour.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// Villas
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Villas: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.Villas.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }

    /// Weddings
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Weddings: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMediaGalleryElementFragment.Weddings.self,
        IOSChinaProductImageElementFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaCommonDataMediaGalleryFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommonDataMediaGalleryFragment on PhotoGalleryImageConnection { __typename activities { __typename ...iOSChinaCommonDataProductImageFragment } dining { __typename ...iOSChinaCommonDataProductImageFragment } guestRoomFloorPlan { __typename ...iOSChinaCommonDataProductImageFragment } guestRooms { __typename ...iOSChinaCommonDataProductImageFragment } hotelView { __typename ...iOSChinaCommonDataProductImageFragment } eventsAndMeetings { __typename ...iOSChinaCommonDataProductImageFragment } features { __typename ...iOSChinaCommonDataProductImageFragment } golf { __typename ...iOSChinaCommonDataProductImageFragment } nearbyAttractions { __typename ...iOSChinaCommonDataProductImageFragment } recreationAndFitness { __typename ...iOSChinaCommonDataProductImageFragment } services { __typename ...iOSChinaCommonDataProductImageFragment } spa { __typename ...iOSChinaCommonDataProductImageFragment } suites { __typename ...iOSChinaCommonDataProductImageFragment } videoTour { __typename ...iOSChinaCommonDataProductImageFragment } villas { __typename ...iOSChinaCommonDataProductImageFragment } weddings { __typename ...iOSChinaCommonDataProductImageFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PhotoGalleryImageConnection }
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
      IOSChinaCommonDataMediaGalleryFragment.self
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
    public struct Activities: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.Activities.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// Dining
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Dining: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.Dining.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// GuestRoomFloorPlan
    ///
    /// Parent Type: `ProductImageConnection`
    public struct GuestRoomFloorPlan: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.GuestRoomFloorPlan.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// GuestRooms
    ///
    /// Parent Type: `ProductImageConnection`
    public struct GuestRooms: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.GuestRooms.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// HotelView
    ///
    /// Parent Type: `ProductImageConnection`
    public struct HotelView: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.HotelView.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// EventsAndMeetings
    ///
    /// Parent Type: `ProductImageConnection`
    public struct EventsAndMeetings: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.EventsAndMeetings.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// Features
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Features: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.Features.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// Golf
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Golf: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.Golf.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// NearbyAttractions
    ///
    /// Parent Type: `ProductImageConnection`
    public struct NearbyAttractions: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.NearbyAttractions.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// RecreationAndFitness
    ///
    /// Parent Type: `ProductImageConnection`
    public struct RecreationAndFitness: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.RecreationAndFitness.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// Services
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Services: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.Services.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// Spa
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Spa: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.Spa.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// Suites
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Suites: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.Suites.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// VideoTour
    ///
    /// Parent Type: `ProductImageConnection`
    public struct VideoTour: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.VideoTour.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// Villas
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Villas: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.Villas.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }

    /// Weddings
    ///
    /// Parent Type: `ProductImageConnection`
    public struct Weddings: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataMediaGalleryFragment.Weddings.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }
  }

}
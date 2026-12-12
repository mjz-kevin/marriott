// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsGuestInfoFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsGuestInfoFragment on CommerceOrderItem { __typename guestList { __typename ...iOSChinaTripsCommerceOrderGuestListFragment } guestCount { __typename ...iOSChinaTripsCommerceGuestCountFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("guestList", GuestList?.self),
      .field("guestCount", GuestCount?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsGuestInfoFragment.self
    ] }

    /// Guest information for this line item
    public var guestList: GuestList? { __data["guestList"] }
    /// Number of guests and child ages
    public var guestCount: GuestCount? { __data["guestCount"] }

    /// GuestList
    ///
    /// Parent Type: `CommerceOrderGuestList`
    public struct GuestList: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderGuestList }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceOrderGuestListFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsGuestInfoFragment.GuestList.self,
        IOSChinaTripsCommerceOrderGuestListFragment.self
      ] }

      /// Primary guest
      public var primaryGuest: PrimaryGuest? { __data["primaryGuest"] }
      /// Guest list
      public var additionalGuests: [AdditionalGuest?]? { __data["additionalGuests"] }
      /// Rewards number
      public var rewardsNumber: String? { __data["rewardsNumber"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceOrderGuestListFragment: IOSChinaTripsCommerceOrderGuestListFragment { _toFragment() }
      }

      public typealias PrimaryGuest = IOSChinaTripsCommerceOrderGuestListFragment.PrimaryGuest

      public typealias AdditionalGuest = IOSChinaTripsCommerceOrderGuestListFragment.AdditionalGuest
    }

    /// GuestCount
    ///
    /// Parent Type: `CommerceGuestCount`
    public struct GuestCount: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestCount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceGuestCountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsGuestInfoFragment.GuestCount.self,
        IOSChinaTripsCommerceGuestCountFragment.self
      ] }

      /// How old are the children who will be in this room
      public var childAges: [Int?]? { __data["childAges"] }
      /// How many people will be staying in the room
      public var numberInParty: Int? { __data["numberInParty"] }
      /// Number of adults in party
      public var numberOfAdults: Int? { __data["numberOfAdults"] }
      /// Number of children in party
      public var numberOfChildren: Int? { __data["numberOfChildren"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceGuestCountFragment: IOSChinaTripsCommerceGuestCountFragment { _toFragment() }
      }
    }
  }

}
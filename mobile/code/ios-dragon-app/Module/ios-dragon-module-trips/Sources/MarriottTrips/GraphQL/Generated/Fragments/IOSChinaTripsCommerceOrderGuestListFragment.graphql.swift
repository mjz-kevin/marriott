// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderGuestListFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderGuestListFragment on CommerceOrderGuestList { __typename primaryGuest { __typename ...iOSChinaTripsCommerceGuestInfoFragment } additionalGuests { __typename ...iOSChinaTripsCommerceGuestInfoFragment } rewardsNumber }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderGuestList }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("primaryGuest", PrimaryGuest?.self),
      .field("additionalGuests", [AdditionalGuest?]?.self),
      .field("rewardsNumber", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderGuestListFragment.self
    ] }

    /// Primary guest
    public var primaryGuest: PrimaryGuest? { __data["primaryGuest"] }
    /// Guest list
    public var additionalGuests: [AdditionalGuest?]? { __data["additionalGuests"] }
    /// Rewards number
    public var rewardsNumber: String? { __data["rewardsNumber"] }

    /// PrimaryGuest
    ///
    /// Parent Type: `CommerceGuestInfo`
    public struct PrimaryGuest: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceGuestInfoFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderGuestListFragment.PrimaryGuest.self,
        IOSChinaTripsCommerceGuestInfoFragment.self
      ] }

      /// Identifier for this guest object
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Whether guest is the reservation owner
      public var isPrimary: Bool? { __data["isPrimary"] }
      /// Rewards number
      public var rewardsNumber: String? { __data["rewardsNumber"] }
      /// Guest's physical addresses
      public var addresses: [Address]? { __data["addresses"] }
      /// Guest's first & last name
      public var name: Name? { __data["name"] }
      /// Guest's email addresses
      public var emails: [Email]? { __data["emails"] }
      /// Guest's phone numbers
      public var phones: [Phone]? { __data["phones"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceGuestInfoFragment: IOSChinaTripsCommerceGuestInfoFragment { _toFragment() }
      }

      public typealias Address = IOSChinaTripsCommerceGuestInfoFragment.Address

      public typealias Name = IOSChinaTripsCommerceGuestInfoFragment.Name

      public typealias Email = IOSChinaTripsCommerceGuestInfoFragment.Email

      public typealias Phone = IOSChinaTripsCommerceGuestInfoFragment.Phone
    }

    /// AdditionalGuest
    ///
    /// Parent Type: `CommerceGuestInfo`
    public struct AdditionalGuest: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceGuestInfoFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderGuestListFragment.AdditionalGuest.self,
        IOSChinaTripsCommerceGuestInfoFragment.self
      ] }

      /// Identifier for this guest object
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Whether guest is the reservation owner
      public var isPrimary: Bool? { __data["isPrimary"] }
      /// Rewards number
      public var rewardsNumber: String? { __data["rewardsNumber"] }
      /// Guest's physical addresses
      public var addresses: [Address]? { __data["addresses"] }
      /// Guest's first & last name
      public var name: Name? { __data["name"] }
      /// Guest's email addresses
      public var emails: [Email]? { __data["emails"] }
      /// Guest's phone numbers
      public var phones: [Phone]? { __data["phones"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceGuestInfoFragment: IOSChinaTripsCommerceGuestInfoFragment { _toFragment() }
      }

      public typealias Address = IOSChinaTripsCommerceGuestInfoFragment.Address

      public typealias Name = IOSChinaTripsCommerceGuestInfoFragment.Name

      public typealias Email = IOSChinaTripsCommerceGuestInfoFragment.Email

      public typealias Phone = IOSChinaTripsCommerceGuestInfoFragment.Phone
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayFragment on HotelOpsStay { __typename id requestedBy ... @include(if: $includeStayStatus) { stayStatus { __typename ...iOSChinaTripsHotelOpsStayStatusFragment } } ... @include(if: $includeCheckIn) { ...iOSChinaTripsHotelOpsStayCheckInFragment } ... @include(if: $includeCheckOut) { ...iOSChinaTripsHotelOpsStayCheckOutFragment } ... @include(if: $includeCurrency) { ...iOSChinaTripsHotelOpsStayCurrencyFragment } ... @include(if: $includeDigitalKey) { ...iOSChinaTripsHotelOpsStayDigitalKeyFragment } ... @include(if: $includeDigitalRoom) { ...iOSChinaTripsHotelOpsStayDigitalRoomFragment } ... @include(if: $includeEligibilityInfo) { ...iOSChinaTripsHotelOpsStayEligibilityInfoFragment } ... @include(if: $includeServices) { ...iOSChinaTripsHotelOpsStayGuestServicesFragment } ... @include(if: $includeHousekeeping) { ...iOSChinaTripsHotelOpsStayHousekeepingFragment } ... @include(if: $includeParking) { ...iOSChinaTripsHotelOpsStayParkingFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID.self),
      .field("requestedBy", String?.self),
      .include(if: "includeStayStatus", .inlineFragment(IfIncludeStayStatus.self)),
      .include(if: "includeCheckIn", .inlineFragment(IfIncludeCheckIn.self)),
      .include(if: "includeCheckOut", .inlineFragment(IfIncludeCheckOut.self)),
      .include(if: "includeCurrency", .inlineFragment(IfIncludeCurrency.self)),
      .include(if: "includeDigitalKey", .inlineFragment(IfIncludeDigitalKey.self)),
      .include(if: "includeDigitalRoom", .inlineFragment(IfIncludeDigitalRoom.self)),
      .include(if: "includeEligibilityInfo", .inlineFragment(IfIncludeEligibilityInfo.self)),
      .include(if: "includeServices", .inlineFragment(IfIncludeServices.self)),
      .include(if: "includeHousekeeping", .inlineFragment(IfIncludeHousekeeping.self)),
      .include(if: "includeParking", .inlineFragment(IfIncludeParking.self)),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayFragment.self
    ] }

    public var id: TripsUXLGraph.ID { __data["id"] }
    /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
    public var requestedBy: String? { __data["requestedBy"] }

    public var ifIncludeStayStatus: IfIncludeStayStatus? { _asInlineFragment() }
    public var ifIncludeCheckIn: IfIncludeCheckIn? { _asInlineFragment() }
    public var ifIncludeCheckOut: IfIncludeCheckOut? { _asInlineFragment() }
    public var ifIncludeCurrency: IfIncludeCurrency? { _asInlineFragment() }
    public var ifIncludeDigitalKey: IfIncludeDigitalKey? { _asInlineFragment() }
    public var ifIncludeDigitalRoom: IfIncludeDigitalRoom? { _asInlineFragment() }
    public var ifIncludeEligibilityInfo: IfIncludeEligibilityInfo? { _asInlineFragment() }
    public var ifIncludeServices: IfIncludeServices? { _asInlineFragment() }
    public var ifIncludeHousekeeping: IfIncludeHousekeeping? { _asInlineFragment() }
    public var ifIncludeParking: IfIncludeParking? { _asInlineFragment() }

    /// IfIncludeStayStatus
    ///
    /// Parent Type: `HotelOpsStay`
    public struct IfIncludeStayStatus: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsStayFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("stayStatus", StayStatus?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayFragment.self,
        IOSChinaTripsHotelOpsStayFragment.IfIncludeStayStatus.self
      ] }

      /// Guest stay status for the current stay
      public var stayStatus: StayStatus? { __data["stayStatus"] }
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }

      /// IfIncludeStayStatus.StayStatus
      ///
      /// Parent Type: `HotelOpsStayStatus`
      public struct StayStatus: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStayStatus }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsHotelOpsStayStatusFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelOpsStayFragment.IfIncludeStayStatus.StayStatus.self,
          IOSChinaTripsHotelOpsStayStatusFragment.self
        ] }

        /// Guest stay status
        public var status: GraphQLEnum<TripsUXLGraph.HotelOpsStayStatusType>? { __data["status"] }
        /// Guest stay status of desk process can be skipped
        public var skipTheDeskStatus: GraphQLEnum<TripsUXLGraph.HotelOpsSkipTheDeskStatus>? { __data["skipTheDeskStatus"] }
        /// Guest reservation status
        public var reservationStatus: GraphQLEnum<TripsUXLGraph.HotelOpsStayReservationStatus>? { __data["reservationStatus"] }
        /// Indicator if guest can skip the desk and proceed to the room directly
        public var hasGuestSkippedTheDesk: Bool? { __data["hasGuestSkippedTheDesk"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsHotelOpsStayStatusFragment: IOSChinaTripsHotelOpsStayStatusFragment { _toFragment() }
        }
      }
    }

    /// IfIncludeCheckIn
    ///
    /// Parent Type: `HotelOpsStay`
    public struct IfIncludeCheckIn: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsStayFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsHotelOpsStayCheckInFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayFragment.self,
        IOSChinaTripsHotelOpsStayFragment.IfIncludeCheckIn.self,
        IOSChinaTripsHotelOpsStayCheckInFragment.self
      ] }

      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// CheckIn details for the current guest stay
      public var checkIn: CheckIn? { __data["checkIn"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsStayCheckInFragment: IOSChinaTripsHotelOpsStayCheckInFragment { _toFragment() }
      }

      public typealias CheckIn = IOSChinaTripsHotelOpsStayCheckInFragment.CheckIn
    }

    /// IfIncludeCheckOut
    ///
    /// Parent Type: `HotelOpsStay`
    public struct IfIncludeCheckOut: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsStayFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsHotelOpsStayCheckOutFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayFragment.self,
        IOSChinaTripsHotelOpsStayFragment.IfIncludeCheckOut.self,
        IOSChinaTripsHotelOpsStayCheckOutFragment.self
      ] }

      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// CheckOut details for the current guest stay
      public var checkOut: CheckOut? { __data["checkOut"] }
      /// Guest eligibility information for the stay
      public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsStayCheckOutFragment: IOSChinaTripsHotelOpsStayCheckOutFragment { _toFragment() }
      }

      public typealias CheckOut = IOSChinaTripsHotelOpsStayCheckOutFragment.CheckOut

      public typealias EligibilityInfo = IOSChinaTripsHotelOpsStayCheckOutFragment.EligibilityInfo
    }

    /// IfIncludeCurrency
    ///
    /// Parent Type: `HotelOpsStay`
    public struct IfIncludeCurrency: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsStayFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsHotelOpsStayCurrencyFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayFragment.self,
        IOSChinaTripsHotelOpsStayFragment.IfIncludeCurrency.self,
        IOSChinaTripsHotelOpsStayCurrencyFragment.self
      ] }

      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// Currency option selected by the guest
      public var currencyOption: CurrencyOption? { __data["currencyOption"] }
      /// Features offering by the property based on stay status
      public var stayPropertyFeatures: [StayPropertyFeature?]? { __data["stayPropertyFeatures"] }
      /// Guest eligibility information for the stay
      public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsStayCurrencyFragment: IOSChinaTripsHotelOpsStayCurrencyFragment { _toFragment() }
      }

      public typealias CurrencyOption = IOSChinaTripsHotelOpsStayCurrencyFragment.CurrencyOption

      public typealias StayPropertyFeature = IOSChinaTripsHotelOpsStayCurrencyFragment.StayPropertyFeature

      public typealias EligibilityInfo = IOSChinaTripsHotelOpsStayCurrencyFragment.EligibilityInfo
    }

    /// IfIncludeDigitalKey
    ///
    /// Parent Type: `HotelOpsStay`
    public struct IfIncludeDigitalKey: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsStayFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsHotelOpsStayDigitalKeyFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayFragment.self,
        IOSChinaTripsHotelOpsStayFragment.IfIncludeDigitalKey.self,
        IOSChinaTripsHotelOpsStayDigitalKeyFragment.self
      ] }

      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// Digital key requested information for the current guest stay
      public var digitalKeyInfo: DigitalKeyInfo? { __data["digitalKeyInfo"] }
      /// Guest eligibility information for the stay
      public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsStayDigitalKeyFragment: IOSChinaTripsHotelOpsStayDigitalKeyFragment { _toFragment() }
      }

      public typealias DigitalKeyInfo = IOSChinaTripsHotelOpsStayDigitalKeyFragment.DigitalKeyInfo

      public typealias EligibilityInfo = IOSChinaTripsHotelOpsStayDigitalKeyFragment.EligibilityInfo
    }

    /// IfIncludeDigitalRoom
    ///
    /// Parent Type: `HotelOpsStay`
    public struct IfIncludeDigitalRoom: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsStayFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsHotelOpsStayDigitalRoomFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayFragment.self,
        IOSChinaTripsHotelOpsStayFragment.IfIncludeDigitalRoom.self,
        IOSChinaTripsHotelOpsStayDigitalRoomFragment.self
      ] }

      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// Information about the rooms assigned to the guest for the stay
      public var digitalRooms: [DigitalRoom?]? { __data["digitalRooms"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsStayDigitalRoomFragment: IOSChinaTripsHotelOpsStayDigitalRoomFragment { _toFragment() }
      }

      public typealias DigitalRoom = IOSChinaTripsHotelOpsStayDigitalRoomFragment.DigitalRoom
    }

    /// IfIncludeEligibilityInfo
    ///
    /// Parent Type: `HotelOpsStay`
    public struct IfIncludeEligibilityInfo: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsStayFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsHotelOpsStayEligibilityInfoFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayFragment.self,
        IOSChinaTripsHotelOpsStayFragment.IfIncludeEligibilityInfo.self,
        IOSChinaTripsHotelOpsStayEligibilityInfoFragment.self
      ] }

      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// Guest eligibility information for the stay
      public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsStayEligibilityInfoFragment: IOSChinaTripsHotelOpsStayEligibilityInfoFragment { _toFragment() }
      }

      public typealias EligibilityInfo = IOSChinaTripsHotelOpsStayEligibilityInfoFragment.EligibilityInfo
    }

    /// IfIncludeServices
    ///
    /// Parent Type: `HotelOpsStay`
    public struct IfIncludeServices: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsStayFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsHotelOpsStayGuestServicesFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayFragment.self,
        IOSChinaTripsHotelOpsStayFragment.IfIncludeServices.self,
        IOSChinaTripsHotelOpsStayGuestServicesFragment.self
      ] }

      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// Service requests raised by the guest for their current stay
      public var serviceRequests: ServiceRequests? { __data["serviceRequests"] }
      /// Features offering by the property based on stay status
      public var stayPropertyFeatures: [StayPropertyFeature?]? { __data["stayPropertyFeatures"] }
      /// Guest eligibility information for the stay
      public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsStayGuestServicesFragment: IOSChinaTripsHotelOpsStayGuestServicesFragment { _toFragment() }
      }

      public typealias ServiceRequests = IOSChinaTripsHotelOpsStayGuestServicesFragment.ServiceRequests

      public typealias StayPropertyFeature = IOSChinaTripsHotelOpsStayGuestServicesFragment.StayPropertyFeature

      public typealias EligibilityInfo = IOSChinaTripsHotelOpsStayGuestServicesFragment.EligibilityInfo
    }

    /// IfIncludeHousekeeping
    ///
    /// Parent Type: `HotelOpsStay`
    public struct IfIncludeHousekeeping: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsStayFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsHotelOpsStayHousekeepingFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayFragment.self,
        IOSChinaTripsHotelOpsStayFragment.IfIncludeHousekeeping.self,
        IOSChinaTripsHotelOpsStayHousekeepingFragment.self
      ] }

      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// House keeping service selected by the guest
      public var houseKeeping: HouseKeeping? { __data["houseKeeping"] }
      /// Guest eligibility information for the stay
      public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsStayHousekeepingFragment: IOSChinaTripsHotelOpsStayHousekeepingFragment { _toFragment() }
      }

      public typealias HouseKeeping = IOSChinaTripsHotelOpsStayHousekeepingFragment.HouseKeeping

      public typealias EligibilityInfo = IOSChinaTripsHotelOpsStayHousekeepingFragment.EligibilityInfo
    }

    /// IfIncludeParking
    ///
    /// Parent Type: `HotelOpsStay`
    public struct IfIncludeParking: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsHotelOpsStayFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsHotelOpsStayParkingFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayFragment.self,
        IOSChinaTripsHotelOpsStayFragment.IfIncludeParking.self,
        IOSChinaTripsHotelOpsStayParkingFragment.self
      ] }

      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// Parking option selected by the guest for the stay
      public var parkingOption: ParkingOption? { __data["parkingOption"] }
      /// Features offering by the property based on stay status
      public var stayPropertyFeatures: [StayPropertyFeature?]? { __data["stayPropertyFeatures"] }
      /// Guest eligibility information for the stay
      public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsStayParkingFragment: IOSChinaTripsHotelOpsStayParkingFragment { _toFragment() }
      }

      public typealias ParkingOption = IOSChinaTripsHotelOpsStayParkingFragment.ParkingOption

      public typealias StayPropertyFeature = IOSChinaTripsHotelOpsStayParkingFragment.StayPropertyFeature

      public typealias EligibilityInfo = IOSChinaTripsHotelOpsStayParkingFragment.EligibilityInfo
    }
  }

}
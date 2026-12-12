// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayParkingFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayParkingFragment on HotelOpsStay { __typename parkingOption { __typename ...iOSChinaTripsHotelOpsParkingOptionFragment } stayPropertyFeatures { __typename parkingOptions { __typename ...iOSChinaTripsHotelOpsParkingOptionFragment } } eligibilityInfo { __typename isParkingOfferedAtProperty } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("parkingOption", ParkingOption?.self),
      .field("stayPropertyFeatures", [StayPropertyFeature?]?.self),
      .field("eligibilityInfo", EligibilityInfo?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayParkingFragment.self
    ] }

    /// Parking option selected by the guest for the stay
    public var parkingOption: ParkingOption? { __data["parkingOption"] }
    /// Features offering by the property based on stay status
    public var stayPropertyFeatures: [StayPropertyFeature?]? { __data["stayPropertyFeatures"] }
    /// Guest eligibility information for the stay
    public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

    /// ParkingOption
    ///
    /// Parent Type: `HotelOpsParkingOption`
    public struct ParkingOption: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsParkingOption }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsParkingOptionFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayParkingFragment.ParkingOption.self,
        IOSChinaTripsHotelOpsParkingOptionFragment.self
      ] }

      /// Unique parking code
      public var code: String? { __data["code"] }
      /// Parking location
      public var location: String? { __data["location"] }
      /// Parking description
      public var description: String? { __data["description"] }
      /// Parking charge
      public var price: String? { __data["price"] }
      /// Whether this parking option is selected or not
      public var isSelected: Bool? { __data["isSelected"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsParkingOptionFragment: IOSChinaTripsHotelOpsParkingOptionFragment { _toFragment() }
      }
    }

    /// StayPropertyFeature
    ///
    /// Parent Type: `HotelOpsStayPropertyFeature`
    public struct StayPropertyFeature: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStayPropertyFeature }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("parkingOptions", [ParkingOption?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayParkingFragment.StayPropertyFeature.self
      ] }

      /// List of Parking Choices available at the property, allowing guests to select their preferred parking option during their stay.
      public var parkingOptions: [ParkingOption?]? { __data["parkingOptions"] }

      /// StayPropertyFeature.ParkingOption
      ///
      /// Parent Type: `HotelOpsParkingOption`
      public struct ParkingOption: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsParkingOption }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsHotelOpsParkingOptionFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelOpsStayParkingFragment.StayPropertyFeature.ParkingOption.self,
          IOSChinaTripsHotelOpsParkingOptionFragment.self
        ] }

        /// Unique parking code
        public var code: String? { __data["code"] }
        /// Parking location
        public var location: String? { __data["location"] }
        /// Parking description
        public var description: String? { __data["description"] }
        /// Parking charge
        public var price: String? { __data["price"] }
        /// Whether this parking option is selected or not
        public var isSelected: Bool? { __data["isSelected"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsHotelOpsParkingOptionFragment: IOSChinaTripsHotelOpsParkingOptionFragment { _toFragment() }
        }
      }
    }

    /// EligibilityInfo
    ///
    /// Parent Type: `HotelOpsEligibilityInfo`
    public struct EligibilityInfo: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsEligibilityInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("isParkingOfferedAtProperty", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayParkingFragment.EligibilityInfo.self
      ] }

      /// Indicator of whether the property offers parking services to guests for the stay.
      public var isParkingOfferedAtProperty: Bool? { __data["isParkingOfferedAtProperty"] }
    }
  }

}
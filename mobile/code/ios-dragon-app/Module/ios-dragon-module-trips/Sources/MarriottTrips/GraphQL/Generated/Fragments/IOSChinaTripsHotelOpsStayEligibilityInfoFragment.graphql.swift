// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayEligibilityInfoFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayEligibilityInfoFragment on HotelOpsStay { __typename eligibilityInfo { __typename ...iOSChinaTripsHotelOpsEligibilityInfoFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("eligibilityInfo", EligibilityInfo?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayEligibilityInfoFragment.self
    ] }

    /// Guest eligibility information for the stay
    public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

    /// EligibilityInfo
    ///
    /// Parent Type: `HotelOpsEligibilityInfo`
    public struct EligibilityInfo: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsEligibilityInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsEligibilityInfoFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayEligibilityInfoFragment.EligibilityInfo.self,
        IOSChinaTripsHotelOpsEligibilityInfoFragment.self
      ] }

      /// Indicator of whether the property allows guests to change their preferred currency for transactions and charges.
      public var isCurrencyChangeAllowed: Bool? { __data["isCurrencyChangeAllowed"] }
      /// Indicator of whether the property offers housekeeping services for guests during their stay.
      public var isHouseKeepingServiceOffered: Bool? { __data["isHouseKeepingServiceOffered"] }
      /// Indicator of whether the property offers parking services to guests for the stay.
      public var isParkingOfferedAtProperty: Bool? { __data["isParkingOfferedAtProperty"] }
      /// Indicator of whether the guest is eligible to complete the check-out process.
      public var isCheckOutEligible: Bool? { __data["isCheckOutEligible"] }
      /// Indicator of whether the device is registered with lock vendors.
      public var isDeviceRegistered: Bool? { __data["isDeviceRegistered"] }
      /// Indicator of whether the guest is eligible to request a digital key.
      public var canRequestDigitalKey: Bool? { __data["canRequestDigitalKey"] }
      /// Indicator of whether the property offers mobile dining to guests for the stay.
      public var isMobileDiningEnabled: Bool? { __data["isMobileDiningEnabled"] }
      /// Indicator of whether the property offers guests the ability to request services for their stay.
      public var isServiceRequestEnabled: Bool? { __data["isServiceRequestEnabled"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsEligibilityInfoFragment: IOSChinaTripsHotelOpsEligibilityInfoFragment { _toFragment() }
      }
    }
  }

}
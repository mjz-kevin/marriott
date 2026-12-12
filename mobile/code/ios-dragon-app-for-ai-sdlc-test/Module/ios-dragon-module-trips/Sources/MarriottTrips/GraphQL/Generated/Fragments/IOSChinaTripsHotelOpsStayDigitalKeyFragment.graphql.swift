// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayDigitalKeyFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayDigitalKeyFragment on HotelOpsStay { __typename digitalKeyInfo { __typename ...iOSChinaTripsHotelOpsDigitalKeyInfoFragment } eligibilityInfo { __typename isDeviceRegistered canRequestDigitalKey } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("digitalKeyInfo", DigitalKeyInfo?.self),
      .field("eligibilityInfo", EligibilityInfo?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayDigitalKeyFragment.self
    ] }

    /// Digital key requested information for the current guest stay
    public var digitalKeyInfo: DigitalKeyInfo? { __data["digitalKeyInfo"] }
    /// Guest eligibility information for the stay
    public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

    /// DigitalKeyInfo
    ///
    /// Parent Type: `HotelOpsDigitalKeyInfo`
    public struct DigitalKeyInfo: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsDigitalKeyInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsDigitalKeyInfoFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayDigitalKeyFragment.DigitalKeyInfo.self,
        IOSChinaTripsHotelOpsDigitalKeyInfoFragment.self
      ] }

      /// Information used to track the status of a digital key
      public var keyStatus: GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyInfoStatus>? { __data["keyStatus"] }
      /// Digital key vendor fulfilled the request
      public var vendor: GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyVendorType>? { __data["vendor"] }
      /// Version of the digital key
      public var version: String? { __data["version"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsDigitalKeyInfoFragment: IOSChinaTripsHotelOpsDigitalKeyInfoFragment { _toFragment() }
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
        .field("isDeviceRegistered", Bool?.self),
        .field("canRequestDigitalKey", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayDigitalKeyFragment.EligibilityInfo.self
      ] }

      /// Indicator of whether the device is registered with lock vendors.
      public var isDeviceRegistered: Bool? { __data["isDeviceRegistered"] }
      /// Indicator of whether the guest is eligible to request a digital key.
      public var canRequestDigitalKey: Bool? { __data["canRequestDigitalKey"] }
    }
  }

}
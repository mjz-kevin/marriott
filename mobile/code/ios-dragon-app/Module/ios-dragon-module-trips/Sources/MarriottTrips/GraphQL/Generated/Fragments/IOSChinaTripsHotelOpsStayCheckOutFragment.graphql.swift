// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayCheckOutFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayCheckOutFragment on HotelOpsStay { __typename checkOut { __typename ...iOSChinaTripsHotelOpsCheckOutFragment } eligibilityInfo { __typename isCheckOutEligible } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("checkOut", CheckOut?.self),
      .field("eligibilityInfo", EligibilityInfo?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayCheckOutFragment.self
    ] }

    /// CheckOut details for the current guest stay
    public var checkOut: CheckOut? { __data["checkOut"] }
    /// Guest eligibility information for the stay
    public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

    /// CheckOut
    ///
    /// Parent Type: `HotelOpsCheckOut`
    public struct CheckOut: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCheckOut }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsCheckOutFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayCheckOutFragment.CheckOut.self,
        IOSChinaTripsHotelOpsCheckOutFragment.self
      ] }

      /// Departure time requested by guest in the format of HH:MM:SS (example: 12:01:30)
      public var departureTime: TripsUXLGraph.Time? { __data["departureTime"] }
      /// Email provided by guest during checkout
      public var email: Email? { __data["email"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsCheckOutFragment: IOSChinaTripsHotelOpsCheckOutFragment { _toFragment() }
      }

      public typealias Email = IOSChinaTripsHotelOpsCheckOutFragment.Email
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
        .field("isCheckOutEligible", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayCheckOutFragment.EligibilityInfo.self
      ] }

      /// Indicator of whether the guest is eligible to complete the check-out process.
      public var isCheckOutEligible: Bool? { __data["isCheckOutEligible"] }
    }
  }

}
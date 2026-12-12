// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsStayCurrencyFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsStayCurrencyFragment on HotelOpsStay { __typename currencyOption { __typename ...iOSChinaTripsHotelOpsCurrencyOptionFragment } stayPropertyFeatures { __typename currencyOptions { __typename ...iOSChinaTripsHotelOpsCurrencyOptionFragment } } eligibilityInfo { __typename isCurrencyChangeAllowed } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("currencyOption", CurrencyOption?.self),
      .field("stayPropertyFeatures", [StayPropertyFeature?]?.self),
      .field("eligibilityInfo", EligibilityInfo?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsStayCurrencyFragment.self
    ] }

    /// Currency option selected by the guest
    public var currencyOption: CurrencyOption? { __data["currencyOption"] }
    /// Features offering by the property based on stay status
    public var stayPropertyFeatures: [StayPropertyFeature?]? { __data["stayPropertyFeatures"] }
    /// Guest eligibility information for the stay
    public var eligibilityInfo: EligibilityInfo? { __data["eligibilityInfo"] }

    /// CurrencyOption
    ///
    /// Parent Type: `HotelOpsCurrencyOption`
    public struct CurrencyOption: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCurrencyOption }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsCurrencyOptionFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayCurrencyFragment.CurrencyOption.self,
        IOSChinaTripsHotelOpsCurrencyOptionFragment.self
      ] }

      /// Unique language-independent identifier
      public var code: String? { __data["code"] }
      /// Currency name/description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsCurrencyOptionFragment: IOSChinaTripsHotelOpsCurrencyOptionFragment { _toFragment() }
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
        .field("currencyOptions", [CurrencyOption?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayCurrencyFragment.StayPropertyFeature.self
      ] }

      /// List of Currency Options that the property offers, allowing guests to select their preferred currency for transactions during their stay
      public var currencyOptions: [CurrencyOption?]? { __data["currencyOptions"] }

      /// StayPropertyFeature.CurrencyOption
      ///
      /// Parent Type: `HotelOpsCurrencyOption`
      public struct CurrencyOption: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCurrencyOption }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsHotelOpsCurrencyOptionFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelOpsStayCurrencyFragment.StayPropertyFeature.CurrencyOption.self,
          IOSChinaTripsHotelOpsCurrencyOptionFragment.self
        ] }

        /// Unique language-independent identifier
        public var code: String? { __data["code"] }
        /// Currency name/description
        public var description: String? { __data["description"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsHotelOpsCurrencyOptionFragment: IOSChinaTripsHotelOpsCurrencyOptionFragment { _toFragment() }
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
        .field("isCurrencyChangeAllowed", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsStayCurrencyFragment.EligibilityInfo.self
      ] }

      /// Indicator of whether the property allows guests to change their preferred currency for transactions and charges.
      public var isCurrencyChangeAllowed: Bool? { __data["isCurrencyChangeAllowed"] }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomRateDetailsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomRateDetailsFragment on HotelRoomRateDetails { __typename awardPointTotal commissionable description fnaTopOffPoints housingRestricted id isFreeNight isMembersOnly isRedemption lengthOfStay marketCode miniHotelCode name rateModes { __typename ...iOSChinaHotelRoomRateDetailsRateModesCashFragment ...iOSChinaHotelRoomRateDetailsRateModesCashAndPointsFragment ...iOSChinaHotelRoomRateDetailsRateModesPointsFragment ...iOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment } ratePlanType { __typename ...iOSChinaLookupFragment } startDate }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateDetails }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("awardPointTotal", Int?.self),
      .field("commissionable", Bool?.self),
      .field("description", String?.self),
      .field("fnaTopOffPoints", Int?.self),
      .field("housingRestricted", Bool?.self),
      .field("id", String?.self),
      .field("isFreeNight", Bool?.self),
      .field("isMembersOnly", Bool?.self),
      .field("isRedemption", Bool?.self),
      .field("lengthOfStay", Int?.self),
      .field("marketCode", String?.self),
      .field("miniHotelCode", String?.self),
      .field("name", String?.self),
      .field("rateModes", RateModes?.self),
      .field("ratePlanType", RatePlanType?.self),
      .field("startDate", BookingUXLGraph.Date?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomRateDetailsFragment.self
    ] }

    /// Point total redeemed
    public var awardPointTotal: Int? { __data["awardPointTotal"] }
    /// if rate plan is commissionable
    public var commissionable: Bool? { __data["commissionable"] }
    /// Rate description
    public var description: String? { __data["description"] }
    /// FNA Awards + Top Off that the customer used to cover a stay. For top off cert customer can use points from their bucket
    public var fnaTopOffPoints: Int? { __data["fnaTopOffPoints"] }
    /// The rate plan is designated to be property sell only
    public var housingRestricted: Bool? { __data["housingRestricted"] }
    /// Rate id number
    public var id: String? { __data["id"] }
    /// Whether rate includes free night
    public var isFreeNight: Bool? { __data["isFreeNight"] }
    /// Whether rate is for members only
    public var isMembersOnly: Bool? { __data["isMembersOnly"] }
    /// The rate plan is a MARSHA redemption rate
    public var isRedemption: Bool? { __data["isRedemption"] }
    /// Number of days in rate request
    public var lengthOfStay: Int? { __data["lengthOfStay"] }
    /// Market code is populated by marketSegmentCode + proxyRateProgram (rate id)
    public var marketCode: String? { __data["marketCode"] }
    /// The code of the associated mini hotel
    public var miniHotelCode: String? { __data["miniHotelCode"] }
    /// Rate name
    public var name: String? { __data["name"] }
    /// Rate details broken down by modes
    public var rateModes: RateModes? { __data["rateModes"] }
    /// The rate type code or redemption type code
    public var ratePlanType: RatePlanType? { __data["ratePlanType"] }
    /// Start date of rate request (yyyy-mm-dd)
    public var startDate: BookingUXLGraph.Date? { __data["startDate"] }

    public init(
      awardPointTotal: Int? = nil,
      commissionable: Bool? = nil,
      description: String? = nil,
      fnaTopOffPoints: Int? = nil,
      housingRestricted: Bool? = nil,
      id: String? = nil,
      isFreeNight: Bool? = nil,
      isMembersOnly: Bool? = nil,
      isRedemption: Bool? = nil,
      lengthOfStay: Int? = nil,
      marketCode: String? = nil,
      miniHotelCode: String? = nil,
      name: String? = nil,
      rateModes: RateModes? = nil,
      ratePlanType: RatePlanType? = nil,
      startDate: BookingUXLGraph.Date? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomRateDetails.typename,
        "awardPointTotal": awardPointTotal,
        "commissionable": commissionable,
        "description": description,
        "fnaTopOffPoints": fnaTopOffPoints,
        "housingRestricted": housingRestricted,
        "id": id,
        "isFreeNight": isFreeNight,
        "isMembersOnly": isMembersOnly,
        "isRedemption": isRedemption,
        "lengthOfStay": lengthOfStay,
        "marketCode": marketCode,
        "miniHotelCode": miniHotelCode,
        "name": name,
        "rateModes": rateModes._fieldData,
        "ratePlanType": ratePlanType._fieldData,
        "startDate": startDate,
      ])
    }

    /// RateModes
    ///
    /// Parent Type: `HotelRoomRateDetailsRateModes`
    public struct RateModes: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.HotelRoomRateDetailsRateModes }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsHotelRoomRateDetailsRateModesCash.self),
        .inlineFragment(AsHotelRoomRateDetailsRateModesCashAndPoints.self),
        .inlineFragment(AsHotelRoomRateDetailsRateModesPoints.self),
        .inlineFragment(AsHotelRoomRateDetailsRateModesPointsPlusCashUpgrade.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomRateDetailsFragment.RateModes.self
      ] }

      public var asHotelRoomRateDetailsRateModesCash: AsHotelRoomRateDetailsRateModesCash? { _asInlineFragment() }
      public var asHotelRoomRateDetailsRateModesCashAndPoints: AsHotelRoomRateDetailsRateModesCashAndPoints? { _asInlineFragment() }
      public var asHotelRoomRateDetailsRateModesPoints: AsHotelRoomRateDetailsRateModesPoints? { _asInlineFragment() }
      public var asHotelRoomRateDetailsRateModesPointsPlusCashUpgrade: AsHotelRoomRateDetailsRateModesPointsPlusCashUpgrade? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// RateModes.AsHotelRoomRateDetailsRateModesCash
      ///
      /// Parent Type: `HotelRoomRateDetailsRateModesCash`
      public struct AsHotelRoomRateDetailsRateModesCash: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaHotelRoomRateDetailsFragment.RateModes
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaHotelRoomRateDetailsRateModesCashFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomRateDetailsFragment.RateModes.self,
          IOSChinaHotelRoomRateDetailsFragment.RateModes.AsHotelRoomRateDetailsRateModesCash.self,
          IOSChinaHotelRoomRateDetailsRateModesCashFragment.self
        ] }

        /// Nightly (or Packaged Per Stay) Rate
        public var roomRate: RoomRate? { __data["roomRate"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaHotelRoomRateDetailsRateModesCashFragment: IOSChinaHotelRoomRateDetailsRateModesCashFragment { _toFragment() }
        }

        public init(
          roomRate: RoomRate? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesCash.typename,
            "roomRate": roomRate._fieldData,
          ])
        }

        public typealias RoomRate = IOSChinaHotelRoomRateDetailsRateModesCashFragment.RoomRate
      }

      /// RateModes.AsHotelRoomRateDetailsRateModesCashAndPoints
      ///
      /// Parent Type: `HotelRoomRateDetailsRateModesCashAndPoints`
      public struct AsHotelRoomRateDetailsRateModesCashAndPoints: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaHotelRoomRateDetailsFragment.RateModes
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesCashAndPoints }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaHotelRoomRateDetailsRateModesCashAndPointsFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomRateDetailsFragment.RateModes.self,
          IOSChinaHotelRoomRateDetailsFragment.RateModes.AsHotelRoomRateDetailsRateModesCashAndPoints.self,
          IOSChinaHotelRoomRateDetailsRateModesCashAndPointsFragment.self
        ] }

        /// Cash and Points Redemption rate, per unit
        public var cashAndPointsPerUnit: CashAndPointsPerUnit? { __data["cashAndPointsPerUnit"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaHotelRoomRateDetailsRateModesCashAndPointsFragment: IOSChinaHotelRoomRateDetailsRateModesCashAndPointsFragment { _toFragment() }
        }

        public init(
          cashAndPointsPerUnit: CashAndPointsPerUnit? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesCashAndPoints.typename,
            "cashAndPointsPerUnit": cashAndPointsPerUnit._fieldData,
          ])
        }

        public typealias CashAndPointsPerUnit = IOSChinaHotelRoomRateDetailsRateModesCashAndPointsFragment.CashAndPointsPerUnit
      }

      /// RateModes.AsHotelRoomRateDetailsRateModesPoints
      ///
      /// Parent Type: `HotelRoomRateDetailsRateModesPoints`
      public struct AsHotelRoomRateDetailsRateModesPoints: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaHotelRoomRateDetailsFragment.RateModes
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesPoints }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaHotelRoomRateDetailsRateModesPointsFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomRateDetailsFragment.RateModes.self,
          IOSChinaHotelRoomRateDetailsFragment.RateModes.AsHotelRoomRateDetailsRateModesPoints.self,
          IOSChinaHotelRoomRateDetailsRateModesPointsFragment.self
        ] }

        /// Redemption rate, per unit, per night
        public var pointsPerUnit: PointsPerUnit? { __data["pointsPerUnit"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaHotelRoomRateDetailsRateModesPointsFragment: IOSChinaHotelRoomRateDetailsRateModesPointsFragment { _toFragment() }
        }

        public init(
          pointsPerUnit: PointsPerUnit? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesPoints.typename,
            "pointsPerUnit": pointsPerUnit._fieldData,
          ])
        }

        public typealias PointsPerUnit = IOSChinaHotelRoomRateDetailsRateModesPointsFragment.PointsPerUnit
      }

      /// RateModes.AsHotelRoomRateDetailsRateModesPointsPlusCashUpgrade
      ///
      /// Parent Type: `HotelRoomRateDetailsRateModesPointsPlusCashUpgrade`
      public struct AsHotelRoomRateDetailsRateModesPointsPlusCashUpgrade: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaHotelRoomRateDetailsFragment.RateModes
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesPointsPlusCashUpgrade }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomRateDetailsFragment.RateModes.self,
          IOSChinaHotelRoomRateDetailsFragment.RateModes.AsHotelRoomRateDetailsRateModesPointsPlusCashUpgrade.self,
          IOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment.self
        ] }

        /// Redemption rate plus cash upgrade cost, per unit
        public var pointsPlusCashUpgradePerUnit: PointsPlusCashUpgradePerUnit? { __data["pointsPlusCashUpgradePerUnit"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment: IOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment { _toFragment() }
        }

        public init(
          pointsPlusCashUpgradePerUnit: PointsPlusCashUpgradePerUnit? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesPointsPlusCashUpgrade.typename,
            "pointsPlusCashUpgradePerUnit": pointsPlusCashUpgradePerUnit._fieldData,
          ])
        }

        public typealias PointsPlusCashUpgradePerUnit = IOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment.PointsPlusCashUpgradePerUnit
      }
    }

    /// RatePlanType
    ///
    /// Parent Type: `Lookup`
    public struct RatePlanType: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomRateDetailsFragment.RatePlanType.self,
        IOSChinaLookupFragment.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language description
      public var description: String? { __data["description"] }
      /// The enumeration code for this lookup value
      public var enumCode: String? { __data["enumCode"] }
      /// In-language  label
      public var label: String? { __data["label"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaLookupFragment: IOSChinaLookupFragment { _toFragment() }
      }

      public init(
        code: String,
        description: String? = nil,
        enumCode: String? = nil,
        label: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Lookup.typename,
          "code": code,
          "description": description,
          "enumCode": enumCode,
          "label": label,
        ])
      }
    }
  }

}
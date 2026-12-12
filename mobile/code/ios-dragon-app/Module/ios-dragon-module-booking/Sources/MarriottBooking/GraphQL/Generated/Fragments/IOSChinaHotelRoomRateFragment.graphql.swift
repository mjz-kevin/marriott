// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomRateFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomRateFragment on HotelRoomRate { __typename description name rateModes { __typename ...iOSChinaHotelRoomRateModesCashFragment ...iOSChinaHotelRoomRateModesPointsFragment ...iOSChinaHotelRoomRateModesCashAndPointsFragment ...iOSChinaHotelRoomRateModesPointsPlusCashUpgradeFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRate }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("description", String?.self),
      .field("name", String?.self),
      .field("rateModes", RateModes?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomRateFragment.self
    ] }

    /// Short description for this rate
    public var description: String? { __data["description"] }
    /// Name for rate, i.e. member exclusive offer
    public var name: String? { __data["name"] }
    /// Rate details broken down by modes
    public var rateModes: RateModes? { __data["rateModes"] }

    public init(
      description: String? = nil,
      name: String? = nil,
      rateModes: RateModes? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomRate.typename,
        "description": description,
        "name": name,
        "rateModes": rateModes._fieldData,
      ])
    }

    /// RateModes
    ///
    /// Parent Type: `HotelRoomRateModes`
    public struct RateModes: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.HotelRoomRateModes }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsHotelRoomRateModesCash.self),
        .inlineFragment(AsHotelRoomRateModesPoints.self),
        .inlineFragment(AsHotelRoomRateModesCashAndPoints.self),
        .inlineFragment(AsHotelRoomRateModesPointsPlusCashUpgrade.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomRateFragment.RateModes.self
      ] }

      public var asHotelRoomRateModesCash: AsHotelRoomRateModesCash? { _asInlineFragment() }
      public var asHotelRoomRateModesPoints: AsHotelRoomRateModesPoints? { _asInlineFragment() }
      public var asHotelRoomRateModesCashAndPoints: AsHotelRoomRateModesCashAndPoints? { _asInlineFragment() }
      public var asHotelRoomRateModesPointsPlusCashUpgrade: AsHotelRoomRateModesPointsPlusCashUpgrade? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// RateModes.AsHotelRoomRateModesCash
      ///
      /// Parent Type: `HotelRoomRateModesCash`
      public struct AsHotelRoomRateModesCash: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaHotelRoomRateFragment.RateModes
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateModesCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaHotelRoomRateModesCashFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomRateFragment.RateModes.self,
          IOSChinaHotelRoomRateFragment.RateModes.AsHotelRoomRateModesCash.self,
          IOSChinaHotelRoomRateModesCashFragment.self
        ] }

        /// Average Nightly Rate Per Unit
        public var averageNightlyRatePerUnit: AverageNightlyRatePerUnit? { __data["averageNightlyRatePerUnit"] }
        /// First Night Rate Per Unit
        public var firstNightPerUnit: FirstNightPerUnit? { __data["firstNightPerUnit"] }
        /// Sub-total Per Unit
        public var subtotalPerUnit: SubtotalPerUnit? { __data["subtotalPerUnit"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaHotelRoomRateModesCashFragment: IOSChinaHotelRoomRateModesCashFragment { _toFragment() }
        }

        public init(
          averageNightlyRatePerUnit: AverageNightlyRatePerUnit? = nil,
          firstNightPerUnit: FirstNightPerUnit? = nil,
          subtotalPerUnit: SubtotalPerUnit? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomRateModesCash.typename,
            "averageNightlyRatePerUnit": averageNightlyRatePerUnit._fieldData,
            "firstNightPerUnit": firstNightPerUnit._fieldData,
            "subtotalPerUnit": subtotalPerUnit._fieldData,
          ])
        }

        public typealias AverageNightlyRatePerUnit = IOSChinaHotelRoomRateModesCashFragment.AverageNightlyRatePerUnit

        public typealias FirstNightPerUnit = IOSChinaHotelRoomRateModesCashFragment.FirstNightPerUnit

        public typealias SubtotalPerUnit = IOSChinaHotelRoomRateModesCashFragment.SubtotalPerUnit
      }

      /// RateModes.AsHotelRoomRateModesPoints
      ///
      /// Parent Type: `HotelRoomRateModesPoints`
      public struct AsHotelRoomRateModesPoints: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaHotelRoomRateFragment.RateModes
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateModesPoints }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaHotelRoomRateModesPointsFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomRateFragment.RateModes.self,
          IOSChinaHotelRoomRateFragment.RateModes.AsHotelRoomRateModesPoints.self,
          IOSChinaHotelRoomRateModesPointsFragment.self
        ] }

        /// Points Per Unit
        public var pointsPerUnit: PointsPerUnit? { __data["pointsPerUnit"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaHotelRoomRateModesPointsFragment: IOSChinaHotelRoomRateModesPointsFragment { _toFragment() }
        }

        public init(
          pointsPerUnit: PointsPerUnit? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomRateModesPoints.typename,
            "pointsPerUnit": pointsPerUnit._fieldData,
          ])
        }

        public typealias PointsPerUnit = IOSChinaHotelRoomRateModesPointsFragment.PointsPerUnit
      }

      /// RateModes.AsHotelRoomRateModesCashAndPoints
      ///
      /// Parent Type: `HotelRoomRateModesCashAndPoints`
      public struct AsHotelRoomRateModesCashAndPoints: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaHotelRoomRateFragment.RateModes
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateModesCashAndPoints }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaHotelRoomRateModesCashAndPointsFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomRateFragment.RateModes.self,
          IOSChinaHotelRoomRateFragment.RateModes.AsHotelRoomRateModesCashAndPoints.self,
          IOSChinaHotelRoomRateModesCashAndPointsFragment.self
        ] }

        /// Cash and Points Per Unit
        public var cashAndPointsPerUnit: CashAndPointsPerUnit? { __data["cashAndPointsPerUnit"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaHotelRoomRateModesCashAndPointsFragment: IOSChinaHotelRoomRateModesCashAndPointsFragment { _toFragment() }
        }

        public init(
          cashAndPointsPerUnit: CashAndPointsPerUnit? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomRateModesCashAndPoints.typename,
            "cashAndPointsPerUnit": cashAndPointsPerUnit._fieldData,
          ])
        }

        public typealias CashAndPointsPerUnit = IOSChinaHotelRoomRateModesCashAndPointsFragment.CashAndPointsPerUnit
      }

      /// RateModes.AsHotelRoomRateModesPointsPlusCashUpgrade
      ///
      /// Parent Type: `HotelRoomRateModesPointsPlusCashUpgrade`
      public struct AsHotelRoomRateModesPointsPlusCashUpgrade: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaHotelRoomRateFragment.RateModes
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateModesPointsPlusCashUpgrade }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaHotelRoomRateModesPointsPlusCashUpgradeFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomRateFragment.RateModes.self,
          IOSChinaHotelRoomRateFragment.RateModes.AsHotelRoomRateModesPointsPlusCashUpgrade.self,
          IOSChinaHotelRoomRateModesPointsPlusCashUpgradeFragment.self
        ] }

        /// Points plus cash upgrade Per Unit
        public var pointsPlusCashUpgradePerUnit: PointsPlusCashUpgradePerUnit? { __data["pointsPlusCashUpgradePerUnit"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaHotelRoomRateModesPointsPlusCashUpgradeFragment: IOSChinaHotelRoomRateModesPointsPlusCashUpgradeFragment { _toFragment() }
        }

        public init(
          pointsPlusCashUpgradePerUnit: PointsPlusCashUpgradePerUnit? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomRateModesPointsPlusCashUpgrade.typename,
            "pointsPlusCashUpgradePerUnit": pointsPlusCashUpgradePerUnit._fieldData,
          ])
        }

        public typealias PointsPlusCashUpgradePerUnit = IOSChinaHotelRoomRateModesPointsPlusCashUpgradeFragment.PointsPlusCashUpgradePerUnit
      }
    }
  }

}
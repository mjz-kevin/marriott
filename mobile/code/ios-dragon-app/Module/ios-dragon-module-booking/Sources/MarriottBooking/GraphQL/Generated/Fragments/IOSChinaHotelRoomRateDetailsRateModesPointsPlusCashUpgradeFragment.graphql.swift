// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment on HotelRoomRateDetailsRateModesPointsPlusCashUpgrade { __typename pointsPlusCashUpgradePerUnit { __typename ...iOSChinaRateAmountCashAndPointsFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesPointsPlusCashUpgrade }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("pointsPlusCashUpgradePerUnit", PointsPlusCashUpgradePerUnit?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment.self
    ] }

    /// Redemption rate plus cash upgrade cost, per unit
    public var pointsPlusCashUpgradePerUnit: PointsPlusCashUpgradePerUnit? { __data["pointsPlusCashUpgradePerUnit"] }

    public init(
      pointsPlusCashUpgradePerUnit: PointsPlusCashUpgradePerUnit? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesPointsPlusCashUpgrade.typename,
        "pointsPlusCashUpgradePerUnit": pointsPlusCashUpgradePerUnit._fieldData,
      ])
    }

    /// PointsPlusCashUpgradePerUnit
    ///
    /// Parent Type: `RateAmountCashAndPoints`
    public struct PointsPlusCashUpgradePerUnit: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCashAndPoints }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaRateAmountCashAndPointsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomRateDetailsRateModesPointsPlusCashUpgradeFragment.PointsPlusCashUpgradePerUnit.self,
        IOSChinaRateAmountCashAndPointsFragment.self
      ] }

      /// Specific value amounts for this rate
      public var amount: Amount? { __data["amount"] }
      /// How many free nights come with this rate
      public var freeNights: Int? { __data["freeNights"] }
      /// Number of points representing free nights
      public var freeNightsPoints: Int? { __data["freeNightsPoints"] }
      /// Whether rate is a seasonal redemption
      public var isSeasonalRedemption: Bool? { __data["isSeasonalRedemption"] }
      /// Points used for a redemption reservation
      public var points: Int? { __data["points"] }
      /// Number of points saved with this rate
      public var pointsSaved: Int? { __data["pointsSaved"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaRateAmountCashAndPointsFragment: IOSChinaRateAmountCashAndPointsFragment { _toFragment() }
      }

      public init(
        amount: Amount? = nil,
        freeNights: Int? = nil,
        freeNightsPoints: Int? = nil,
        isSeasonalRedemption: Bool? = nil,
        points: Int? = nil,
        pointsSaved: Int? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.RateAmountCashAndPoints.typename,
          "amount": amount._fieldData,
          "freeNights": freeNights,
          "freeNightsPoints": freeNightsPoints,
          "isSeasonalRedemption": isSeasonalRedemption,
          "points": points,
          "pointsSaved": pointsSaved,
        ])
      }

      public typealias Amount = IOSChinaRateAmountCashAndPointsFragment.Amount
    }
  }

}
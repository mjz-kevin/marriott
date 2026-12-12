// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomRateDetailsRateModesPointsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomRateDetailsRateModesPointsFragment on HotelRoomRateDetailsRateModesPoints { __typename pointsPerUnit { __typename ...iOSChinaRateAmountPointsFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesPoints }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("pointsPerUnit", PointsPerUnit?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomRateDetailsRateModesPointsFragment.self
    ] }

    /// Redemption rate, per unit, per night
    public var pointsPerUnit: PointsPerUnit? { __data["pointsPerUnit"] }

    public init(
      pointsPerUnit: PointsPerUnit? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesPoints.typename,
        "pointsPerUnit": pointsPerUnit._fieldData,
      ])
    }

    /// PointsPerUnit
    ///
    /// Parent Type: `RateAmountPoints`
    public struct PointsPerUnit: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountPoints }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaRateAmountPointsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomRateDetailsRateModesPointsFragment.PointsPerUnit.self,
        IOSChinaRateAmountPointsFragment.self
      ] }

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

        public var iOSChinaRateAmountPointsFragment: IOSChinaRateAmountPointsFragment { _toFragment() }
      }

      public init(
        freeNights: Int? = nil,
        freeNightsPoints: Int? = nil,
        isSeasonalRedemption: Bool? = nil,
        points: Int? = nil,
        pointsSaved: Int? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.RateAmountPoints.typename,
          "freeNights": freeNights,
          "freeNightsPoints": freeNightsPoints,
          "isSeasonalRedemption": isSeasonalRedemption,
          "points": points,
          "pointsSaved": pointsSaved,
        ])
      }
    }
  }

}
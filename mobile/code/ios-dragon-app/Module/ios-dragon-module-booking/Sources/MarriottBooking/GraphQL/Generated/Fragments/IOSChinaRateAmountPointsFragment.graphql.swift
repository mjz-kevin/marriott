// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaRateAmountPointsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaRateAmountPointsFragment on RateAmountPoints { __typename freeNights freeNightsPoints isSeasonalRedemption points pointsSaved }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountPoints }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("freeNights", Int?.self),
      .field("freeNightsPoints", Int?.self),
      .field("isSeasonalRedemption", Bool?.self),
      .field("points", Int?.self),
      .field("pointsSaved", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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
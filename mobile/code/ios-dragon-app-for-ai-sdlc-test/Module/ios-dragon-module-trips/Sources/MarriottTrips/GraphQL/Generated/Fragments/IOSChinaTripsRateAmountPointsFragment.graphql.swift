// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsRateAmountPointsFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsRateAmountPointsFragment on RateAmountPoints { __typename freeNights freeNightsPoints isSeasonalRedemption points pointsSaved }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmountPoints }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("freeNights", Int?.self),
      .field("freeNightsPoints", Int?.self),
      .field("isSeasonalRedemption", Bool?.self),
      .field("points", Int?.self),
      .field("pointsSaved", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsRateAmountPointsFragment.self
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
  }

}
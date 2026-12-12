// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsRateAmountCashAndPointsFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsRateAmountCashAndPointsFragment on RateAmountCashAndPoints { __typename amount { __typename ...iOSChinaTripsMonetaryAmountFragment } freeNights freeNightsPoints isSeasonalRedemption points pointsSaved }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmountCashAndPoints }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("amount", Amount?.self),
      .field("freeNights", Int?.self),
      .field("freeNightsPoints", Int?.self),
      .field("isSeasonalRedemption", Bool?.self),
      .field("points", Int?.self),
      .field("pointsSaved", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsRateAmountCashAndPointsFragment.self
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

    /// Amount
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Amount: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsRateAmountCashAndPointsFragment.Amount.self,
        IOSChinaTripsMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
      }
    }
  }

}
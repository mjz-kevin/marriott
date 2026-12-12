// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaRateAmountCashAndPointsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaRateAmountCashAndPointsFragment on RateAmountCashAndPoints { __typename amount { __typename ...iOSChinaDttMonetaryAmountFragment } freeNights freeNightsPoints isSeasonalRedemption points pointsSaved }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCashAndPoints }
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

    /// Amount
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Amount: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaDttMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaRateAmountCashAndPointsFragment.Amount.self,
        IOSChinaDttMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: BookingUXLGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaDttMonetaryAmountFragment: IOSChinaDttMonetaryAmountFragment { _toFragment() }
      }

      public init(
        amount: BookingUXLGraph.BigInt? = nil,
        currency: String,
        decimalPoint: Int? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.MonetaryAmount.typename,
          "amount": amount,
          "currency": currency,
          "decimalPoint": decimalPoint,
        ])
      }
    }
  }

}
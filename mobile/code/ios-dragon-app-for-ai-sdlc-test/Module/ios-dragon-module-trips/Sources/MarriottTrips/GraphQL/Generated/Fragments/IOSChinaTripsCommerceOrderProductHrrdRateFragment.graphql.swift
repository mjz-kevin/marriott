// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderProductHrrdRateFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderProductHrrdRateFragment on CommerceOrderProductHrrdRate { __typename ... on RateAmountCash { ...iOSChinaTripsRateAmountCashFragment } ... on RateAmountCashAndPoints { ...iOSChinaTripsRateAmountCashAndPointsFragment } ... on RateAmountPoints { ...iOSChinaTripsRateAmountPointsFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceOrderProductHrrdRate }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .inlineFragment(AsRateAmountCash.self),
      .inlineFragment(AsRateAmountCashAndPoints.self),
      .inlineFragment(AsRateAmountPoints.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderProductHrrdRateFragment.self
    ] }

    public var asRateAmountCash: AsRateAmountCash? { _asInlineFragment() }
    public var asRateAmountCashAndPoints: AsRateAmountCashAndPoints? { _asInlineFragment() }
    public var asRateAmountPoints: AsRateAmountPoints? { _asInlineFragment() }

    /// AsRateAmountCash
    ///
    /// Parent Type: `RateAmountCash`
    public struct AsRateAmountCash: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderProductHrrdRateFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmountCash }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsRateAmountCashFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderProductHrrdRateFragment.self,
        IOSChinaTripsCommerceOrderProductHrrdRateFragment.AsRateAmountCash.self,
        IOSChinaTripsRateAmountCashFragment.self
      ] }

      /// Specific value amounts for this rate
      public var amount: Amount? { __data["amount"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsRateAmountCashFragment: IOSChinaTripsRateAmountCashFragment { _toFragment() }
      }

      public typealias Amount = IOSChinaTripsRateAmountCashFragment.Amount
    }

    /// AsRateAmountCashAndPoints
    ///
    /// Parent Type: `RateAmountCashAndPoints`
    public struct AsRateAmountCashAndPoints: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderProductHrrdRateFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmountCashAndPoints }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsRateAmountCashAndPointsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderProductHrrdRateFragment.self,
        IOSChinaTripsCommerceOrderProductHrrdRateFragment.AsRateAmountCashAndPoints.self,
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

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsRateAmountCashAndPointsFragment: IOSChinaTripsRateAmountCashAndPointsFragment { _toFragment() }
      }

      public typealias Amount = IOSChinaTripsRateAmountCashAndPointsFragment.Amount
    }

    /// AsRateAmountPoints
    ///
    /// Parent Type: `RateAmountPoints`
    public struct AsRateAmountPoints: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderProductHrrdRateFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmountPoints }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsRateAmountPointsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderProductHrrdRateFragment.self,
        IOSChinaTripsCommerceOrderProductHrrdRateFragment.AsRateAmountPoints.self,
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

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsRateAmountPointsFragment: IOSChinaTripsRateAmountPointsFragment { _toFragment() }
      }
    }
  }

}
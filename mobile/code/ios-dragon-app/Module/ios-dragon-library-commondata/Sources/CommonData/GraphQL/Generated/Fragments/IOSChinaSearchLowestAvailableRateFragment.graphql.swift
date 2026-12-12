// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaSearchLowestAvailableRateFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaSearchLowestAvailableRateFragment on SearchLowestAvailableRate { __typename startDate endDate lengthOfStay rateCategory { __typename code description value } rateModes { __typename ... on SearchLowestAvailableRatesRateModesCash { lowestAverageRate { __typename ...iOSChinaSearchLowestAvailableRatesRateAmountCashFragment } } ... on SearchLowestAvailableRatesRateModesPoints { pointsPerUnit { __typename points } } } status { __typename code description } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRate }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("startDate", UXLCommonGraph.Date?.self),
      .field("endDate", UXLCommonGraph.Date?.self),
      .field("lengthOfStay", Int?.self),
      .field("rateCategory", RateCategory?.self),
      .field("rateModes", RateModes?.self),
      .field("status", Status?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaSearchLowestAvailableRateFragment.self
    ] }

    /// Start date
    public var startDate: UXLCommonGraph.Date? { __data["startDate"] }
    /// End date
    public var endDate: UXLCommonGraph.Date? { __data["endDate"] }
    /// Length of stay
    public var lengthOfStay: Int? { __data["lengthOfStay"] }
    /// Rate category
    public var rateCategory: RateCategory? { __data["rateCategory"] }
    /// Rate Modes
    public var rateModes: RateModes? { __data["rateModes"] }
    /// Status
    public var status: Status? { __data["status"] }

    /// RateCategory
    ///
    /// Parent Type: `SearchRateCategory`
    public struct RateCategory: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchRateCategory }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String?.self),
        .field("description", String?.self),
        .field("value", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchLowestAvailableRateFragment.RateCategory.self
      ] }

      /// Rate category code
      public var code: String? { __data["code"] }
      /// Rate category description
      public var description: String? { __data["description"] }
      /// Value for category type
      public var value: String? { __data["value"] }
    }

    /// RateModes
    ///
    /// Parent Type: `SearchLowestAvailableRatesRateModes`
    public struct RateModes: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Unions.SearchLowestAvailableRatesRateModes }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsSearchLowestAvailableRatesRateModesCash.self),
        .inlineFragment(AsSearchLowestAvailableRatesRateModesPoints.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchLowestAvailableRateFragment.RateModes.self
      ] }

      public var asSearchLowestAvailableRatesRateModesCash: AsSearchLowestAvailableRatesRateModesCash? { _asInlineFragment() }
      public var asSearchLowestAvailableRatesRateModesPoints: AsSearchLowestAvailableRatesRateModesPoints? { _asInlineFragment() }

      /// RateModes.AsSearchLowestAvailableRatesRateModesCash
      ///
      /// Parent Type: `SearchLowestAvailableRatesRateModesCash`
      public struct AsSearchLowestAvailableRatesRateModesCash: UXLCommonGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaSearchLowestAvailableRateFragment.RateModes
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRatesRateModesCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("lowestAverageRate", LowestAverageRate?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaSearchLowestAvailableRateFragment.RateModes.self,
          IOSChinaSearchLowestAvailableRateFragment.RateModes.AsSearchLowestAvailableRatesRateModesCash.self
        ] }

        /// Average Nightly Rate Per Unit
        public var lowestAverageRate: LowestAverageRate? { __data["lowestAverageRate"] }

        /// RateModes.AsSearchLowestAvailableRatesRateModesCash.LowestAverageRate
        ///
        /// Parent Type: `SearchLowestAvailableRatesRateAmountCash`
        public struct LowestAverageRate: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRatesRateAmountCash }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSearchLowestAvailableRateFragment.RateModes.AsSearchLowestAvailableRatesRateModesCash.LowestAverageRate.self,
            IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.self
          ] }

          /// Specific value amounts for this rate
          public var amount: Amount? { __data["amount"] }
          /// Fees associated with this rate
          public var fees: Fees? { __data["fees"] }
          /// Taxes associated with this rate
          public var taxes: Taxes? { __data["taxes"] }
          /// Rate total amount
          public var totalAmount: TotalAmount? { __data["totalAmount"] }
          /// Specific value amounts plus mandatory fees for this rate
          public var amountPlusMandatoryFees: AmountPlusMandatoryFees? { __data["amountPlusMandatoryFees"] }
          /// Mandatory fees associated with this rate
          @available(*, deprecated, message: "not available currently, will be implemented based on future CRs")
          public var mandatoryFees: MandatoryFees? { __data["mandatoryFees"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaSearchLowestAvailableRatesRateAmountCashFragment: IOSChinaSearchLowestAvailableRatesRateAmountCashFragment { _toFragment() }
          }

          public typealias Amount = IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.Amount

          public typealias Fees = IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.Fees

          public typealias Taxes = IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.Taxes

          public typealias TotalAmount = IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.TotalAmount

          public typealias AmountPlusMandatoryFees = IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.AmountPlusMandatoryFees

          public typealias MandatoryFees = IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.MandatoryFees
        }
      }

      /// RateModes.AsSearchLowestAvailableRatesRateModesPoints
      ///
      /// Parent Type: `SearchLowestAvailableRatesRateModesPoints`
      public struct AsSearchLowestAvailableRatesRateModesPoints: UXLCommonGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaSearchLowestAvailableRateFragment.RateModes
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRatesRateModesPoints }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("pointsPerUnit", PointsPerUnit?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaSearchLowestAvailableRateFragment.RateModes.self,
          IOSChinaSearchLowestAvailableRateFragment.RateModes.AsSearchLowestAvailableRatesRateModesPoints.self
        ] }

        /// Points Per Unit
        public var pointsPerUnit: PointsPerUnit? { __data["pointsPerUnit"] }

        /// RateModes.AsSearchLowestAvailableRatesRateModesPoints.PointsPerUnit
        ///
        /// Parent Type: `SearchLowestAvailableRatesRateAmountPoints`
        public struct PointsPerUnit: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRatesRateAmountPoints }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("points", Int?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSearchLowestAvailableRateFragment.RateModes.AsSearchLowestAvailableRatesRateModesPoints.PointsPerUnit.self
          ] }

          /// Points used for a redemption reservation
          public var points: Int? { __data["points"] }
        }
      }
    }

    /// Status
    ///
    /// Parent Type: `Lookup`
    public struct Status: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String.self),
        .field("description", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchLowestAvailableRateFragment.Status.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language description
      public var description: String? { __data["description"] }
    }
  }

}
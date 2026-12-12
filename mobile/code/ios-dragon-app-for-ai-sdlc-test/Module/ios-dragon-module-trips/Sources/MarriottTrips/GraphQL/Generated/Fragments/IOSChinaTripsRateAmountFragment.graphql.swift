// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsRateAmountFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsRateAmountFragment on RateAmount { __typename rateMode { __typename ...iOSChinaTripsLookupFragment } rateUnit { __typename ...iOSChinaTripsLookupFragment } amount { __typename ...iOSChinaTripsMonetaryAmountValuesFragment } fees { __typename ...iOSChinaTripsMonetaryAmountValuesFragment } taxes { __typename ...iOSChinaTripsMonetaryAmountValuesFragment } totalAmount { __typename ...iOSChinaTripsMonetaryAmountValuesFragment } points pointsSaved freeNights freeNightsPoints isSeasonalRedemption pointsToPurchase amountPlusMandatoryFees { __typename ...iOSChinaTripsMonetaryAmountValuesFragment } mandatoryFees { __typename ...iOSChinaTripsMonetaryAmountValuesFragment } nonFreeNightPoints }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmount }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("rateMode", RateMode?.self),
      .field("rateUnit", RateUnit?.self),
      .field("amount", Amount?.self),
      .field("fees", Fees?.self),
      .field("taxes", Taxes?.self),
      .field("totalAmount", TotalAmount?.self),
      .field("points", Int?.self),
      .field("pointsSaved", Int?.self),
      .field("freeNights", Int?.self),
      .field("freeNightsPoints", Int?.self),
      .field("isSeasonalRedemption", Bool?.self),
      .field("pointsToPurchase", Int?.self),
      .field("amountPlusMandatoryFees", AmountPlusMandatoryFees?.self),
      .field("mandatoryFees", MandatoryFees?.self),
      .field("nonFreeNightPoints", TripsUXLGraph.BigInt?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsRateAmountFragment.self
    ] }

    /// Rate mode
    public var rateMode: RateMode? { __data["rateMode"] }
    /// Rate unit, either per night or per stay
    public var rateUnit: RateUnit? { __data["rateUnit"] }
    /// Specific value amounts for this rate
    public var amount: Amount? { __data["amount"] }
    /// Fees associated with this rate
    public var fees: Fees? { __data["fees"] }
    /// Taxes associated with this rate
    public var taxes: Taxes? { __data["taxes"] }
    /// Rate total amount
    public var totalAmount: TotalAmount? { __data["totalAmount"] }
    /// Points used for a redemption reservation
    public var points: Int? { __data["points"] }
    /// Number of points saved with this rate
    public var pointsSaved: Int? { __data["pointsSaved"] }
    /// How many free nights come with this rate
    public var freeNights: Int? { __data["freeNights"] }
    /// Number of points representing free nights
    public var freeNightsPoints: Int? { __data["freeNightsPoints"] }
    /// Whether rate is a seasonal redemption
    public var isSeasonalRedemption: Bool? { __data["isSeasonalRedemption"] }
    /// Points Purchase amount needed to complete the stay
    public var pointsToPurchase: Int? { __data["pointsToPurchase"] }
    /// Specific value amounts plus mandatory fees for this rate
    public var amountPlusMandatoryFees: AmountPlusMandatoryFees? { __data["amountPlusMandatoryFees"] }
    /// Mandatory fees associated with this rate
    public var mandatoryFees: MandatoryFees? { __data["mandatoryFees"] }
    /// How many non free night points come with this rate
    public var nonFreeNightPoints: TripsUXLGraph.BigInt? { __data["nonFreeNightPoints"] }

    /// RateMode
    ///
    /// Parent Type: `Lookup`
    public struct RateMode: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsRateAmountFragment.RateMode.self,
        IOSChinaTripsLookupFragment.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language  label
      public var label: String? { __data["label"] }
      /// In-language description
      public var description: String? { __data["description"] }
      /// The enumeration code for this lookup value
      public var enumCode: String? { __data["enumCode"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsLookupFragment: IOSChinaTripsLookupFragment { _toFragment() }
      }
    }

    /// RateUnit
    ///
    /// Parent Type: `Lookup`
    public struct RateUnit: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsRateAmountFragment.RateUnit.self,
        IOSChinaTripsLookupFragment.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language  label
      public var label: String? { __data["label"] }
      /// In-language description
      public var description: String? { __data["description"] }
      /// The enumeration code for this lookup value
      public var enumCode: String? { __data["enumCode"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsLookupFragment: IOSChinaTripsLookupFragment { _toFragment() }
      }
    }

    /// Amount
    ///
    /// Parent Type: `MonetaryAmountValues`
    public struct Amount: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmountValues }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountValuesFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsRateAmountFragment.Amount.self,
        IOSChinaTripsMonetaryAmountValuesFragment.self
      ] }

      /// Value based on locale
      public var locale: Locale? { __data["locale"] }
      /// Value based on origin
      public var origin: Origin? { __data["origin"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountValuesFragment: IOSChinaTripsMonetaryAmountValuesFragment { _toFragment() }
      }

      public typealias Locale = IOSChinaTripsMonetaryAmountValuesFragment.Locale

      public typealias Origin = IOSChinaTripsMonetaryAmountValuesFragment.Origin
    }

    /// Fees
    ///
    /// Parent Type: `MonetaryAmountValues`
    public struct Fees: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmountValues }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountValuesFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsRateAmountFragment.Fees.self,
        IOSChinaTripsMonetaryAmountValuesFragment.self
      ] }

      /// Value based on locale
      public var locale: Locale? { __data["locale"] }
      /// Value based on origin
      public var origin: Origin? { __data["origin"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountValuesFragment: IOSChinaTripsMonetaryAmountValuesFragment { _toFragment() }
      }

      public typealias Locale = IOSChinaTripsMonetaryAmountValuesFragment.Locale

      public typealias Origin = IOSChinaTripsMonetaryAmountValuesFragment.Origin
    }

    /// Taxes
    ///
    /// Parent Type: `MonetaryAmountValues`
    public struct Taxes: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmountValues }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountValuesFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsRateAmountFragment.Taxes.self,
        IOSChinaTripsMonetaryAmountValuesFragment.self
      ] }

      /// Value based on locale
      public var locale: Locale? { __data["locale"] }
      /// Value based on origin
      public var origin: Origin? { __data["origin"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountValuesFragment: IOSChinaTripsMonetaryAmountValuesFragment { _toFragment() }
      }

      public typealias Locale = IOSChinaTripsMonetaryAmountValuesFragment.Locale

      public typealias Origin = IOSChinaTripsMonetaryAmountValuesFragment.Origin
    }

    /// TotalAmount
    ///
    /// Parent Type: `MonetaryAmountValues`
    public struct TotalAmount: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmountValues }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountValuesFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsRateAmountFragment.TotalAmount.self,
        IOSChinaTripsMonetaryAmountValuesFragment.self
      ] }

      /// Value based on locale
      public var locale: Locale? { __data["locale"] }
      /// Value based on origin
      public var origin: Origin? { __data["origin"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountValuesFragment: IOSChinaTripsMonetaryAmountValuesFragment { _toFragment() }
      }

      public typealias Locale = IOSChinaTripsMonetaryAmountValuesFragment.Locale

      public typealias Origin = IOSChinaTripsMonetaryAmountValuesFragment.Origin
    }

    /// AmountPlusMandatoryFees
    ///
    /// Parent Type: `MonetaryAmountValues`
    public struct AmountPlusMandatoryFees: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmountValues }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountValuesFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsRateAmountFragment.AmountPlusMandatoryFees.self,
        IOSChinaTripsMonetaryAmountValuesFragment.self
      ] }

      /// Value based on locale
      public var locale: Locale? { __data["locale"] }
      /// Value based on origin
      public var origin: Origin? { __data["origin"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountValuesFragment: IOSChinaTripsMonetaryAmountValuesFragment { _toFragment() }
      }

      public typealias Locale = IOSChinaTripsMonetaryAmountValuesFragment.Locale

      public typealias Origin = IOSChinaTripsMonetaryAmountValuesFragment.Origin
    }

    /// MandatoryFees
    ///
    /// Parent Type: `MonetaryAmountValues`
    public struct MandatoryFees: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmountValues }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsMonetaryAmountValuesFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsRateAmountFragment.MandatoryFees.self,
        IOSChinaTripsMonetaryAmountValuesFragment.self
      ] }

      /// Value based on locale
      public var locale: Locale? { __data["locale"] }
      /// Value based on origin
      public var origin: Origin? { __data["origin"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsMonetaryAmountValuesFragment: IOSChinaTripsMonetaryAmountValuesFragment { _toFragment() }
      }

      public typealias Locale = IOSChinaTripsMonetaryAmountValuesFragment.Locale

      public typealias Origin = IOSChinaTripsMonetaryAmountValuesFragment.Origin
    }
  }

}
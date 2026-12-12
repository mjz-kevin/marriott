// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaSearchLowestAvailableRatesRateAmountCashFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaSearchLowestAvailableRatesRateAmountCashFragment on SearchLowestAvailableRatesRateAmountCash { __typename amount { __typename ...iOSChinaSearchRateMonetaryAmountFragment } fees { __typename ...iOSChinaSearchRateMonetaryAmountFragment } taxes { __typename ...iOSChinaSearchRateMonetaryAmountFragment } totalAmount { __typename ...iOSChinaSearchRateMonetaryAmountFragment } amountPlusMandatoryFees { __typename ...iOSChinaSearchRateMonetaryAmountFragment } mandatoryFees { __typename ...iOSChinaSearchRateMonetaryAmountFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SearchLowestAvailableRatesRateAmountCash }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("amount", Amount?.self),
      .field("fees", Fees?.self),
      .field("taxes", Taxes?.self),
      .field("totalAmount", TotalAmount?.self),
      .field("amountPlusMandatoryFees", AmountPlusMandatoryFees?.self),
      .field("mandatoryFees", MandatoryFees?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// Amount
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Amount: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaSearchRateMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.Amount.self,
        IOSChinaSearchRateMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: UXLCommonGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaSearchRateMonetaryAmountFragment: IOSChinaSearchRateMonetaryAmountFragment { _toFragment() }
      }
    }

    /// Fees
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Fees: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaSearchRateMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.Fees.self,
        IOSChinaSearchRateMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: UXLCommonGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaSearchRateMonetaryAmountFragment: IOSChinaSearchRateMonetaryAmountFragment { _toFragment() }
      }
    }

    /// Taxes
    ///
    /// Parent Type: `MonetaryAmount`
    public struct Taxes: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaSearchRateMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.Taxes.self,
        IOSChinaSearchRateMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: UXLCommonGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaSearchRateMonetaryAmountFragment: IOSChinaSearchRateMonetaryAmountFragment { _toFragment() }
      }
    }

    /// TotalAmount
    ///
    /// Parent Type: `MonetaryAmount`
    public struct TotalAmount: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaSearchRateMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.TotalAmount.self,
        IOSChinaSearchRateMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: UXLCommonGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaSearchRateMonetaryAmountFragment: IOSChinaSearchRateMonetaryAmountFragment { _toFragment() }
      }
    }

    /// AmountPlusMandatoryFees
    ///
    /// Parent Type: `MonetaryAmount`
    public struct AmountPlusMandatoryFees: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaSearchRateMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.AmountPlusMandatoryFees.self,
        IOSChinaSearchRateMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: UXLCommonGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaSearchRateMonetaryAmountFragment: IOSChinaSearchRateMonetaryAmountFragment { _toFragment() }
      }
    }

    /// MandatoryFees
    ///
    /// Parent Type: `MonetaryAmount`
    public struct MandatoryFees: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.MonetaryAmount }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaSearchRateMonetaryAmountFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSearchLowestAvailableRatesRateAmountCashFragment.MandatoryFees.self,
        IOSChinaSearchRateMonetaryAmountFragment.self
      ] }

      /// Big Value
      public var amount: UXLCommonGraph.BigInt? { __data["amount"] }
      /// Currency for the value
      public var currency: String { __data["currency"] }
      /// Number of decimal points to apply to the value
      public var decimalPoint: Int? { __data["decimalPoint"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaSearchRateMonetaryAmountFragment: IOSChinaSearchRateMonetaryAmountFragment { _toFragment() }
      }
    }
  }

}
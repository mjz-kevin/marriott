// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaGetExchangeRatesByDateQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGetExchangeRatesByDateQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGetExchangeRatesByDateQuery($date: String) { exchangeRatesByDate(date: $date) { __typename outputCurrencyDecimalPoint outputCurrencyExchangeRate outputCurrencyISOCode } }"#
      ))

    public var date: GraphQLNullable<String>

    public init(date: GraphQLNullable<String>) {
      self.date = date
    }

    @_spi(Unsafe) public var __variables: Variables? { ["date": date] }

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("exchangeRatesByDate", [ExchangeRatesByDate].self, arguments: ["date": .variable("date")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaGetExchangeRatesByDateQuery.Data.self
      ] }

      /// fetch all exchange Rates operation
      public var exchangeRatesByDate: [ExchangeRatesByDate] { __data["exchangeRatesByDate"] }

      /// ExchangeRatesByDate
      ///
      /// Parent Type: `CurrencyExchangeRateResponseObject`
      public struct ExchangeRatesByDate: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.CurrencyExchangeRateResponseObject }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("outputCurrencyDecimalPoint", Int?.self),
          .field("outputCurrencyExchangeRate", Int?.self),
          .field("outputCurrencyISOCode", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGetExchangeRatesByDateQuery.Data.ExchangeRatesByDate.self
        ] }

        /// Decimal point value
        public var outputCurrencyDecimalPoint: Int? { __data["outputCurrencyDecimalPoint"] }
        /// Conversion output exchange rate
        public var outputCurrencyExchangeRate: Int? { __data["outputCurrencyExchangeRate"] }
        /// Conversion output currency code
        public var outputCurrencyISOCode: String? { __data["outputCurrencyISOCode"] }
      }
    }
  }

}
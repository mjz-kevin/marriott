// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommercePaymentCreditCardFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommercePaymentCreditCardFragment on CommercePaymentCreditCard { __typename cardHolderName expirationDate { __typename ...iOSChinaTripsCommercePaymentCreditCardExpirationDateFragment } lastFourDigits number type { __typename description typeCode typeEnum } creditCardDescription }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommercePaymentCreditCard }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("cardHolderName", String?.self),
      .field("expirationDate", ExpirationDate?.self),
      .field("lastFourDigits", String?.self),
      .field("number", String?.self),
      .field("type", Type_SelectionSet?.self),
      .field("creditCardDescription", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommercePaymentCreditCardFragment.self
    ] }

    /// Credit card holder name
    public var cardHolderName: String? { __data["cardHolderName"] }
    /// Expiration month and year of the credit card
    public var expirationDate: ExpirationDate? { __data["expirationDate"] }
    /// Credit card last four digits
    public var lastFourDigits: String? { __data["lastFourDigits"] }
    /// Credit card number
    public var number: String? { __data["number"] }
    /// Credit card type
    public var type: Type_SelectionSet? { __data["type"] }
    /// Credit Card Description
    public var creditCardDescription: String? { __data["creditCardDescription"] }

    /// ExpirationDate
    ///
    /// Parent Type: `CommercePaymentCreditCardExpirationDate`
    public struct ExpirationDate: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommercePaymentCreditCardExpirationDate }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommercePaymentCreditCardExpirationDateFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommercePaymentCreditCardFragment.ExpirationDate.self,
        IOSChinaTripsCommercePaymentCreditCardExpirationDateFragment.self
      ] }

      /// Month in which the credit card expires
      public var month: Int? { __data["month"] }
      /// Year in which the credit card expires
      public var year: Int? { __data["year"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommercePaymentCreditCardExpirationDateFragment: IOSChinaTripsCommercePaymentCreditCardExpirationDateFragment { _toFragment() }
      }
    }

    /// Type_SelectionSet
    ///
    /// Parent Type: `CommercePaymentCreditCardType`
    public struct Type_SelectionSet: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommercePaymentCreditCardType }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("description", String?.self),
        .field("typeCode", String?.self),
        .field("typeEnum", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommercePaymentCreditCardFragment.Type_SelectionSet.self
      ] }

      /// Description of credit card type
      public var description: String? { __data["description"] }
      /// Type of the credit card as directly returned by the API, for eg: A,M etc in E-API (MARSHA) and AX, MC etc in DTT (ACRS)
      public var typeCode: String? { __data["typeCode"] }
      /// UXL enum for type of the credit card for eg: AMERICAN_EXPRESS, MASTER_CARD etc.
      public var typeEnum: String? { __data["typeEnum"] }
    }
  }

}
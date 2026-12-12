// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderItemPaymentMethodFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderItemPaymentMethodFragment on CommerceOrderItemPaymentMethod { __typename id asPayment creditCards { __typename ...iOSChinaTripsCommercePaymentCreditCardFragment } description endDate startDate type { __typename description } typeCode typeEnum }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemPaymentMethod }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID.self),
      .field("asPayment", Bool?.self),
      .field("creditCards", [CreditCard?]?.self),
      .field("description", String?.self),
      .field("endDate", TripsUXLGraph.Date?.self),
      .field("startDate", TripsUXLGraph.Date?.self),
      .field("type", Type_SelectionSet?.self),
      .field("typeCode", String?.self),
      .field("typeEnum", GraphQLEnum<TripsUXLGraph.CommercePaymentMethodTypeEnum>?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderItemPaymentMethodFragment.self
    ] }

    /// Unique Payment Method Identifier
    public var id: TripsUXLGraph.ID { __data["id"] }
    /// To indicate whether it is a pre-payment or guaranteed one
    public var asPayment: Bool? { __data["asPayment"] }
    /// List of Credit Cards used as part of this payment method
    public var creditCards: [CreditCard?]? { __data["creditCards"] }
    /// Description for the payment method
    public var description: String? { __data["description"] }
    /// End Date when payment method was applied
    public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
    /// Start Date when payment method was applied
    public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
    /// Payment Method Types
    public var type: Type_SelectionSet? { __data["type"] }
    /// Payment method type code
    public var typeCode: String? { __data["typeCode"] }
    /// Payment method type Enum
    public var typeEnum: GraphQLEnum<TripsUXLGraph.CommercePaymentMethodTypeEnum>? { __data["typeEnum"] }

    /// CreditCard
    ///
    /// Parent Type: `CommercePaymentCreditCard`
    public struct CreditCard: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommercePaymentCreditCard }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommercePaymentCreditCardFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemPaymentMethodFragment.CreditCard.self,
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

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommercePaymentCreditCardFragment: IOSChinaTripsCommercePaymentCreditCardFragment { _toFragment() }
      }

      public typealias ExpirationDate = IOSChinaTripsCommercePaymentCreditCardFragment.ExpirationDate

      public typealias Type_SelectionSet = IOSChinaTripsCommercePaymentCreditCardFragment.Type_SelectionSet
    }

    /// Type_SelectionSet
    ///
    /// Parent Type: `CommercePaymentMethodType`
    public struct Type_SelectionSet: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommercePaymentMethodType }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("description", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemPaymentMethodFragment.Type_SelectionSet.self
      ] }

      /// Short text about what the payment method type is
      public var description: String? { __data["description"] }
    }
  }

}
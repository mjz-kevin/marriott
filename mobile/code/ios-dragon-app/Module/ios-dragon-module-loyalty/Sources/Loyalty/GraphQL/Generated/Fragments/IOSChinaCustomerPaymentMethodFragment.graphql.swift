// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaCustomerPaymentMethodFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCustomerPaymentMethodFragment on CustomerPaymentMethod { __typename id type { __typename code label description } issuerType { __typename code label description } encodedData nickname expiration { __typename month year } panLast4 tokenizedPAN purpose { __typename code label description } cobrand { __typename issuer { __typename code label description } issuerProduct { __typename code label description } } freedomPayToken revisionToken preferred createTimestamp updateTimestamp }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPaymentMethod }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", LoyaltyUXLGraph.ID.self),
      .field("type", Type_SelectionSet?.self),
      .field("issuerType", IssuerType?.self),
      .field("encodedData", String?.self),
      .field("nickname", String?.self),
      .field("expiration", Expiration?.self),
      .field("panLast4", String?.self),
      .field("tokenizedPAN", String?.self),
      .field("purpose", Purpose?.self),
      .field("cobrand", Cobrand?.self),
      .field("freedomPayToken", String?.self),
      .field("revisionToken", String?.self),
      .field("preferred", Bool?.self),
      .field("createTimestamp", LoyaltyUXLGraph.Timestamp?.self),
      .field("updateTimestamp", LoyaltyUXLGraph.Timestamp?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCustomerPaymentMethodFragment.self
    ] }

    public var id: LoyaltyUXLGraph.ID { __data["id"] }
    public var type: Type_SelectionSet? { __data["type"] }
    public var issuerType: IssuerType? { __data["issuerType"] }
    public var encodedData: String? { __data["encodedData"] }
    public var nickname: String? { __data["nickname"] }
    public var expiration: Expiration? { __data["expiration"] }
    public var panLast4: String? { __data["panLast4"] }
    public var tokenizedPAN: String? { __data["tokenizedPAN"] }
    public var purpose: Purpose? { __data["purpose"] }
    public var cobrand: Cobrand? { __data["cobrand"] }
    public var freedomPayToken: String? { __data["freedomPayToken"] }
    public var revisionToken: String? { __data["revisionToken"] }
    public var preferred: Bool? { __data["preferred"] }
    public var createTimestamp: LoyaltyUXLGraph.Timestamp? { __data["createTimestamp"] }
    public var updateTimestamp: LoyaltyUXLGraph.Timestamp? { __data["updateTimestamp"] }

    /// Type_SelectionSet
    ///
    /// Parent Type: `Lookup`
    public struct Type_SelectionSet: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String.self),
        .field("label", String?.self),
        .field("description", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCustomerPaymentMethodFragment.Type_SelectionSet.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language  label
      public var label: String? { __data["label"] }
      /// In-language description
      public var description: String? { __data["description"] }
    }

    /// IssuerType
    ///
    /// Parent Type: `Lookup`
    public struct IssuerType: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String.self),
        .field("label", String?.self),
        .field("description", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCustomerPaymentMethodFragment.IssuerType.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language  label
      public var label: String? { __data["label"] }
      /// In-language description
      public var description: String? { __data["description"] }
    }

    /// Expiration
    ///
    /// Parent Type: `PaymentMethodExpiration`
    public struct Expiration: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PaymentMethodExpiration }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("month", Int?.self),
        .field("year", Int?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCustomerPaymentMethodFragment.Expiration.self
      ] }

      public var month: Int? { __data["month"] }
      public var year: Int? { __data["year"] }
    }

    /// Purpose
    ///
    /// Parent Type: `Lookup`
    public struct Purpose: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String.self),
        .field("label", String?.self),
        .field("description", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCustomerPaymentMethodFragment.Purpose.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language  label
      public var label: String? { __data["label"] }
      /// In-language description
      public var description: String? { __data["description"] }
    }

    /// Cobrand
    ///
    /// Parent Type: `CustomerPaymentMethodCoBrand`
    public struct Cobrand: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPaymentMethodCoBrand }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("issuer", Issuer?.self),
        .field("issuerProduct", IssuerProduct?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCustomerPaymentMethodFragment.Cobrand.self
      ] }

      public var issuer: Issuer? { __data["issuer"] }
      public var issuerProduct: IssuerProduct? { __data["issuerProduct"] }

      /// Cobrand.Issuer
      ///
      /// Parent Type: `Lookup`
      public struct Issuer: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
          .field("label", String?.self),
          .field("description", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCustomerPaymentMethodFragment.Cobrand.Issuer.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language  label
        public var label: String? { __data["label"] }
        /// In-language description
        public var description: String? { __data["description"] }
      }

      /// Cobrand.IssuerProduct
      ///
      /// Parent Type: `Lookup`
      public struct IssuerProduct: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
          .field("label", String?.self),
          .field("description", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCustomerPaymentMethodFragment.Cobrand.IssuerProduct.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language  label
        public var label: String? { __data["label"] }
        /// In-language description
        public var description: String? { __data["description"] }
      }
    }
  }

}
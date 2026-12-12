// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaLoyaltyLookupCreditCardTypesQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaLoyaltyLookupCreditCardTypesQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaLoyaltyLookupCreditCardTypesQuery { lookupCreditCardTypes { __typename label lookups { __typename code label description icon allowedInProfile } } }"#
      ))

    public init() {}

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("lookupCreditCardTypes", LookupCreditCardTypes?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaLoyaltyLookupCreditCardTypesQuery.Data.self
      ] }

      /// List credit card type definitions
      public var lookupCreditCardTypes: LookupCreditCardTypes? { __data["lookupCreditCardTypes"] }

      /// LookupCreditCardTypes
      ///
      /// Parent Type: `CreditCardTypeLookups`
      public struct LookupCreditCardTypes: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CreditCardTypeLookups }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("label", String?.self),
          .field("lookups", [Lookup?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaLoyaltyLookupCreditCardTypesQuery.Data.LookupCreditCardTypes.self
        ] }

        /// Label for lookup type
        public var label: String? { __data["label"] }
        /// List of lookup value details
        public var lookups: [Lookup?]? { __data["lookups"] }

        /// LookupCreditCardTypes.Lookup
        ///
        /// Parent Type: `CreditCardTypeLookup`
        public struct Lookup: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CreditCardTypeLookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("label", String?.self),
            .field("description", String?.self),
            .field("icon", String?.self),
            .field("allowedInProfile", Bool?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaLoyaltyLookupCreditCardTypesQuery.Data.LookupCreditCardTypes.Lookup.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language  label
          public var label: String? { __data["label"] }
          /// In-language description
          public var description: String? { __data["description"] }
          /// Icon displayable for the specific credit card type
          public var icon: String? { __data["icon"] }
          /// Can the specific credit card be stored on a customer's profile?
          public var allowedInProfile: Bool? { __data["allowedInProfile"] }
        }
      }
    }
  }

}
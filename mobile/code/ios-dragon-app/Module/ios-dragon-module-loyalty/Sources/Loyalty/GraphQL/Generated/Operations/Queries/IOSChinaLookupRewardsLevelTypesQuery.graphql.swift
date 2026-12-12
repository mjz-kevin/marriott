// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaLookupRewardsLevelTypesQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaLookupRewardsLevelTypesQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaLookupRewardsLevelTypesQuery { lookupRewardsLevelTypes { __typename lookups { __typename code nightsRequired } } }"#
      ))

    public init() {}

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("lookupRewardsLevelTypes", LookupRewardsLevelTypes?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaLookupRewardsLevelTypesQuery.Data.self
      ] }

      /// List rewards level type definitions
      public var lookupRewardsLevelTypes: LookupRewardsLevelTypes? { __data["lookupRewardsLevelTypes"] }

      /// LookupRewardsLevelTypes
      ///
      /// Parent Type: `RewardLevelTypeLookups`
      public struct LookupRewardsLevelTypes: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardLevelTypeLookups }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("lookups", [Lookup?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaLookupRewardsLevelTypesQuery.Data.LookupRewardsLevelTypes.self
        ] }

        /// List of lookup value details
        public var lookups: [Lookup?]? { __data["lookups"] }

        /// LookupRewardsLevelTypes.Lookup
        ///
        /// Parent Type: `RewardLevelTypeLookup`
        public struct Lookup: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardLevelTypeLookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("nightsRequired", Int?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaLookupRewardsLevelTypesQuery.Data.LookupRewardsLevelTypes.Lookup.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// Number of stay nights required to achieve the specific level
          public var nightsRequired: Int? { __data["nightsRequired"] }
        }
      }
    }
  }

}
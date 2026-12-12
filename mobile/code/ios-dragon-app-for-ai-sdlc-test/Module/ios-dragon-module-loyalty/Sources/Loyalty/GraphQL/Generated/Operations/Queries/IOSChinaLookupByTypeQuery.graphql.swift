// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaLookupByTypeQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaLookupByTypeQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaLookupByTypeQuery($type: LookupType!) { lookupsByType(type: $type) { __typename lookups { __typename code label description enumCode } } }"#
      ))

    public var type: GraphQLEnum<LookupType>

    public init(type: GraphQLEnum<LookupType>) {
      self.type = type
    }

    @_spi(Unsafe) public var __variables: Variables? { ["type": type] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("lookupsByType", LookupsByType?.self, arguments: ["type": .variable("type")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaLookupByTypeQuery.Data.self
      ] }

      /// Retrieve a list of definitions for particular lookup type
      @available(*, deprecated, message: "Use lookups.lookupsByType instead which does not require enum inputs")
      public var lookupsByType: LookupsByType? { __data["lookupsByType"] }

      /// LookupsByType
      ///
      /// Parent Type: `Lookups`
      public struct LookupsByType: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookups }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("lookups", [Lookup?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaLookupByTypeQuery.Data.LookupsByType.self
        ] }

        /// List of lookup value details
        public var lookups: [Lookup?]? { __data["lookups"] }

        /// LookupsByType.Lookup
        ///
        /// Parent Type: `Lookup`
        public struct Lookup: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("label", String?.self),
            .field("description", String?.self),
            .field("enumCode", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaLookupByTypeQuery.Data.LookupsByType.Lookup.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language  label
          public var label: String? { __data["label"] }
          /// In-language description
          public var description: String? { __data["description"] }
          /// The enumeration code for this lookup value
          public var enumCode: String? { __data["enumCode"] }
        }
      }
    }
  }

}
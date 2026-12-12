// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaLookupsByTypeQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaLookupsByTypeQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaLookupsByTypeQuery($types: [LookupType!]!) { lookupsByTypes(types: $types) { __typename label lookups { __typename ...iOSChinaUXLLookupFragment } } }"#,
        fragments: [IOSChinaUXLLookupFragment.self]
      ))

    public var types: [GraphQLEnum<LookupType>]

    public init(types: [GraphQLEnum<LookupType>]) {
      self.types = types
    }

    @_spi(Unsafe) public var __variables: Variables? { ["types": types] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("lookupsByTypes", [LookupsByType?].self, arguments: ["types": .variable("types")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaLookupsByTypeQuery.Data.self
      ] }

      /// Retrieve a list of definitions for lookup types
      public var lookupsByTypes: [LookupsByType?] { __data["lookupsByTypes"] }

      public init(
        lookupsByTypes: [LookupsByType?]
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "lookupsByTypes": lookupsByTypes._fieldData,
        ])
      }

      /// LookupsByType
      ///
      /// Parent Type: `Lookups`
      nonisolated public struct LookupsByType: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookups }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("label", String?.self),
          .field("lookups", [Lookup?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaLookupsByTypeQuery.Data.LookupsByType.self
        ] }

        /// Label for lookup type
        public var label: String? { __data["label"] }
        /// List of lookup value details
        public var lookups: [Lookup?]? { __data["lookups"] }

        public init(
          label: String? = nil,
          lookups: [Lookup?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.Lookups.typename,
            "label": label,
            "lookups": lookups._fieldData,
          ])
        }

        /// LookupsByType.Lookup
        ///
        /// Parent Type: `Lookup`
        nonisolated public struct Lookup: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaUXLLookupFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaLookupsByTypeQuery.Data.LookupsByType.Lookup.self,
            IOSChinaUXLLookupFragment.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language description
          public var description: String? { __data["description"] }
          /// The enumeration code for this lookup value
          public var enumCode: String? { __data["enumCode"] }
          /// In-language  label
          public var label: String? { __data["label"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
          }

          public init(
            code: String,
            description: String? = nil,
            enumCode: String? = nil,
            label: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.Lookup.typename,
              "code": code,
              "description": description,
              "enumCode": enumCode,
              "label": label,
            ])
          }
        }
      }
    }
  }

}
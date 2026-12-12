// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  struct IOSChinaShopSuggestionsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaShopSuggestionsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaShopSuggestionsQuery($query: String!, $sessionId: String) { suggestedPlaces(query: $query, sessionId: $sessionId) { __typename edges { __typename node { __typename placeId description primaryDescription secondaryDescription } } } }"#
      ))

    public var query: String
    public var sessionId: GraphQLNullable<String>

    public init(
      query: String,
      sessionId: GraphQLNullable<String>
    ) {
      self.query = query
      self.sessionId = sessionId
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "query": query,
      "sessionId": sessionId
    ] }

    public struct Data: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("suggestedPlaces", SuggestedPlaces?.self, arguments: [
          "query": .variable("query"),
          "sessionId": .variable("sessionId")
        ]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopSuggestionsQuery.Data.self
      ] }

      /// Find suggested places
      public var suggestedPlaces: SuggestedPlaces? { __data["suggestedPlaces"] }

      public init(
        suggestedPlaces: SuggestedPlaces? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.Query.typename,
          "suggestedPlaces": suggestedPlaces._fieldData,
        ])
      }

      /// SuggestedPlaces
      ///
      /// Parent Type: `SuggestedPlaceConnection`
      public struct SuggestedPlaces: ShopUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.SuggestedPlaceConnection }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("edges", [Edge?].self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaShopSuggestionsQuery.Data.SuggestedPlaces.self
        ] }

        /// The list of Suggested Places wrapped by an edge
        public var edges: [Edge?] { __data["edges"] }

        public init(
          edges: [Edge?]
        ) {
          self.init(unsafelyWithData: [
            "__typename": ShopUXLGraph.Objects.SuggestedPlaceConnection.typename,
            "edges": edges._fieldData,
          ])
        }

        /// SuggestedPlaces.Edge
        ///
        /// Parent Type: `SuggestedPlaceEdge`
        public struct Edge: ShopUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.SuggestedPlaceEdge }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("node", Node?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaShopSuggestionsQuery.Data.SuggestedPlaces.Edge.self
          ] }

          /// Suggested place
          public var node: Node? { __data["node"] }

          public init(
            node: Node? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": ShopUXLGraph.Objects.SuggestedPlaceEdge.typename,
              "node": node._fieldData,
            ])
          }

          /// SuggestedPlaces.Edge.Node
          ///
          /// Parent Type: `SuggestedPlace`
          public struct Node: ShopUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.SuggestedPlace }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("placeId", ShopUXLGraph.ID.self),
              .field("description", String?.self),
              .field("primaryDescription", String?.self),
              .field("secondaryDescription", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaShopSuggestionsQuery.Data.SuggestedPlaces.Edge.Node.self
            ] }

            /// Identifier for this place
            public var placeId: ShopUXLGraph.ID { __data["placeId"] }
            /// Description
            public var description: String? { __data["description"] }
            /// Primary description
            public var primaryDescription: String? { __data["primaryDescription"] }
            /// Secondary description
            public var secondaryDescription: String? { __data["secondaryDescription"] }

            public init(
              placeId: ShopUXLGraph.ID,
              description: String? = nil,
              primaryDescription: String? = nil,
              secondaryDescription: String? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": ShopUXLGraph.Objects.SuggestedPlace.typename,
                "placeId": placeId,
                "description": description,
                "primaryDescription": primaryDescription,
                "secondaryDescription": secondaryDescription,
              ])
            }
          }
        }
      }
    }
  }

}
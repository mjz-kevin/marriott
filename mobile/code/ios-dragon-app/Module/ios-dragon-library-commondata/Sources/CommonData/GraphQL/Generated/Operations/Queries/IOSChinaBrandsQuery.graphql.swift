// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaBrandsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaBrandsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaBrandsQuery { brands { __typename edges { __typename node { __typename id name } } } }"#
      ))

    public init() {}

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("brands", Brands?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaBrandsQuery.Data.self
      ] }

      /// Retrieve data on a list of brands
      public var brands: Brands? { __data["brands"] }

      /// Brands
      ///
      /// Parent Type: `BrandConnection`
      public struct Brands: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.BrandConnection }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("edges", [Edge?].self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaBrandsQuery.Data.Brands.self
        ] }

        public var edges: [Edge?] { __data["edges"] }

        /// Brands.Edge
        ///
        /// Parent Type: `BrandEdge`
        public struct Edge: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.BrandEdge }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("node", Node?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaBrandsQuery.Data.Brands.Edge.self
          ] }

          public var node: Node? { __data["node"] }

          /// Brands.Edge.Node
          ///
          /// Parent Type: `Brand`
          public struct Node: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Brand }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("id", UXLCommonGraph.ID.self),
              .field("name", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaBrandsQuery.Data.Brands.Edge.Node.self
            ] }

            /// Brand identifier
            public var id: UXLCommonGraph.ID { __data["id"] }
            /// The name of the brand
            public var name: String? { __data["name"] }
          }
        }
      }
    }
  }

}
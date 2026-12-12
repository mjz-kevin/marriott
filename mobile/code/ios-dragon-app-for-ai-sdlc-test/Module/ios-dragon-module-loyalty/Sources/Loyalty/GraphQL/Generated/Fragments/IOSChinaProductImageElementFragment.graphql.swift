// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaProductImageElementFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaProductImageElementFragment on ProductImageConnection { __typename edges { __typename node { __typename ...iOSChinaDacImageElementFragment } } description }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("edges", [Edge?]?.self),
      .field("description", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaProductImageElementFragment.self
    ] }

    public var edges: [Edge?]? { __data["edges"] }
    /// Photo gallery lookup description
    public var description: String? { __data["description"] }

    /// Edge
    ///
    /// Parent Type: `ProductImageConnectionEdge`
    public struct Edge: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnectionEdge }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("node", Node?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaProductImageElementFragment.Edge.self
      ] }

      public var node: Node? { __data["node"] }

      /// Edge.Node
      ///
      /// Parent Type: `ProductImage`
      public struct Node: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImage }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaDacImageElementFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaProductImageElementFragment.Edge.Node.self,
          IOSChinaDacImageElementFragment.self
        ] }

        public var imageUrls: ImageUrls? { __data["imageUrls"] }
        public var imageSrc: String? { __data["imageSrc"] }
        public var title: String? { __data["title"] }
        public var alternateDescription: String? { __data["alternateDescription"] }
        public var caption: String? { __data["caption"] }
        public var marketingCaption: String? { __data["marketingCaption"] }
        public var isPrimary: Bool? { __data["isPrimary"] }
        public var isPrimaryArchitectural: Bool? { __data["isPrimaryArchitectural"] }
        public var isPrimaryServices: Bool? { __data["isPrimaryServices"] }
        public var isSecondaryArchitectural: Bool? { __data["isSecondaryArchitectural"] }
        public var isSecondaryServices: Bool? { __data["isSecondaryServices"] }
        /// An array containing the pool codes for this room.
        public var roomPoolCodes: [String] { __data["roomPoolCodes"] }
        /// An array containing the type codes for this room.
        public var roomTypeCodes: [String] { __data["roomTypeCodes"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaDacImageElementFragment: IOSChinaDacImageElementFragment { _toFragment() }
        }

        public typealias ImageUrls = IOSChinaDacImageElementFragment.ImageUrls
      }
    }
  }

}
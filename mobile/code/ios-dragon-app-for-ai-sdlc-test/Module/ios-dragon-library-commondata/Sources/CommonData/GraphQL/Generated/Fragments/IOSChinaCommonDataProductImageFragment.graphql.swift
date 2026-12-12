// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaCommonDataProductImageFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommonDataProductImageFragment on ProductImageConnection { __typename edges { __typename node { __typename ...iOSChinaCommonDataDacImageFragment } } description }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("edges", [Edge?]?.self),
      .field("description", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommonDataProductImageFragment.self
    ] }

    public var edges: [Edge?]? { __data["edges"] }
    /// Photo gallery lookup description
    public var description: String? { __data["description"] }

    /// Edge
    ///
    /// Parent Type: `ProductImageConnectionEdge`
    public struct Edge: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnectionEdge }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("node", Node?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataProductImageFragment.Edge.self
      ] }

      public var node: Node? { __data["node"] }

      /// Edge.Node
      ///
      /// Parent Type: `ProductImage`
      public struct Node: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImage }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaCommonDataDacImageFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommonDataProductImageFragment.Edge.Node.self,
          IOSChinaCommonDataDacImageFragment.self
        ] }

        public var imageUrls: ImageUrls? { __data["imageUrls"] }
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

          public var iOSChinaCommonDataDacImageFragment: IOSChinaCommonDataDacImageFragment { _toFragment() }
        }

        public typealias ImageUrls = IOSChinaCommonDataDacImageFragment.ImageUrls
      }
    }
  }

}
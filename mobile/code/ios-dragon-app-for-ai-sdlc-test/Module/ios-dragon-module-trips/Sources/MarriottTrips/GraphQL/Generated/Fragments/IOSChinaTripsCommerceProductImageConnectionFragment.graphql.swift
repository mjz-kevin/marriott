// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceProductImageConnectionFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceProductImageConnectionFragment on CommerceProductImageConnection { __typename edges { __typename node { __typename ...iOSChinaTripsCommerceProductImageFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceProductImageConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("edges", [Edge?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceProductImageConnectionFragment.self
    ] }

    /// Product image connection edges
    public var edges: [Edge?]? { __data["edges"] }

    /// Edge
    ///
    /// Parent Type: `CommerceProductImageConnectionEdge`
    public struct Edge: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceProductImageConnectionEdge }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("node", Node?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceProductImageConnectionFragment.Edge.self
      ] }

      /// Product image node
      public var node: Node? { __data["node"] }

      /// Edge.Node
      ///
      /// Parent Type: `CommerceProductImage`
      public struct Node: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceProductImage }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceProductImageFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceProductImageConnectionFragment.Edge.Node.self,
          IOSChinaTripsCommerceProductImageFragment.self
        ] }

        /// Different URLs for various aspect ratios of the image
        public var imageUrls: ImageUrls? { __data["imageUrls"] }
        /// Whether the image is the primary image
        public var isPrimary: Bool? { __data["isPrimary"] }
        /// Brief descriptions related to the image
        public var caption: String? { __data["caption"] }
        /// Short description of the information that an image conveys. Usually used for alt tags.
        public var alternateDescription: String? { __data["alternateDescription"] }
        /// Text to help identify specific images
        public var title: String? { __data["title"] }
        /// Description for promotional purposes
        public var marketingCaption: String? { __data["marketingCaption"] }
        /// Whether this is a fallback image
        public var defaultImage: Bool? { __data["defaultImage"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceProductImageFragment: IOSChinaTripsCommerceProductImageFragment { _toFragment() }
        }

        public typealias ImageUrls = IOSChinaTripsCommerceProductImageFragment.ImageUrls
      }
    }
  }

}
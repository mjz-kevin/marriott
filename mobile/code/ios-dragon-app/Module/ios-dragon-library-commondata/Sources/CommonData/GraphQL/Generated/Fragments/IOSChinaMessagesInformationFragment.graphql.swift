// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaMessagesInformationFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaMessagesInformationFragment on PropertyMessageConnection { __typename edges { __typename node { __typename alternateImageText categoryTypes { __typename code description } image text title url } } total }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyMessageConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("edges", [Edge?].self),
      .field("total", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaMessagesInformationFragment.self
    ] }

    public var edges: [Edge?] { __data["edges"] }
    /// Total count of property message connection
    public var total: Int? { __data["total"] }

    /// Edge
    ///
    /// Parent Type: `PropertyMessageEdge`
    public struct Edge: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyMessageEdge }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("node", Node?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMessagesInformationFragment.Edge.self
      ] }

      public var node: Node? { __data["node"] }

      /// Edge.Node
      ///
      /// Parent Type: `PropertyMessage`
      public struct Node: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyMessage }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("alternateImageText", String?.self),
          .field("categoryTypes", [CategoryType?]?.self),
          .field("image", String?.self),
          .field("text", String?.self),
          .field("title", String?.self),
          .field("url", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMessagesInformationFragment.Edge.Node.self
        ] }

        /// Text displayed if image not displayable
        public var alternateImageText: String? { __data["alternateImageText"] }
        /// Categories
        public var categoryTypes: [CategoryType?]? { __data["categoryTypes"] }
        /// Image for this message
        public var image: String? { __data["image"] }
        /// Message text
        public var text: String? { __data["text"] }
        /// Message title
        public var title: String? { __data["title"] }
        /// Web location for message information
        public var url: String? { __data["url"] }

        /// Edge.Node.CategoryType
        ///
        /// Parent Type: `Lookup`
        public struct CategoryType: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMessagesInformationFragment.Edge.Node.CategoryType.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language description
          public var description: String? { __data["description"] }
        }
      }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaAttractionInformationFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaAttractionInformationFragment on Property { __typename attractions { __typename edges { __typename node { __typename id name category { __typename description } url contactInformation { __typename phones } } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("attractions", Attractions?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaAttractionInformationFragment.self
    ] }

    public var attractions: Attractions? { __data["attractions"] }

    /// Attractions
    ///
    /// Parent Type: `AttractionConnection`
    public struct Attractions: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.AttractionConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("edges", [Edge?].self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaAttractionInformationFragment.Attractions.self
      ] }

      public var edges: [Edge?] { __data["edges"] }

      /// Attractions.Edge
      ///
      /// Parent Type: `AttractionEdge`
      public struct Edge: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.AttractionEdge }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("node", Node?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaAttractionInformationFragment.Attractions.Edge.self
        ] }

        public var node: Node? { __data["node"] }

        /// Attractions.Edge.Node
        ///
        /// Parent Type: `Attraction`
        public struct Node: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Attraction }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("id", String?.self),
            .field("name", String?.self),
            .field("category", Category?.self),
            .field("url", String?.self),
            .field("contactInformation", ContactInformation?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAttractionInformationFragment.Attractions.Edge.Node.self
          ] }

          /// Attraction id
          public var id: String? { __data["id"] }
          /// Atttraction name
          public var name: String? { __data["name"] }
          /// Attraction category
          public var category: Category? { __data["category"] }
          /// Attraction website
          public var url: String? { __data["url"] }
          /// Attraction contact information
          public var contactInformation: ContactInformation? { __data["contactInformation"] }

          /// Attractions.Edge.Node.Category
          ///
          /// Parent Type: `Lookup`
          public struct Category: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("description", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaAttractionInformationFragment.Attractions.Edge.Node.Category.self
            ] }

            /// In-language description
            public var description: String? { __data["description"] }
          }

          /// Attractions.Edge.Node.ContactInformation
          ///
          /// Parent Type: `SimpleContactInformation`
          public struct ContactInformation: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SimpleContactInformation }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("phones", [String?]?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaAttractionInformationFragment.Attractions.Edge.Node.ContactInformation.self
            ] }

            /// Phone numbers to contact the property
            public var phones: [String?]? { __data["phones"] }
          }
        }
      }
    }
  }

}
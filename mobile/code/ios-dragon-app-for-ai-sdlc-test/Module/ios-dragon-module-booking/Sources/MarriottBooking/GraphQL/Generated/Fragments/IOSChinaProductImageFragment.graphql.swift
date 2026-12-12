// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaProductImageFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaProductImageFragment on ProductImageConnection { __typename edges { __typename node { __typename ...iOSChinaDacImageFragment } } description }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("edges", [Edge?]?.self),
      .field("description", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaProductImageFragment.self
    ] }

    public var edges: [Edge?]? { __data["edges"] }
    /// Photo gallery lookup description
    public var description: String? { __data["description"] }

    public init(
      edges: [Edge?]? = nil,
      description: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.ProductImageConnection.typename,
        "edges": edges._fieldData,
        "description": description,
      ])
    }

    /// Edge
    ///
    /// Parent Type: `ProductImageConnectionEdge`
    public struct Edge: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnectionEdge }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("node", Node?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaProductImageFragment.Edge.self
      ] }

      public var node: Node? { __data["node"] }

      public init(
        node: Node? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.ProductImageConnectionEdge.typename,
          "node": node._fieldData,
        ])
      }

      /// Edge.Node
      ///
      /// Parent Type: `ProductImage`
      public struct Node: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImage }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaDacImageFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaProductImageFragment.Edge.Node.self,
          IOSChinaDacImageFragment.self
        ] }

        public var imageUrls: ImageUrls? { __data["imageUrls"] }
        public var imageSrc: String? { __data["imageSrc"] }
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
        /// An array containing inventory type codes
        public var inventoryTypeCode: [String?]? { __data["inventoryTypeCode"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaDacImageFragment: IOSChinaDacImageFragment { _toFragment() }
        }

        public init(
          imageUrls: ImageUrls? = nil,
          imageSrc: String? = nil,
          alternateDescription: String? = nil,
          caption: String? = nil,
          marketingCaption: String? = nil,
          isPrimary: Bool? = nil,
          isPrimaryArchitectural: Bool? = nil,
          isPrimaryServices: Bool? = nil,
          isSecondaryArchitectural: Bool? = nil,
          isSecondaryServices: Bool? = nil,
          roomPoolCodes: [String],
          roomTypeCodes: [String],
          inventoryTypeCode: [String?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.ProductImage.typename,
            "imageUrls": imageUrls._fieldData,
            "imageSrc": imageSrc,
            "alternateDescription": alternateDescription,
            "caption": caption,
            "marketingCaption": marketingCaption,
            "isPrimary": isPrimary,
            "isPrimaryArchitectural": isPrimaryArchitectural,
            "isPrimaryServices": isPrimaryServices,
            "isSecondaryArchitectural": isSecondaryArchitectural,
            "isSecondaryServices": isSecondaryServices,
            "roomPoolCodes": roomPoolCodes,
            "roomTypeCodes": roomTypeCodes,
            "inventoryTypeCode": inventoryTypeCode,
          ])
        }

        public typealias ImageUrls = IOSChinaDacImageFragment.ImageUrls
      }
    }
  }

}
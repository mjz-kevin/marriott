// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaDacImageElementFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaDacImageElementFragment on ProductImage { __typename imageUrls { __typename classicHorizontal } imageSrc title alternateDescription caption marketingCaption isPrimary isPrimaryArchitectural isPrimaryServices isSecondaryArchitectural isSecondaryServices roomPoolCodes roomTypeCodes }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImage }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("imageUrls", ImageUrls?.self),
      .field("imageSrc", String?.self),
      .field("title", String?.self),
      .field("alternateDescription", String?.self),
      .field("caption", String?.self),
      .field("marketingCaption", String?.self),
      .field("isPrimary", Bool?.self),
      .field("isPrimaryArchitectural", Bool?.self),
      .field("isPrimaryServices", Bool?.self),
      .field("isSecondaryArchitectural", Bool?.self),
      .field("isSecondaryServices", Bool?.self),
      .field("roomPoolCodes", [String].self),
      .field("roomTypeCodes", [String].self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// ImageUrls
    ///
    /// Parent Type: `ImageRendition`
    public struct ImageUrls: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ImageRendition }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("classicHorizontal", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaDacImageElementFragment.ImageUrls.self
      ] }

      public var classicHorizontal: String? { __data["classicHorizontal"] }
    }
  }

}
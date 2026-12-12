// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct IOSChinaMBoxDacImageFragment: MBoxUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaMBoxDacImageFragment on DCADacImage { __typename imageUrls { __typename classicHorizontal classicVertical deviceSmall featureHorizontal featureVertical flex panoramicHorizontal panoramicVertical square wideHorizontal wideVertical } imageSrc defaultImage title alternateDescription caption marketingCaption isPrimary isPrimaryArchitectural isPrimaryServices isSecondaryArchitectural isSecondaryServices roomPoolCodes roomTypeCodes }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MBoxUXLGraph.Objects.DCADacImage }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("imageUrls", ImageUrls?.self),
      .field("imageSrc", String?.self),
      .field("defaultImage", Bool?.self),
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
      IOSChinaMBoxDacImageFragment.self
    ] }

    public var imageUrls: ImageUrls? { __data["imageUrls"] }
    public var imageSrc: String? { __data["imageSrc"] }
    public var defaultImage: Bool? { __data["defaultImage"] }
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
    /// Parent Type: `DCADacImageRendition`
    public struct ImageUrls: MBoxUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MBoxUXLGraph.Objects.DCADacImageRendition }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("classicHorizontal", String?.self),
        .field("classicVertical", String?.self),
        .field("deviceSmall", String?.self),
        .field("featureHorizontal", String?.self),
        .field("featureVertical", String?.self),
        .field("flex", String?.self),
        .field("panoramicHorizontal", String?.self),
        .field("panoramicVertical", String?.self),
        .field("square", String?.self),
        .field("wideHorizontal", String?.self),
        .field("wideVertical", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMBoxDacImageFragment.ImageUrls.self
      ] }

      public var classicHorizontal: String? { __data["classicHorizontal"] }
      public var classicVertical: String? { __data["classicVertical"] }
      public var deviceSmall: String? { __data["deviceSmall"] }
      public var featureHorizontal: String? { __data["featureHorizontal"] }
      public var featureVertical: String? { __data["featureVertical"] }
      public var flex: String? { __data["flex"] }
      public var panoramicHorizontal: String? { __data["panoramicHorizontal"] }
      public var panoramicVertical: String? { __data["panoramicVertical"] }
      public var square: String? { __data["square"] }
      public var wideHorizontal: String? { __data["wideHorizontal"] }
      public var wideVertical: String? { __data["wideVertical"] }
    }
  }

}
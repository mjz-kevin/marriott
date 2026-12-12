// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaDacImageFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaDacImageFragment on ProductImage { __typename imageUrls { __typename classicHorizontal } imageSrc alternateDescription caption marketingCaption isPrimary isPrimaryArchitectural isPrimaryServices isSecondaryArchitectural isSecondaryServices roomPoolCodes roomTypeCodes inventoryTypeCode }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImage }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("imageUrls", ImageUrls?.self),
      .field("imageSrc", String?.self),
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
      .field("inventoryTypeCode", [String?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// ImageUrls
    ///
    /// Parent Type: `ImageRendition`
    public struct ImageUrls: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ImageRendition }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("classicHorizontal", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaDacImageFragment.ImageUrls.self
      ] }

      public var classicHorizontal: String? { __data["classicHorizontal"] }

      public init(
        classicHorizontal: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.ImageRendition.typename,
          "classicHorizontal": classicHorizontal,
        ])
      }
    }
  }

}
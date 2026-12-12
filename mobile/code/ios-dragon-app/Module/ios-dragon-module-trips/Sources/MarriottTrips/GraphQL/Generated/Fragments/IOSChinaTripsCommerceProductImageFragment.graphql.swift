// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceProductImageFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceProductImageFragment on CommerceProductImage { __typename imageUrls { __typename ...iOSChinaTripsImageRenditionFragment } isPrimary caption alternateDescription title marketingCaption defaultImage }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceProductImage }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("imageUrls", ImageUrls?.self),
      .field("isPrimary", Bool?.self),
      .field("caption", String?.self),
      .field("alternateDescription", String?.self),
      .field("title", String?.self),
      .field("marketingCaption", String?.self),
      .field("defaultImage", Bool?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// ImageUrls
    ///
    /// Parent Type: `ImageRendition`
    public struct ImageUrls: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ImageRendition }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsImageRenditionFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceProductImageFragment.ImageUrls.self,
        IOSChinaTripsImageRenditionFragment.self
      ] }

      public var panoramicHorizontal: String? { __data["panoramicHorizontal"] }
      public var panoramicVertical: String? { __data["panoramicVertical"] }
      public var wideHorizontal: String? { __data["wideHorizontal"] }
      public var wideVertical: String? { __data["wideVertical"] }
      public var featureHorizontal: String? { __data["featureHorizontal"] }
      public var featureVertical: String? { __data["featureVertical"] }
      public var classicHorizontal: String? { __data["classicHorizontal"] }
      public var classicVertical: String? { __data["classicVertical"] }
      public var square: String? { __data["square"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsImageRenditionFragment: IOSChinaTripsImageRenditionFragment { _toFragment() }
      }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsProductImageFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsProductImageFragment on ProductImage { __typename id imageSrc imageUrls { __typename ...iOSChinaTripsImageRenditionFragment } isPrimary propertyId title sortOrder caption }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ProductImage }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID?.self),
      .field("imageSrc", String?.self),
      .field("imageUrls", ImageUrls?.self),
      .field("isPrimary", Bool?.self),
      .field("propertyId", String?.self),
      .field("title", String?.self),
      .field("sortOrder", Int?.self),
      .field("caption", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsProductImageFragment.self
    ] }

    /// id of the asset in DAC (only returned by specific DAC apis)
    /// ex. L2NvbnRlbnQvZGFtL21hcnJpb3R0LWRpZ2l0YWwvbWMvZ2xvYmFsLXByb3BlcnR5LXNoYXJlZC9lbl91cy9waG90by91bmxpbWl0ZWQvYXNzZXRzL21jLXRyb3BpY2FsLXN1bnNldC0zMDc4Mi5qcGc=
    public var id: TripsUXLGraph.ID? { __data["id"] }
    public var imageSrc: String? { __data["imageSrc"] }
    public var imageUrls: ImageUrls? { __data["imageUrls"] }
    public var isPrimary: Bool? { __data["isPrimary"] }
    /// ex. 'SELMM'
    public var propertyId: String? { __data["propertyId"] }
    public var title: String? { __data["title"] }
    public var sortOrder: Int? { __data["sortOrder"] }
    public var caption: String? { __data["caption"] }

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
        IOSChinaTripsProductImageFragment.ImageUrls.self,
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
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct PointsPerNightTagBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment PointsPerNightTagBlockFragment on CNCmsPointsPerNightTagBlock { __typename icon { __typename ...MediaFragment } pointsPerNight id blockName blockType }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPointsPerNightTagBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("icon", Icon?.self),
      .field("pointsPerNight", Double?.self),
      .field("id", String?.self),
      .field("blockName", String?.self),
      .field("blockType", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      PointsPerNightTagBlockFragment.self
    ] }

    public var icon: Icon? { __data["icon"] }
    public var pointsPerNight: Double? { __data["pointsPerNight"] }
    public var id: String? { __data["id"] }
    public var blockName: String? { __data["blockName"] }
    public var blockType: String? { __data["blockType"] }

    public init(
      icon: Icon? = nil,
      pointsPerNight: Double? = nil,
      id: String? = nil,
      blockName: String? = nil,
      blockType: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsPointsPerNightTagBlock.typename,
        "icon": icon._fieldData,
        "pointsPerNight": pointsPerNight,
        "id": id,
        "blockName": blockName,
        "blockType": blockType,
      ])
    }

    /// Icon
    ///
    /// Parent Type: `CNCmsMedia`
    public struct Icon: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMedia }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(MediaFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        PointsPerNightTagBlockFragment.Icon.self,
        MediaFragment.self
      ] }

      public var url: String? { __data["url"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var mediaFragment: MediaFragment { _toFragment() }
      }

      public init(
        url: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsMedia.typename,
          "url": url,
        ])
      }
    }
  }

}
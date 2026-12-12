// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct RegularTagBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment RegularTagBlockFragment on CNCmsRegularTagBlock { __typename icon { __typename ...MediaFragment } text }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsRegularTagBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("icon", Icon?.self),
      .field("text", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      RegularTagBlockFragment.self
    ] }

    public var icon: Icon? { __data["icon"] }
    public var text: String? { __data["text"] }

    public init(
      icon: Icon? = nil,
      text: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsRegularTagBlock.typename,
        "icon": icon._fieldData,
        "text": text,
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
        RegularTagBlockFragment.Icon.self,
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
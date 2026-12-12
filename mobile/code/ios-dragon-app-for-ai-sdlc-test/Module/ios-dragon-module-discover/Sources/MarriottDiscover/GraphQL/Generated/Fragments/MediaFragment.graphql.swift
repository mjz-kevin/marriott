// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MediaFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MediaFragment on CNCmsMedia { __typename url }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMedia }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("url", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MediaFragment.self
    ] }

    public var url: String? { __data["url"] }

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
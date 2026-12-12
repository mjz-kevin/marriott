// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct PageTrackingBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment PageTrackingBlockFragment on CNCmsPageTrackingBlock { __typename pageName id blockName blockType }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPageTrackingBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("pageName", String?.self),
      .field("id", String?.self),
      .field("blockName", String?.self),
      .field("blockType", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      PageTrackingBlockFragment.self
    ] }

    public var pageName: String? { __data["pageName"] }
    public var id: String? { __data["id"] }
    public var blockName: String? { __data["blockName"] }
    public var blockType: String? { __data["blockType"] }

    public init(
      pageName: String? = nil,
      id: String? = nil,
      blockName: String? = nil,
      blockType: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsPageTrackingBlock.typename,
        "pageName": pageName,
        "id": id,
        "blockName": blockName,
        "blockType": blockType,
      ])
    }
  }

}
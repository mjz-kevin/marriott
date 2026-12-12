// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MerchandiseTrackingBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MerchandiseTrackingBlockFragment on CNCmsMerchandiseTrackingBlock { __typename lane type msg }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("lane", String?.self),
      .field("type", String?.self),
      .field("msg", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MerchandiseTrackingBlockFragment.self
    ] }

    public var lane: String? { __data["lane"] }
    public var type: String? { __data["type"] }
    public var msg: String? { __data["msg"] }

    public init(
      lane: String? = nil,
      type: String? = nil,
      msg: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock.typename,
        "lane": lane,
        "type": type,
        "msg": msg,
      ])
    }
  }

}
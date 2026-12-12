// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct PromotionCardBlockCtasFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment PromotionCardBlockCtasFragment on CNCmsPromotionCardBlock_Ctas { __typename text target id }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPromotionCardBlock_Ctas }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("text", String?.self),
      .field("target", String?.self),
      .field("id", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      PromotionCardBlockCtasFragment.self
    ] }

    public var text: String? { __data["text"] }
    public var target: String? { __data["target"] }
    public var id: String? { __data["id"] }

    public init(
      text: String? = nil,
      target: String? = nil,
      id: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsPromotionCardBlock_Ctas.typename,
        "text": text,
        "target": target,
        "id": id,
      ])
    }
  }

}
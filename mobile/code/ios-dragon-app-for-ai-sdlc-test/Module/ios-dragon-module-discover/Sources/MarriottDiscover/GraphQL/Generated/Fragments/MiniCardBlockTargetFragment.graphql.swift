// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MiniCardBlockTargetFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MiniCardBlockTargetFragment on CNCmsMiniCardBlock_Target { __typename type value }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMiniCardBlock_Target }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("type", GraphQLEnum<DiscoverUXLGraph.CNCmsMiniCardBlock_Target_type>?.self),
      .field("value", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MiniCardBlockTargetFragment.self
    ] }

    public var type: GraphQLEnum<DiscoverUXLGraph.CNCmsMiniCardBlock_Target_type>? { __data["type"] }
    public var value: String? { __data["value"] }

    public init(
      type: GraphQLEnum<DiscoverUXLGraph.CNCmsMiniCardBlock_Target_type>? = nil,
      value: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsMiniCardBlock_Target.typename,
        "type": type,
        "value": value,
      ])
    }
  }

}
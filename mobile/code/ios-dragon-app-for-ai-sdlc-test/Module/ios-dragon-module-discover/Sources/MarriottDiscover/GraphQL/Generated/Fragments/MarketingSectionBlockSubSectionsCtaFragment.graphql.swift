// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MarketingSectionBlockSubSectionsCtaFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MarketingSectionBlockSubSectionsCtaFragment on CNCmsMarketingSectionBlock_SubSections_Cta { __typename text target }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock_SubSections_Cta }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("text", String?.self),
      .field("target", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MarketingSectionBlockSubSectionsCtaFragment.self
    ] }

    public var text: String? { __data["text"] }
    public var target: String? { __data["target"] }

    public init(
      text: String? = nil,
      target: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock_SubSections_Cta.typename,
        "text": text,
        "target": target,
      ])
    }
  }

}
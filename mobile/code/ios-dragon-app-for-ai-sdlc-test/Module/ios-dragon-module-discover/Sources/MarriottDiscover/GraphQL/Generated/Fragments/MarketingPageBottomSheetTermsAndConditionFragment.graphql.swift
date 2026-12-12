// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MarketingPageBottomSheetTermsAndConditionFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MarketingPageBottomSheetTermsAndConditionFragment on CNCmsMarketingPage_BottomSheet_TermsAndCondition { __typename title target }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_TermsAndCondition }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("title", String?.self),
      .field("target", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MarketingPageBottomSheetTermsAndConditionFragment.self
    ] }

    public var title: String? { __data["title"] }
    public var target: String? { __data["target"] }

    public init(
      title: String? = nil,
      target: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_TermsAndCondition.typename,
        "title": title,
        "target": target,
      ])
    }
  }

}
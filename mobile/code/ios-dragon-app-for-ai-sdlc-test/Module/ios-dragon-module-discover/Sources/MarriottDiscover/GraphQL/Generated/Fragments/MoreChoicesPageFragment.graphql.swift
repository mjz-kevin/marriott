// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MoreChoicesPageFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MoreChoicesPageFragment on CNCmsMoreChoicesPage { __typename title sections { __typename ...OptionCardBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMoreChoicesPage }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("title", String?.self),
      .field("sections", [Section]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MoreChoicesPageFragment.self
    ] }

    public var title: String? { __data["title"] }
    public var sections: [Section]? { __data["sections"] }

    public init(
      title: String? = nil,
      sections: [Section]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsMoreChoicesPage.typename,
        "title": title,
        "sections": sections._fieldData,
      ])
    }

    /// Section
    ///
    /// Parent Type: `CNCmsMoreChoicesPage_Sections`
    public struct Section: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsMoreChoicesPage_Sections }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsOptionCardBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MoreChoicesPageFragment.Section.self
      ] }

      public var asCNCmsOptionCardBlock: AsCNCmsOptionCardBlock? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Section.AsCNCmsOptionCardBlock
      ///
      /// Parent Type: `CNCmsOptionCardBlock`
      public struct AsCNCmsOptionCardBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = MoreChoicesPageFragment.Section
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsOptionCardBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(OptionCardBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MoreChoicesPageFragment.Section.self,
          MoreChoicesPageFragment.Section.AsCNCmsOptionCardBlock.self,
          OptionCardBlockFragment.self
        ] }

        public var title: String? { __data["title"] }
        public var icon: Icon? { __data["icon"] }
        public var target: String? { __data["target"] }
        public var trackings: [Tracking]? { __data["trackings"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var optionCardBlockFragment: OptionCardBlockFragment { _toFragment() }
        }

        public init(
          title: String? = nil,
          icon: Icon? = nil,
          target: String? = nil,
          trackings: [Tracking]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsOptionCardBlock.typename,
            "title": title,
            "icon": icon._fieldData,
            "target": target,
            "trackings": trackings._fieldData,
          ])
        }

        public typealias Icon = OptionCardBlockFragment.Icon

        public typealias Tracking = OptionCardBlockFragment.Tracking
      }
    }
  }

}
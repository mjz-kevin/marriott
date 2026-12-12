// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct HotelCardBlockHotelCodesFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment HotelCardBlockHotelCodesFragment on CNCmsHotelCardBlock_HotelCodes { __typename code trackings { __typename ...MerchandiseTrackingBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsHotelCardBlock_HotelCodes }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String?.self),
      .field("trackings", [Tracking]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      HotelCardBlockHotelCodesFragment.self
    ] }

    public var code: String? { __data["code"] }
    public var trackings: [Tracking]? { __data["trackings"] }

    public init(
      code: String? = nil,
      trackings: [Tracking]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsHotelCardBlock_HotelCodes.typename,
        "code": code,
        "trackings": trackings._fieldData,
      ])
    }

    /// Tracking
    ///
    /// Parent Type: `CNCmsHotelCardBlock_HotelCodes_Trackings`
    public struct Tracking: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsHotelCardBlock_HotelCodes_Trackings }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsMerchandiseTrackingBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        HotelCardBlockHotelCodesFragment.Tracking.self
      ] }

      public var asCNCmsMerchandiseTrackingBlock: AsCNCmsMerchandiseTrackingBlock? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Tracking.AsCNCmsMerchandiseTrackingBlock
      ///
      /// Parent Type: `CNCmsMerchandiseTrackingBlock`
      public struct AsCNCmsMerchandiseTrackingBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = HotelCardBlockHotelCodesFragment.Tracking
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MerchandiseTrackingBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          HotelCardBlockHotelCodesFragment.Tracking.self,
          HotelCardBlockHotelCodesFragment.Tracking.AsCNCmsMerchandiseTrackingBlock.self,
          MerchandiseTrackingBlockFragment.self
        ] }

        public var lane: String? { __data["lane"] }
        public var type: String? { __data["type"] }
        public var msg: String? { __data["msg"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var merchandiseTrackingBlockFragment: MerchandiseTrackingBlockFragment { _toFragment() }
        }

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
  }

}
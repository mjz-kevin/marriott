// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct HotelCardBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment HotelCardBlockFragment on CNCmsHotelCardBlock { __typename hotelCodes { __typename ...HotelCardBlockHotelCodesFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsHotelCardBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("hotelCodes", [HotelCode]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      HotelCardBlockFragment.self
    ] }

    public var hotelCodes: [HotelCode]? { __data["hotelCodes"] }

    public init(
      hotelCodes: [HotelCode]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsHotelCardBlock.typename,
        "hotelCodes": hotelCodes._fieldData,
      ])
    }

    /// HotelCode
    ///
    /// Parent Type: `CNCmsHotelCardBlock_HotelCodes`
    public struct HotelCode: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsHotelCardBlock_HotelCodes }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(HotelCardBlockHotelCodesFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        HotelCardBlockFragment.HotelCode.self,
        HotelCardBlockHotelCodesFragment.self
      ] }

      public var code: String? { __data["code"] }
      public var trackings: [Tracking]? { __data["trackings"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var hotelCardBlockHotelCodesFragment: HotelCardBlockHotelCodesFragment { _toFragment() }
      }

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

      public typealias Tracking = HotelCardBlockHotelCodesFragment.Tracking
    }
  }

}
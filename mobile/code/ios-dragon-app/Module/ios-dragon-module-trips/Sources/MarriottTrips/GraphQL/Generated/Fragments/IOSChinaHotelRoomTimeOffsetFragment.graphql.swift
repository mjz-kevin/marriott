// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaHotelRoomTimeOffsetFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomTimeOffsetFragment on HotelRoomTimeOffset { __typename offset { __typename ...iOSChinaTripsLookupFragment } time days }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTimeOffset }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("offset", Offset?.self),
      .field("time", String?.self),
      .field("days", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomTimeOffsetFragment.self
    ] }

    /// Time offset type
    public var offset: Offset? { __data["offset"] }
    /// Specific time for timeOffset
    public var time: String? { __data["time"] }
    /// Specific number of days for timeOffset
    public var days: Int? { __data["days"] }

    /// Offset
    ///
    /// Parent Type: `Lookup`
    public struct Offset: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomTimeOffsetFragment.Offset.self,
        IOSChinaTripsLookupFragment.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language  label
      public var label: String? { __data["label"] }
      /// In-language description
      public var description: String? { __data["description"] }
      /// The enumeration code for this lookup value
      public var enumCode: String? { __data["enumCode"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsLookupFragment: IOSChinaTripsLookupFragment { _toFragment() }
      }
    }
  }

}
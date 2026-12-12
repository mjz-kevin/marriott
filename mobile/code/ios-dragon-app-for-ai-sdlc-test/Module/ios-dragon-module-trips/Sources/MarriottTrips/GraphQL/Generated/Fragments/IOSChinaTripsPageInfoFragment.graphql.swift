// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsPageInfoFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsPageInfoFragment on PageInfo { __typename currentOffset hasNextPage hasPreviousPage nextOffset previousOffset }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PageInfo }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("currentOffset", Int?.self),
      .field("hasNextPage", Bool?.self),
      .field("hasPreviousPage", Bool?.self),
      .field("nextOffset", Int?.self),
      .field("previousOffset", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsPageInfoFragment.self
    ] }

    /// When paginating, the current offset for the request.
    public var currentOffset: Int? { __data["currentOffset"] }
    /// When paginating forwards, are there more items?
    public var hasNextPage: Bool? { __data["hasNextPage"] }
    /// When paginating backwards, are there more items?
    public var hasPreviousPage: Bool? { __data["hasPreviousPage"] }
    /// When paginating forwards, the offset to continue.
    public var nextOffset: Int? { __data["nextOffset"] }
    /// When paginating backwards, the offset to continue.
    public var previousOffset: Int? { __data["previousOffset"] }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsDigitalKeyInfoFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsDigitalKeyInfoFragment on HotelOpsDigitalKeyInfo { __typename keyStatus vendor version }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsDigitalKeyInfo }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("keyStatus", GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyInfoStatus>?.self),
      .field("vendor", GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyVendorType>?.self),
      .field("version", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsDigitalKeyInfoFragment.self
    ] }

    /// Information used to track the status of a digital key
    public var keyStatus: GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyInfoStatus>? { __data["keyStatus"] }
    /// Digital key vendor fulfilled the request
    public var vendor: GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyVendorType>? { __data["vendor"] }
    /// Version of the digital key
    public var version: String? { __data["version"] }
  }

}
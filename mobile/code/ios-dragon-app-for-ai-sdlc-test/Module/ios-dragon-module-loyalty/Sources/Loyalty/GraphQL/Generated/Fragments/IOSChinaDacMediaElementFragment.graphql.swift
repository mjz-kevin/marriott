// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaDacMediaElementFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaDacMediaElementFragment on ProductMedia { __typename imageConnection { __typename total ...iOSChinaProductImageElementFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductMedia }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("imageConnection", ImageConnection?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaDacMediaElementFragment.self
    ] }

    public var imageConnection: ImageConnection? { __data["imageConnection"] }

    /// ImageConnection
    ///
    /// Parent Type: `ProductImageConnection`
    public struct ImageConnection: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("total", Int?.self),
        .fragment(IOSChinaProductImageElementFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaDacMediaElementFragment.ImageConnection.self,
        IOSChinaProductImageElementFragment.self
      ] }

      /// Total number of images
      public var total: Int? { __data["total"] }
      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaProductImageElementFragment: IOSChinaProductImageElementFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaProductImageElementFragment.Edge
    }
  }

}
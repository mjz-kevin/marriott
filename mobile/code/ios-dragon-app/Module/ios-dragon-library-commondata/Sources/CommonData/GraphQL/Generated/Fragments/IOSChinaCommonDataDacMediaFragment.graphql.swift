// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaCommonDataDacMediaFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommonDataDacMediaFragment on ProductMedia { __typename imageConnection { __typename total ...iOSChinaCommonDataProductImageFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductMedia }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("imageConnection", ImageConnection?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommonDataDacMediaFragment.self
    ] }

    public var imageConnection: ImageConnection? { __data["imageConnection"] }

    /// ImageConnection
    ///
    /// Parent Type: `ProductImageConnection`
    public struct ImageConnection: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("total", Int?.self),
        .fragment(IOSChinaCommonDataProductImageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataDacMediaFragment.ImageConnection.self,
        IOSChinaCommonDataProductImageFragment.self
      ] }

      /// Total number of images
      public var total: Int? { __data["total"] }
      public var edges: [Edge?]? { __data["edges"] }
      /// Photo gallery lookup description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
      }

      public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
    }
  }

}
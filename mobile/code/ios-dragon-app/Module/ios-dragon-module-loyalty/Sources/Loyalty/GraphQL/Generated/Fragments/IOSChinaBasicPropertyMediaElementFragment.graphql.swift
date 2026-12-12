// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaBasicPropertyMediaElementFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaBasicPropertyMediaElementFragment on Hotel { __typename media { __typename primaryImage { __typename ...iOSChinaProductImageElementFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Hotel }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("media", Media?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaBasicPropertyMediaElementFragment.self
    ] }

    /// Media content for the property
    public var media: Media? { __data["media"] }

    /// Media
    ///
    /// Parent Type: `HotelMediaContent`
    public struct Media: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.HotelMediaContent }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("primaryImage", PrimaryImage?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaBasicPropertyMediaElementFragment.Media.self
      ] }

      /// The primary image of the property from DAC API
      public var primaryImage: PrimaryImage? { __data["primaryImage"] }

      /// Media.PrimaryImage
      ///
      /// Parent Type: `ProductImageConnection`
      public struct PrimaryImage: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaProductImageElementFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaBasicPropertyMediaElementFragment.Media.PrimaryImage.self,
          IOSChinaProductImageElementFragment.self
        ] }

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

}
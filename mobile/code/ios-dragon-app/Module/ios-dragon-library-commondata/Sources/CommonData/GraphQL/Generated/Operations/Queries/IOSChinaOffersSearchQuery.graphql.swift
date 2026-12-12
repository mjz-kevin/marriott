// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaOffersSearchQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaOffersSearchQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaOffersSearchQuery($input: offersSearchInput!, $isMediaFromDac: Boolean!) { offersSearch(input: $input) { __typename edges { __typename node { __typename ...iOSChinaOfferFragment } } status { __typename ...iOSChinaCommonDataResponseStatusFragment } } }"#,
        fragments: [IOSChinaCommonDataResponseStatusFragment.self, IOSChinaOfferFragment.self]
      ))

    public var input: OffersSearchInput
    public var isMediaFromDac: Bool

    public init(
      input: OffersSearchInput,
      isMediaFromDac: Bool
    ) {
      self.input = input
      self.isMediaFromDac = isMediaFromDac
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "input": input,
      "isMediaFromDac": isMediaFromDac
    ] }

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("offersSearch", OffersSearch.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaOffersSearchQuery.Data.self
      ] }

      /// Finds offers based on a set of criteria
      public var offersSearch: OffersSearch { __data["offersSearch"] }

      /// OffersSearch
      ///
      /// Parent Type: `OffersSearchConnection`
      public struct OffersSearch: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.OffersSearchConnection }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("edges", [Edge?].self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaOffersSearchQuery.Data.OffersSearch.self
        ] }

        /// The list of promotional offers wrapped by an edge
        public var edges: [Edge?] { __data["edges"] }
        /// Error or success status
        public var status: [Status?]? { __data["status"] }

        /// OffersSearch.Edge
        ///
        /// Parent Type: `OffersSearchEdge`
        public struct Edge: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.OffersSearchEdge }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("node", Node?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaOffersSearchQuery.Data.OffersSearch.Edge.self
          ] }

          /// the promotional offers shown using a node key
          public var node: Node? { __data["node"] }

          /// OffersSearch.Edge.Node
          ///
          /// Parent Type: `Offer`
          public struct Node: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Offer }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaOfferFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaOffersSearchQuery.Data.OffersSearch.Edge.Node.self,
              IOSChinaOfferFragment.self
            ] }

            /// Offer ID
            public var id: UXLCommonGraph.ID { __data["id"] }
            /// Short description of offer
            public var title: String { __data["title"] }
            /// Category of offer (example Hotel Offer)
            public var offerCategory: String? { __data["offerCategory"] }
            /// From which date can a user start booking this offer
            public var bookingStartDate: UXLCommonGraph.Date? { __data["bookingStartDate"] }
            /// Until which date can a user booking this offer
            public var bookingEndDate: UXLCommonGraph.Date? { __data["bookingEndDate"] }
            /// Number of properties participating in offer
            public var numProperties: Int? { __data["numProperties"] }
            /// DAC Images for offers
            public var media: Media? { __data["media"] }
            /// Pictures for this offer
            @available(*, deprecated, message: "Use media node instead.")
            public var photos: Photos? { __data["photos"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaOfferFragment: IOSChinaOfferFragment { _toFragment() }
            }

            public typealias Media = IOSChinaOfferFragment.Media

            public typealias Photos = IOSChinaOfferFragment.Photos
          }
        }

        /// OffersSearch.Status
        ///
        /// Parent Type: `OffersSearchStatus`
        public struct Status: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Unions.OffersSearchStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaOffersSearchQuery.Data.OffersSearch.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          /// OffersSearch.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: UXLCommonGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaOffersSearchQuery.Data.OffersSearch.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaCommonDataResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaOffersSearchQuery.Data.OffersSearch.Status.self,
              IOSChinaOffersSearchQuery.Data.OffersSearch.Status.AsResponseStatus.self,
              IOSChinaCommonDataResponseStatusFragment.self
            ] }

            /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
            public var code: String { __data["code"] }
            /// httpStatus code like 422
            public var httpStatus: Int? { __data["httpStatus"] }
            /// Errors from MGP domain services
            public var errors: [Error_SelectionSet]? { __data["errors"] }
            /// DTT warnings
            public var warnings: [Warning]? { __data["warnings"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaCommonDataResponseStatusFragment: IOSChinaCommonDataResponseStatusFragment { _toFragment() }
            }

            public typealias Error_SelectionSet = IOSChinaCommonDataResponseStatusFragment.Error_SelectionSet

            public typealias Warning = IOSChinaCommonDataResponseStatusFragment.Warning
          }
        }
      }
    }
  }

}
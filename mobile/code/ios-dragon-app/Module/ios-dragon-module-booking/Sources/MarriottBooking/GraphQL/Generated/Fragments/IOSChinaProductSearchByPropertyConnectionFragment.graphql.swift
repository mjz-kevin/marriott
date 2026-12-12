// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaProductSearchByPropertyConnectionFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaProductSearchByPropertyConnectionFragment on ProductSearchByPropertyConnection { __typename total edges { __typename node { __typename id ...iOSChinaHotelRoomFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductSearchByPropertyConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("total", Int.self),
      .field("edges", [Edge?].self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaProductSearchByPropertyConnectionFragment.self
    ] }

    /// Total number of products found
    public var total: Int { __data["total"] }
    /// Pagination information
    public var edges: [Edge?] { __data["edges"] }

    public init(
      total: Int,
      edges: [Edge?]
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.ProductSearchByPropertyConnection.typename,
        "total": total,
        "edges": edges._fieldData,
      ])
    }

    /// Edge
    ///
    /// Parent Type: `ProductSearchEdge`
    public struct Edge: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductSearchEdge }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("node", Node?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaProductSearchByPropertyConnectionFragment.Edge.self
      ] }

      public var node: Node? { __data["node"] }

      public init(
        node: Node? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.ProductSearchEdge.typename,
          "node": node._fieldData,
        ])
      }

      /// Edge.Node
      ///
      /// Parent Type: `Product`
      public struct Node: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.Product }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("id", BookingUXLGraph.ID.self),
          .inlineFragment(AsHotelRoom.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaProductSearchByPropertyConnectionFragment.Edge.Node.self
        ] }

        /// Product Id
        public var id: BookingUXLGraph.ID { __data["id"] }

        public var asHotelRoom: AsHotelRoom? { _asInlineFragment() }

        public init(
          __typename: String,
          id: BookingUXLGraph.ID
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
            "id": id,
          ])
        }

        /// Edge.Node.AsHotelRoom
        ///
        /// Parent Type: `HotelRoom`
        public struct AsHotelRoom: BookingUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaProductSearchByPropertyConnectionFragment.Edge.Node
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoom }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaHotelRoomFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaProductSearchByPropertyConnectionFragment.Edge.Node.self,
            IOSChinaProductSearchByPropertyConnectionFragment.Edge.Node.AsHotelRoom.self,
            IOSChinaHotelRoomFragment.self
          ] }

          /// Hotel room product Id
          public var id: BookingUXLGraph.ID { __data["id"] }
          /// Hotel room availability attributes
          public var availabilityAttributes: AvailabilityAttributes? { __data["availabilityAttributes"] }
          /// Hotel room total pricing with all rates
          public var totalPricing: TotalPricing? { __data["totalPricing"] }
          /// Hotel room basic information
          public var basicInformation: BasicInformation? { __data["basicInformation"] }
          /// Hotel room rates
          public var rates: Rates? { __data["rates"] }
          /// Hotel Room Details
          public var roomDetails: RoomDetails? { __data["roomDetails"] }
          /// Hotel room attributes, ERS properties only
          public var roomAttributes: [RoomAttribute?]? { __data["roomAttributes"] }
          /// Hotel room rate details
          public var rateDetails: [RateDetail?]? { __data["rateDetails"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaHotelRoomFragment: IOSChinaHotelRoomFragment { _toFragment() }
          }

          public init(
            id: BookingUXLGraph.ID,
            availabilityAttributes: AvailabilityAttributes? = nil,
            totalPricing: TotalPricing? = nil,
            basicInformation: BasicInformation? = nil,
            rates: Rates? = nil,
            roomDetails: RoomDetails? = nil,
            roomAttributes: [RoomAttribute?]? = nil,
            rateDetails: [RateDetail?]? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelRoom.typename,
              "id": id,
              "availabilityAttributes": availabilityAttributes._fieldData,
              "totalPricing": totalPricing._fieldData,
              "basicInformation": basicInformation._fieldData,
              "rates": rates._fieldData,
              "roomDetails": roomDetails._fieldData,
              "roomAttributes": roomAttributes._fieldData,
              "rateDetails": rateDetails._fieldData,
            ])
          }

          public typealias AvailabilityAttributes = IOSChinaHotelRoomFragment.AvailabilityAttributes

          public typealias TotalPricing = IOSChinaHotelRoomFragment.TotalPricing

          public typealias BasicInformation = IOSChinaHotelRoomFragment.BasicInformation

          public typealias Rates = IOSChinaHotelRoomFragment.Rates

          public typealias RoomDetails = IOSChinaHotelRoomFragment.RoomDetails

          public typealias RoomAttribute = IOSChinaHotelRoomFragment.RoomAttribute

          public typealias RateDetail = IOSChinaHotelRoomFragment.RateDetail
        }
      }
    }
  }

}
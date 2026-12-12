// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaGetRoomUpgradeQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGetRoomUpgradeQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGetRoomUpgradeQuery($orderId: ID!, $membersOnly: Boolean, $limit: Int, $offset: Int, $sort: OrderLineItemUpsellSort) { order(id: $orderId) { __typename items { __typename property { __typename ... on Hotel { id basicInformation { __typename ... on HotelBasicInformation { name } } } } upsellConnection( membersOnly: $membersOnly limit: $limit offset: $offset sort: $sort ) { __typename edges { __typename node { __typename roomType { __typename photoGallery { __typename ... on HotelRoomProductImageConnection { edges { __typename node { __typename imageUrls { __typename classicHorizontal } } } } } } basicInformation { __typename type { __typename id } description name representativeRoom membersOnly freeCancellationUntil oldRates } productId rates { __typename rateAmountsByMode { __typename averageNightlyRatePerUnit { __typename amount { __typename ...iOSChinaAmountFieldsFragment } } } rateName } totalPricing { __typename rateAmountsByMode { __typename grandTotal { __typename amount { __typename ...iOSChinaAmountFieldsFragment } } subTotalPerQuantity { __typename amount { __typename ...iOSChinaAmountFieldsFragment } } totalTaxesPerQuantity { __typename amount { __typename ...iOSChinaAmountFieldsFragment } } } } } } } product { __typename ... on HotelRoom { rates { __typename rateAmountsByMode { __typename averageNightlyRatePerUnit { __typename amount { __typename ...iOSChinaAmountFieldsFragment } } } } basicInformation { __typename oldRates roomsAvailable actualRoomsAvailable } availableAddOns { __typename addOns { __typename category { __typename ...iOSChinaCodeDescriptionFieldsFragment } description id status { __typename ...iOSChinaCodeDescriptionFieldsFragment } } } } } addOns { __typename description id category { __typename ...iOSChinaCodeDescriptionFieldsFragment } startDate endDate status { __typename ...iOSChinaCodeDescriptionFieldsFragment } ordinal } } } }"#,
        fragments: [IOSChinaAmountFieldsFragment.self, IOSChinaCodeDescriptionFieldsFragment.self, IOSChinaDttMonetaryAmountFragment.self]
      ))

    public var orderId: ID
    public var membersOnly: GraphQLNullable<Bool>
    public var limit: GraphQLNullable<Int32>
    public var offset: GraphQLNullable<Int32>
    public var sort: GraphQLNullable<OrderLineItemUpsellSort>

    public init(
      orderId: ID,
      membersOnly: GraphQLNullable<Bool>,
      limit: GraphQLNullable<Int32>,
      offset: GraphQLNullable<Int32>,
      sort: GraphQLNullable<OrderLineItemUpsellSort>
    ) {
      self.orderId = orderId
      self.membersOnly = membersOnly
      self.limit = limit
      self.offset = offset
      self.sort = sort
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "orderId": orderId,
      "membersOnly": membersOnly,
      "limit": limit,
      "offset": offset,
      "sort": sort
    ] }

    public struct Data: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("order", Order?.self, arguments: ["id": .variable("orderId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaGetRoomUpgradeQuery.Data.self
      ] }

      /// Retrieve a single order by order ID
      public var order: Order? { __data["order"] }

      public init(
        order: Order? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Query.typename,
          "order": order._fieldData,
        ])
      }

      /// Order
      ///
      /// Parent Type: `Order`
      public struct Order: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Order }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("items", [Item?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGetRoomUpgradeQuery.Data.Order.self
        ] }

        /// Line items attached to trip
        public var items: [Item?]? { __data["items"] }

        public init(
          items: [Item?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.Order.typename,
            "items": items._fieldData,
          ])
        }

        /// Order.Item
        ///
        /// Parent Type: `OrderLineItem`
        public struct Item: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.OrderLineItem }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("property", Property?.self),
            .field("upsellConnection", UpsellConnection?.self, arguments: [
              "membersOnly": .variable("membersOnly"),
              "limit": .variable("limit"),
              "offset": .variable("offset"),
              "sort": .variable("sort")
            ]),
            .field("product", Product?.self),
            .field("addOns", [AddOn?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGetRoomUpgradeQuery.Data.Order.Item.self
          ] }

          /// Associated property
          public var property: Property? { __data["property"] }
          /// Returns products that are upsells to the trip item's held product. membersOnly maps from upsells.basic-information
          public var upsellConnection: UpsellConnection? { __data["upsellConnection"] }
          /// Associated product
          public var product: Product? { __data["product"] }
          /// Add ons included with trip
          public var addOns: [AddOn?]? { __data["addOns"] }

          public init(
            property: Property? = nil,
            upsellConnection: UpsellConnection? = nil,
            product: Product? = nil,
            addOns: [AddOn?]? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.OrderLineItem.typename,
              "property": property._fieldData,
              "upsellConnection": upsellConnection._fieldData,
              "product": product._fieldData,
              "addOns": addOns._fieldData,
            ])
          }

          /// Order.Item.Property
          ///
          /// Parent Type: `Property`
          public struct Property: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.Property }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsHotel.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Property.self
            ] }

            public var asHotel: AsHotel? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Order.Item.Property.AsHotel
            ///
            /// Parent Type: `Hotel`
            public struct AsHotel: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Property
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Hotel }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("id", BookingUXLGraph.ID.self),
                .field("basicInformation", BasicInformation?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Property.self,
                IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Property.AsHotel.self
              ] }

              /// Unique property code
              public var id: BookingUXLGraph.ID { __data["id"] }
              /// Essential information about the property
              public var basicInformation: BasicInformation? { __data["basicInformation"] }

              public init(
                id: BookingUXLGraph.ID,
                basicInformation: BasicInformation? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.Hotel.typename,
                  "id": id,
                  "basicInformation": basicInformation._fieldData,
                ])
              }

              /// Order.Item.Property.AsHotel.BasicInformation
              ///
              /// Parent Type: `PropertyBasicInformation`
              public struct BasicInformation: BookingUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.PropertyBasicInformation }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .inlineFragment(AsHotelBasicInformation.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Property.AsHotel.BasicInformation.self
                ] }

                public var asHotelBasicInformation: AsHotelBasicInformation? { _asInlineFragment() }

                public init(
                  __typename: String
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": __typename,
                  ])
                }

                /// Order.Item.Property.AsHotel.BasicInformation.AsHotelBasicInformation
                ///
                /// Parent Type: `HotelBasicInformation`
                public struct AsHotelBasicInformation: BookingUXLGraph.InlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Property.AsHotel.BasicInformation
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelBasicInformation }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("name", String.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Property.AsHotel.BasicInformation.self,
                    IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Property.AsHotel.BasicInformation.AsHotelBasicInformation.self
                  ] }

                  /// Name of the property
                  public var name: String { __data["name"] }

                  public init(
                    name: String
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": BookingUXLGraph.Objects.HotelBasicInformation.typename,
                      "name": name,
                    ])
                  }
                }
              }
            }
          }

          /// Order.Item.UpsellConnection
          ///
          /// Parent Type: `OrderLineItemUpsellConnection`
          public struct UpsellConnection: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.OrderLineItemUpsellConnection }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("edges", [Edge?].self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.self
            ] }

            public var edges: [Edge?] { __data["edges"] }

            public init(
              edges: [Edge?]
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.OrderLineItemUpsellConnection.typename,
                "edges": edges._fieldData,
              ])
            }

            /// Order.Item.UpsellConnection.Edge
            ///
            /// Parent Type: `OrderLineItemUpsellEdge`
            public struct Edge: BookingUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.OrderLineItemUpsellEdge }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("node", Node?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.self
              ] }

              /// Order line item upsell
              public var node: Node? { __data["node"] }

              public init(
                node: Node? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.OrderLineItemUpsellEdge.typename,
                  "node": node._fieldData,
                ])
              }

              /// Order.Item.UpsellConnection.Edge.Node
              ///
              /// Parent Type: `OrderLineItemUpsell`
              public struct Node: BookingUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.OrderLineItemUpsell }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("roomType", RoomType?.self),
                  .field("basicInformation", BasicInformation?.self),
                  .field("productId", BookingUXLGraph.ID?.self),
                  .field("rates", Rates?.self),
                  .field("totalPricing", TotalPricing?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.self
                ] }

                public var roomType: RoomType? { __data["roomType"] }
                /// Upsell basic information - comes from the underlying product
                public var basicInformation: BasicInformation? { __data["basicInformation"] }
                /// Associated product id
                public var productId: BookingUXLGraph.ID? { __data["productId"] }
                /// Upsell rate details - comes from the underlying product
                public var rates: Rates? { __data["rates"] }
                /// Upsell total pricing details - comes from the underlying product
                public var totalPricing: TotalPricing? { __data["totalPricing"] }

                public init(
                  roomType: RoomType? = nil,
                  basicInformation: BasicInformation? = nil,
                  productId: BookingUXLGraph.ID? = nil,
                  rates: Rates? = nil,
                  totalPricing: TotalPricing? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": BookingUXLGraph.Objects.OrderLineItemUpsell.typename,
                    "roomType": roomType._fieldData,
                    "basicInformation": basicInformation._fieldData,
                    "productId": productId,
                    "rates": rates._fieldData,
                    "totalPricing": totalPricing._fieldData,
                  ])
                }

                /// Order.Item.UpsellConnection.Edge.Node.RoomType
                ///
                /// Parent Type: `PropertyRoomType`
                public struct RoomType: BookingUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PropertyRoomType }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("photoGallery", PhotoGallery?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.RoomType.self
                  ] }

                  /// DAC Images
                  public var photoGallery: PhotoGallery? { __data["photoGallery"] }

                  public init(
                    photoGallery: PhotoGallery? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": BookingUXLGraph.Objects.PropertyRoomType.typename,
                      "photoGallery": photoGallery._fieldData,
                    ])
                  }

                  /// Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery
                  ///
                  /// Parent Type: `PropertyRoomTypePhotoGalleryResponse`
                  public struct PhotoGallery: BookingUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.PropertyRoomTypePhotoGalleryResponse }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .inlineFragment(AsHotelRoomProductImageConnection.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery.self
                    ] }

                    public var asHotelRoomProductImageConnection: AsHotelRoomProductImageConnection? { _asInlineFragment() }

                    public init(
                      __typename: String
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": __typename,
                      ])
                    }

                    /// Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery.AsHotelRoomProductImageConnection
                    ///
                    /// Parent Type: `HotelRoomProductImageConnection`
                    public struct AsHotelRoomProductImageConnection: BookingUXLGraph.InlineFragment {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public typealias RootEntityType = IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery
                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomProductImageConnection }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("edges", [Edge?]?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery.self,
                        IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery.AsHotelRoomProductImageConnection.self
                      ] }

                      /// Product images fetched from DAC
                      public var edges: [Edge?]? { __data["edges"] }

                      public init(
                        edges: [Edge?]? = nil
                      ) {
                        self.init(unsafelyWithData: [
                          "__typename": BookingUXLGraph.Objects.HotelRoomProductImageConnection.typename,
                          "edges": edges._fieldData,
                        ])
                      }

                      /// Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery.AsHotelRoomProductImageConnection.Edge
                      ///
                      /// Parent Type: `ProductImageConnectionEdge`
                      public struct Edge: BookingUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnectionEdge }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("node", Node?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery.AsHotelRoomProductImageConnection.Edge.self
                        ] }

                        public var node: Node? { __data["node"] }

                        public init(
                          node: Node? = nil
                        ) {
                          self.init(unsafelyWithData: [
                            "__typename": BookingUXLGraph.Objects.ProductImageConnectionEdge.typename,
                            "node": node._fieldData,
                          ])
                        }

                        /// Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery.AsHotelRoomProductImageConnection.Edge.Node
                        ///
                        /// Parent Type: `ProductImage`
                        public struct Node: BookingUXLGraph.SelectionSet {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImage }
                          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                            .field("__typename", String.self),
                            .field("imageUrls", ImageUrls?.self),
                          ] }
                          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                            IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery.AsHotelRoomProductImageConnection.Edge.Node.self
                          ] }

                          public var imageUrls: ImageUrls? { __data["imageUrls"] }

                          public init(
                            imageUrls: ImageUrls? = nil
                          ) {
                            self.init(unsafelyWithData: [
                              "__typename": BookingUXLGraph.Objects.ProductImage.typename,
                              "imageUrls": imageUrls._fieldData,
                            ])
                          }

                          /// Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery.AsHotelRoomProductImageConnection.Edge.Node.ImageUrls
                          ///
                          /// Parent Type: `ImageRendition`
                          public struct ImageUrls: BookingUXLGraph.SelectionSet {
                            @_spi(Unsafe) public let __data: DataDict
                            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ImageRendition }
                            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                              .field("__typename", String.self),
                              .field("classicHorizontal", String?.self),
                            ] }
                            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                              IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.RoomType.PhotoGallery.AsHotelRoomProductImageConnection.Edge.Node.ImageUrls.self
                            ] }

                            public var classicHorizontal: String? { __data["classicHorizontal"] }

                            public init(
                              classicHorizontal: String? = nil
                            ) {
                              self.init(unsafelyWithData: [
                                "__typename": BookingUXLGraph.Objects.ImageRendition.typename,
                                "classicHorizontal": classicHorizontal,
                              ])
                            }
                          }
                        }
                      }
                    }
                  }
                }

                /// Order.Item.UpsellConnection.Edge.Node.BasicInformation
                ///
                /// Parent Type: `OrderLineItemUpsellBasicInformation`
                public struct BasicInformation: BookingUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.OrderLineItemUpsellBasicInformation }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("type", Type_SelectionSet?.self),
                    .field("description", String?.self),
                    .field("name", String?.self),
                    .field("representativeRoom", Bool?.self),
                    .field("membersOnly", Bool?.self),
                    .field("freeCancellationUntil", BookingUXLGraph.Timestamp?.self),
                    .field("oldRates", Bool?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.BasicInformation.self
                  ] }

                  /// Upsell Basic Information Type
                  public var type: Type_SelectionSet? { __data["type"] }
                  /// description about room
                  public var description: String? { __data["description"] }
                  /// name
                  public var name: String? { __data["name"] }
                  /// Is representativeRoom
                  public var representativeRoom: Bool? { __data["representativeRoom"] }
                  /// Is membersOnly
                  public var membersOnly: Bool? { __data["membersOnly"] }
                  /// free Cancellation Until When ?
                  public var freeCancellationUntil: BookingUXLGraph.Timestamp? { __data["freeCancellationUntil"] }
                  /// Is oldRates
                  public var oldRates: Bool? { __data["oldRates"] }

                  public init(
                    type: Type_SelectionSet? = nil,
                    description: String? = nil,
                    name: String? = nil,
                    representativeRoom: Bool? = nil,
                    membersOnly: Bool? = nil,
                    freeCancellationUntil: BookingUXLGraph.Timestamp? = nil,
                    oldRates: Bool? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": BookingUXLGraph.Objects.OrderLineItemUpsellBasicInformation.typename,
                      "type": type._fieldData,
                      "description": description,
                      "name": name,
                      "representativeRoom": representativeRoom,
                      "membersOnly": membersOnly,
                      "freeCancellationUntil": freeCancellationUntil,
                      "oldRates": oldRates,
                    ])
                  }

                  /// Order.Item.UpsellConnection.Edge.Node.BasicInformation.Type_SelectionSet
                  ///
                  /// Parent Type: `OrderLineItemUpsellBasicInformationType`
                  public struct Type_SelectionSet: BookingUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.OrderLineItemUpsellBasicInformationType }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("id", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.BasicInformation.Type_SelectionSet.self
                    ] }

                    /// type id
                    public var id: String? { __data["id"] }

                    public init(
                      id: String? = nil
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": BookingUXLGraph.Objects.OrderLineItemUpsellBasicInformationType.typename,
                        "id": id,
                      ])
                    }
                  }
                }

                /// Order.Item.UpsellConnection.Edge.Node.Rates
                ///
                /// Parent Type: `OrderLineItemUpsellRates`
                public struct Rates: BookingUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.OrderLineItemUpsellRates }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("rateAmountsByMode", RateAmountsByMode?.self),
                    .field("rateName", String?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.Rates.self
                  ] }

                  /// Rate details broken down by modes
                  public var rateAmountsByMode: RateAmountsByMode? { __data["rateAmountsByMode"] }
                  /// rate name
                  public var rateName: String? { __data["rateName"] }

                  public init(
                    rateAmountsByMode: RateAmountsByMode? = nil,
                    rateName: String? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": BookingUXLGraph.Objects.OrderLineItemUpsellRates.typename,
                      "rateAmountsByMode": rateAmountsByMode._fieldData,
                      "rateName": rateName,
                    ])
                  }

                  /// Order.Item.UpsellConnection.Edge.Node.Rates.RateAmountsByMode
                  ///
                  /// Parent Type: `OrderLineItemUpsellRatesRateAmountsByMode`
                  public struct RateAmountsByMode: BookingUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.OrderLineItemUpsellRatesRateAmountsByMode }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("averageNightlyRatePerUnit", AverageNightlyRatePerUnit?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.Rates.RateAmountsByMode.self
                    ] }

                    /// Average Nightly Rate Per Unit
                    public var averageNightlyRatePerUnit: AverageNightlyRatePerUnit? { __data["averageNightlyRatePerUnit"] }

                    public init(
                      averageNightlyRatePerUnit: AverageNightlyRatePerUnit? = nil
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": BookingUXLGraph.Objects.OrderLineItemUpsellRatesRateAmountsByMode.typename,
                        "averageNightlyRatePerUnit": averageNightlyRatePerUnit._fieldData,
                      ])
                    }

                    /// Order.Item.UpsellConnection.Edge.Node.Rates.RateAmountsByMode.AverageNightlyRatePerUnit
                    ///
                    /// Parent Type: `RateAmount`
                    public struct AverageNightlyRatePerUnit: BookingUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmount }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("amount", Amount?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.Rates.RateAmountsByMode.AverageNightlyRatePerUnit.self
                      ] }

                      /// Specific value amounts for this rate
                      public var amount: Amount? { __data["amount"] }

                      public init(
                        amount: Amount? = nil
                      ) {
                        self.init(unsafelyWithData: [
                          "__typename": BookingUXLGraph.Objects.RateAmount.typename,
                          "amount": amount._fieldData,
                        ])
                      }

                      /// Order.Item.UpsellConnection.Edge.Node.Rates.RateAmountsByMode.AverageNightlyRatePerUnit.Amount
                      ///
                      /// Parent Type: `MonetaryAmountValues`
                      public struct Amount: BookingUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmountValues }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .fragment(IOSChinaAmountFieldsFragment.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.Rates.RateAmountsByMode.AverageNightlyRatePerUnit.Amount.self,
                          IOSChinaAmountFieldsFragment.self
                        ] }

                        /// Value based on origin
                        public var origin: Origin? { __data["origin"] }
                        /// Value based on locale
                        public var locale: Locale? { __data["locale"] }

                        public struct Fragments: FragmentContainer {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          public var iOSChinaAmountFieldsFragment: IOSChinaAmountFieldsFragment { _toFragment() }
                        }

                        public init(
                          origin: Origin? = nil,
                          locale: Locale? = nil
                        ) {
                          self.init(unsafelyWithData: [
                            "__typename": BookingUXLGraph.Objects.MonetaryAmountValues.typename,
                            "origin": origin._fieldData,
                            "locale": locale._fieldData,
                          ])
                        }

                        public typealias Origin = IOSChinaAmountFieldsFragment.Origin

                        public typealias Locale = IOSChinaAmountFieldsFragment.Locale
                      }
                    }
                  }
                }

                /// Order.Item.UpsellConnection.Edge.Node.TotalPricing
                ///
                /// Parent Type: `OrderLineItemUpsellTotalPricing`
                public struct TotalPricing: BookingUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.OrderLineItemUpsellTotalPricing }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("rateAmountsByMode", RateAmountsByMode?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.TotalPricing.self
                  ] }

                  /// Rate details broken down by modes
                  public var rateAmountsByMode: RateAmountsByMode? { __data["rateAmountsByMode"] }

                  public init(
                    rateAmountsByMode: RateAmountsByMode? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": BookingUXLGraph.Objects.OrderLineItemUpsellTotalPricing.typename,
                      "rateAmountsByMode": rateAmountsByMode._fieldData,
                    ])
                  }

                  /// Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode
                  ///
                  /// Parent Type: `OrderLineItemUpsellTotalPricingRateAmountsByMode`
                  public struct RateAmountsByMode: BookingUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.OrderLineItemUpsellTotalPricingRateAmountsByMode }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("grandTotal", GrandTotal?.self),
                      .field("subTotalPerQuantity", SubTotalPerQuantity?.self),
                      .field("totalTaxesPerQuantity", TotalTaxesPerQuantity?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.self
                    ] }

                    /// Grand Total
                    public var grandTotal: GrandTotal? { __data["grandTotal"] }
                    /// Sub-total for All Rooms
                    public var subTotalPerQuantity: SubTotalPerQuantity? { __data["subTotalPerQuantity"] }
                    /// Total taxes for All Rooms
                    public var totalTaxesPerQuantity: TotalTaxesPerQuantity? { __data["totalTaxesPerQuantity"] }

                    public init(
                      grandTotal: GrandTotal? = nil,
                      subTotalPerQuantity: SubTotalPerQuantity? = nil,
                      totalTaxesPerQuantity: TotalTaxesPerQuantity? = nil
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": BookingUXLGraph.Objects.OrderLineItemUpsellTotalPricingRateAmountsByMode.typename,
                        "grandTotal": grandTotal._fieldData,
                        "subTotalPerQuantity": subTotalPerQuantity._fieldData,
                        "totalTaxesPerQuantity": totalTaxesPerQuantity._fieldData,
                      ])
                    }

                    /// Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.GrandTotal
                    ///
                    /// Parent Type: `RateAmount`
                    public struct GrandTotal: BookingUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmount }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("amount", Amount?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.GrandTotal.self
                      ] }

                      /// Specific value amounts for this rate
                      public var amount: Amount? { __data["amount"] }

                      public init(
                        amount: Amount? = nil
                      ) {
                        self.init(unsafelyWithData: [
                          "__typename": BookingUXLGraph.Objects.RateAmount.typename,
                          "amount": amount._fieldData,
                        ])
                      }

                      /// Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.GrandTotal.Amount
                      ///
                      /// Parent Type: `MonetaryAmountValues`
                      public struct Amount: BookingUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmountValues }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .fragment(IOSChinaAmountFieldsFragment.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.GrandTotal.Amount.self,
                          IOSChinaAmountFieldsFragment.self
                        ] }

                        /// Value based on origin
                        public var origin: Origin? { __data["origin"] }
                        /// Value based on locale
                        public var locale: Locale? { __data["locale"] }

                        public struct Fragments: FragmentContainer {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          public var iOSChinaAmountFieldsFragment: IOSChinaAmountFieldsFragment { _toFragment() }
                        }

                        public init(
                          origin: Origin? = nil,
                          locale: Locale? = nil
                        ) {
                          self.init(unsafelyWithData: [
                            "__typename": BookingUXLGraph.Objects.MonetaryAmountValues.typename,
                            "origin": origin._fieldData,
                            "locale": locale._fieldData,
                          ])
                        }

                        public typealias Origin = IOSChinaAmountFieldsFragment.Origin

                        public typealias Locale = IOSChinaAmountFieldsFragment.Locale
                      }
                    }

                    /// Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.SubTotalPerQuantity
                    ///
                    /// Parent Type: `RateAmount`
                    public struct SubTotalPerQuantity: BookingUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmount }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("amount", Amount?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.SubTotalPerQuantity.self
                      ] }

                      /// Specific value amounts for this rate
                      public var amount: Amount? { __data["amount"] }

                      public init(
                        amount: Amount? = nil
                      ) {
                        self.init(unsafelyWithData: [
                          "__typename": BookingUXLGraph.Objects.RateAmount.typename,
                          "amount": amount._fieldData,
                        ])
                      }

                      /// Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.SubTotalPerQuantity.Amount
                      ///
                      /// Parent Type: `MonetaryAmountValues`
                      public struct Amount: BookingUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmountValues }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .fragment(IOSChinaAmountFieldsFragment.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.SubTotalPerQuantity.Amount.self,
                          IOSChinaAmountFieldsFragment.self
                        ] }

                        /// Value based on origin
                        public var origin: Origin? { __data["origin"] }
                        /// Value based on locale
                        public var locale: Locale? { __data["locale"] }

                        public struct Fragments: FragmentContainer {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          public var iOSChinaAmountFieldsFragment: IOSChinaAmountFieldsFragment { _toFragment() }
                        }

                        public init(
                          origin: Origin? = nil,
                          locale: Locale? = nil
                        ) {
                          self.init(unsafelyWithData: [
                            "__typename": BookingUXLGraph.Objects.MonetaryAmountValues.typename,
                            "origin": origin._fieldData,
                            "locale": locale._fieldData,
                          ])
                        }

                        public typealias Origin = IOSChinaAmountFieldsFragment.Origin

                        public typealias Locale = IOSChinaAmountFieldsFragment.Locale
                      }
                    }

                    /// Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.TotalTaxesPerQuantity
                    ///
                    /// Parent Type: `RateAmount`
                    public struct TotalTaxesPerQuantity: BookingUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmount }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("amount", Amount?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.TotalTaxesPerQuantity.self
                      ] }

                      /// Specific value amounts for this rate
                      public var amount: Amount? { __data["amount"] }

                      public init(
                        amount: Amount? = nil
                      ) {
                        self.init(unsafelyWithData: [
                          "__typename": BookingUXLGraph.Objects.RateAmount.typename,
                          "amount": amount._fieldData,
                        ])
                      }

                      /// Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.TotalTaxesPerQuantity.Amount
                      ///
                      /// Parent Type: `MonetaryAmountValues`
                      public struct Amount: BookingUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmountValues }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .fragment(IOSChinaAmountFieldsFragment.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGetRoomUpgradeQuery.Data.Order.Item.UpsellConnection.Edge.Node.TotalPricing.RateAmountsByMode.TotalTaxesPerQuantity.Amount.self,
                          IOSChinaAmountFieldsFragment.self
                        ] }

                        /// Value based on origin
                        public var origin: Origin? { __data["origin"] }
                        /// Value based on locale
                        public var locale: Locale? { __data["locale"] }

                        public struct Fragments: FragmentContainer {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          public var iOSChinaAmountFieldsFragment: IOSChinaAmountFieldsFragment { _toFragment() }
                        }

                        public init(
                          origin: Origin? = nil,
                          locale: Locale? = nil
                        ) {
                          self.init(unsafelyWithData: [
                            "__typename": BookingUXLGraph.Objects.MonetaryAmountValues.typename,
                            "origin": origin._fieldData,
                            "locale": locale._fieldData,
                          ])
                        }

                        public typealias Origin = IOSChinaAmountFieldsFragment.Origin

                        public typealias Locale = IOSChinaAmountFieldsFragment.Locale
                      }
                    }
                  }
                }
              }
            }
          }

          /// Order.Item.Product
          ///
          /// Parent Type: `Product`
          public struct Product: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.Product }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsHotelRoom.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.self
            ] }

            public var asHotelRoom: AsHotelRoom? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Order.Item.Product.AsHotelRoom
            ///
            /// Parent Type: `HotelRoom`
            public struct AsHotelRoom: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoom }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("rates", Rates?.self),
                .field("basicInformation", BasicInformation?.self),
                .field("availableAddOns", AvailableAddOns?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.self,
                IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.AsHotelRoom.self
              ] }

              /// Hotel room rates
              public var rates: Rates? { __data["rates"] }
              /// Hotel room basic information
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// Hotel room available add ons
              public var availableAddOns: AvailableAddOns? { __data["availableAddOns"] }

              public init(
                rates: Rates? = nil,
                basicInformation: BasicInformation? = nil,
                availableAddOns: AvailableAddOns? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.HotelRoom.typename,
                  "rates": rates._fieldData,
                  "basicInformation": basicInformation._fieldData,
                  "availableAddOns": availableAddOns._fieldData,
                ])
              }

              /// Order.Item.Product.AsHotelRoom.Rates
              ///
              /// Parent Type: `HotelRoomRate`
              public struct Rates: BookingUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRate }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("rateAmountsByMode", RateAmountsByMode?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.AsHotelRoom.Rates.self
                ] }

                /// Rate details broken down by modes
                public var rateAmountsByMode: RateAmountsByMode? { __data["rateAmountsByMode"] }

                public init(
                  rateAmountsByMode: RateAmountsByMode? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": BookingUXLGraph.Objects.HotelRoomRate.typename,
                    "rateAmountsByMode": rateAmountsByMode._fieldData,
                  ])
                }

                /// Order.Item.Product.AsHotelRoom.Rates.RateAmountsByMode
                ///
                /// Parent Type: `HotelRoomRateAmountsByMode`
                public struct RateAmountsByMode: BookingUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateAmountsByMode }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("averageNightlyRatePerUnit", AverageNightlyRatePerUnit?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.AsHotelRoom.Rates.RateAmountsByMode.self
                  ] }

                  /// Average Nightly Rate Per Unit
                  public var averageNightlyRatePerUnit: AverageNightlyRatePerUnit? { __data["averageNightlyRatePerUnit"] }

                  public init(
                    averageNightlyRatePerUnit: AverageNightlyRatePerUnit? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": BookingUXLGraph.Objects.HotelRoomRateAmountsByMode.typename,
                      "averageNightlyRatePerUnit": averageNightlyRatePerUnit._fieldData,
                    ])
                  }

                  /// Order.Item.Product.AsHotelRoom.Rates.RateAmountsByMode.AverageNightlyRatePerUnit
                  ///
                  /// Parent Type: `RateAmount`
                  public struct AverageNightlyRatePerUnit: BookingUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmount }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("amount", Amount?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.AsHotelRoom.Rates.RateAmountsByMode.AverageNightlyRatePerUnit.self
                    ] }

                    /// Specific value amounts for this rate
                    public var amount: Amount? { __data["amount"] }

                    public init(
                      amount: Amount? = nil
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": BookingUXLGraph.Objects.RateAmount.typename,
                        "amount": amount._fieldData,
                      ])
                    }

                    /// Order.Item.Product.AsHotelRoom.Rates.RateAmountsByMode.AverageNightlyRatePerUnit.Amount
                    ///
                    /// Parent Type: `MonetaryAmountValues`
                    public struct Amount: BookingUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmountValues }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .fragment(IOSChinaAmountFieldsFragment.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.AsHotelRoom.Rates.RateAmountsByMode.AverageNightlyRatePerUnit.Amount.self,
                        IOSChinaAmountFieldsFragment.self
                      ] }

                      /// Value based on origin
                      public var origin: Origin? { __data["origin"] }
                      /// Value based on locale
                      public var locale: Locale? { __data["locale"] }

                      public struct Fragments: FragmentContainer {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        public var iOSChinaAmountFieldsFragment: IOSChinaAmountFieldsFragment { _toFragment() }
                      }

                      public init(
                        origin: Origin? = nil,
                        locale: Locale? = nil
                      ) {
                        self.init(unsafelyWithData: [
                          "__typename": BookingUXLGraph.Objects.MonetaryAmountValues.typename,
                          "origin": origin._fieldData,
                          "locale": locale._fieldData,
                        ])
                      }

                      public typealias Origin = IOSChinaAmountFieldsFragment.Origin

                      public typealias Locale = IOSChinaAmountFieldsFragment.Locale
                    }
                  }
                }
              }

              /// Order.Item.Product.AsHotelRoom.BasicInformation
              ///
              /// Parent Type: `HotelRoomBasicInformation`
              public struct BasicInformation: BookingUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomBasicInformation }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("oldRates", Bool?.self),
                  .field("roomsAvailable", Int?.self),
                  .field("actualRoomsAvailable", Int?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.AsHotelRoom.BasicInformation.self
                ] }

                /// Indicates whether the rate is a MARSHA rate
                public var oldRates: Bool? { __data["oldRates"] }
                /// Available Rooms, exists only for ERS
                public var roomsAvailable: Int? { __data["roomsAvailable"] }
                /// Actual Rooms Available, exists only for ERS
                public var actualRoomsAvailable: Int? { __data["actualRoomsAvailable"] }

                public init(
                  oldRates: Bool? = nil,
                  roomsAvailable: Int? = nil,
                  actualRoomsAvailable: Int? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": BookingUXLGraph.Objects.HotelRoomBasicInformation.typename,
                    "oldRates": oldRates,
                    "roomsAvailable": roomsAvailable,
                    "actualRoomsAvailable": actualRoomsAvailable,
                  ])
                }
              }

              /// Order.Item.Product.AsHotelRoom.AvailableAddOns
              ///
              /// Parent Type: `HotelRoomAvailableAddOns`
              public struct AvailableAddOns: BookingUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAvailableAddOns }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("addOns", [AddOn?]?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.AsHotelRoom.AvailableAddOns.self
                ] }

                /// Requested add-ons
                public var addOns: [AddOn?]? { __data["addOns"] }

                public init(
                  addOns: [AddOn?]? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": BookingUXLGraph.Objects.HotelRoomAvailableAddOns.typename,
                    "addOns": addOns._fieldData,
                  ])
                }

                /// Order.Item.Product.AsHotelRoom.AvailableAddOns.AddOn
                ///
                /// Parent Type: `HotelRoomAddOn`
                public struct AddOn: BookingUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAddOn }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("category", Category?.self),
                    .field("description", String?.self),
                    .field("id", String?.self),
                    .field("status", Status?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.AsHotelRoom.AvailableAddOns.AddOn.self
                  ] }

                  /// Add-on category, i.e. kitchen type, bed type, accessibility, etc.
                  public var category: Category? { __data["category"] }
                  /// Description of add-on
                  public var description: String? { __data["description"] }
                  /// String id for add-on
                  public var id: String? { __data["id"] }
                  /// Status of add-on request, i.e. guaranteed, denied, requested, etc.
                  public var status: Status? { __data["status"] }

                  public init(
                    category: Category? = nil,
                    description: String? = nil,
                    id: String? = nil,
                    status: Status? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": BookingUXLGraph.Objects.HotelRoomAddOn.typename,
                      "category": category._fieldData,
                      "description": description,
                      "id": id,
                      "status": status._fieldData,
                    ])
                  }

                  /// Order.Item.Product.AsHotelRoom.AvailableAddOns.AddOn.Category
                  ///
                  /// Parent Type: `Lookup`
                  public struct Category: BookingUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaCodeDescriptionFieldsFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.AsHotelRoom.AvailableAddOns.AddOn.Category.self,
                      IOSChinaCodeDescriptionFieldsFragment.self
                    ] }

                    /// Unique language-independent identifier
                    public var code: String { __data["code"] }
                    /// In-language description
                    public var description: String? { __data["description"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaCodeDescriptionFieldsFragment: IOSChinaCodeDescriptionFieldsFragment { _toFragment() }
                    }

                    public init(
                      code: String,
                      description: String? = nil
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": BookingUXLGraph.Objects.Lookup.typename,
                        "code": code,
                        "description": description,
                      ])
                    }
                  }

                  /// Order.Item.Product.AsHotelRoom.AvailableAddOns.AddOn.Status
                  ///
                  /// Parent Type: `Lookup`
                  public struct Status: BookingUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaCodeDescriptionFieldsFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGetRoomUpgradeQuery.Data.Order.Item.Product.AsHotelRoom.AvailableAddOns.AddOn.Status.self,
                      IOSChinaCodeDescriptionFieldsFragment.self
                    ] }

                    /// Unique language-independent identifier
                    public var code: String { __data["code"] }
                    /// In-language description
                    public var description: String? { __data["description"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaCodeDescriptionFieldsFragment: IOSChinaCodeDescriptionFieldsFragment { _toFragment() }
                    }

                    public init(
                      code: String,
                      description: String? = nil
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": BookingUXLGraph.Objects.Lookup.typename,
                        "code": code,
                        "description": description,
                      ])
                    }
                  }
                }
              }
            }
          }

          /// Order.Item.AddOn
          ///
          /// Parent Type: `LineItemAddOn`
          public struct AddOn: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.LineItemAddOn }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("description", String?.self),
              .field("id", BookingUXLGraph.ID?.self),
              .field("category", Category?.self),
              .field("startDate", BookingUXLGraph.Date?.self),
              .field("endDate", BookingUXLGraph.Date?.self),
              .field("status", Status?.self),
              .field("ordinal", Int?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGetRoomUpgradeQuery.Data.Order.Item.AddOn.self
            ] }

            /// Description about the add-on
            public var description: String? { __data["description"] }
            /// Identifier for the add-on
            public var id: BookingUXLGraph.ID? { __data["id"] }
            /// Category of the add-on, such as pillow, location (high-floor), accessibility (mobility accessible room) etc.,
            public var category: Category? { __data["category"] }
            /// Start date when the specific add-on was requested
            public var startDate: BookingUXLGraph.Date? { __data["startDate"] }
            /// End date when the add-on is no longer needed
            public var endDate: BookingUXLGraph.Date? { __data["endDate"] }
            /// Status displayed to the user on whether the add-on is guaranteed or not-guaranteed and is a request only
            public var status: Status? { __data["status"] }
            /// Ordinal is used to tag an add-on to a specific product
            public var ordinal: Int? { __data["ordinal"] }

            public init(
              description: String? = nil,
              id: BookingUXLGraph.ID? = nil,
              category: Category? = nil,
              startDate: BookingUXLGraph.Date? = nil,
              endDate: BookingUXLGraph.Date? = nil,
              status: Status? = nil,
              ordinal: Int? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.LineItemAddOn.typename,
                "description": description,
                "id": id,
                "category": category._fieldData,
                "startDate": startDate,
                "endDate": endDate,
                "status": status._fieldData,
                "ordinal": ordinal,
              ])
            }

            /// Order.Item.AddOn.Category
            ///
            /// Parent Type: `Lookup`
            public struct Category: BookingUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaCodeDescriptionFieldsFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGetRoomUpgradeQuery.Data.Order.Item.AddOn.Category.self,
                IOSChinaCodeDescriptionFieldsFragment.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaCodeDescriptionFieldsFragment: IOSChinaCodeDescriptionFieldsFragment { _toFragment() }
              }

              public init(
                code: String,
                description: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.Lookup.typename,
                  "code": code,
                  "description": description,
                ])
              }
            }

            /// Order.Item.AddOn.Status
            ///
            /// Parent Type: `Lookup`
            public struct Status: BookingUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaCodeDescriptionFieldsFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGetRoomUpgradeQuery.Data.Order.Item.AddOn.Status.self,
                IOSChinaCodeDescriptionFieldsFragment.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaCodeDescriptionFieldsFragment: IOSChinaCodeDescriptionFieldsFragment { _toFragment() }
              }

              public init(
                code: String,
                description: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.Lookup.typename,
                  "code": code,
                  "description": description,
                ])
              }
            }
          }
        }
      }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension HarnessAppGraph {
  struct HarnessAppGatherTripsQuery: GraphQLQuery {
    public static let operationName: String = "harnessAppGatherTripsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query harnessAppGatherTripsQuery($customerId: ID!, $commerceOrderStatus: CommerceOrderSearchStatusInput!, $sortBy: CommerceOrderByStatusSortOrder = { direction: DESC, field: START_DATE }, $limit: Int = 10, $offset: Int = 0, $guestDeviceId: String) { customer(id: $customerId) { __typename ordersByStatus( statuses: [$commerceOrderStatus] limit: $limit offset: $offset sortBy: $sortBy ) { __typename ... on CommerceOrderConnection { total pageInfo { __typename hasNextPage hasPreviousPage previousOffset currentOffset nextOffset } edges { __typename node { __typename id items { __typename productType { __typename ... on CommerceOrderItemProductTypeHotelRoom { hotelOperations(source: MOBILE, guestDeviceId: $guestDeviceId) { __typename key { __typename guestDeviceId arrivalDate confirmationNumber propertyCode source stayRequestedBy } stay { __typename ... on HotelOpsStay { stayStatus { __typename skipTheDeskStatus reservationStatus } digitalKeyInfo { __typename keyStatus vendor } } } digitalKey { __typename ... on HotelOpsDigitalKeyDetail { key { __typename isEligibleForKeyShare maxSharedDigitalRoomKeys keyShareTokenValidityPeriod status issuedAt expiresAt isKeyLinkedToDevice additionalAccessInformation { __typename name } } } } } } } } status } } } } } }"#
      ))

    public var customerId: ID
    public var commerceOrderStatus: GraphQLEnum<CommerceOrderSearchStatusInput>
    public var sortBy: GraphQLNullable<CommerceOrderByStatusSortOrder>
    public var limit: GraphQLNullable<Int32>
    public var offset: GraphQLNullable<Int32>
    public var guestDeviceId: GraphQLNullable<String>

    public init(
      customerId: ID,
      commerceOrderStatus: GraphQLEnum<CommerceOrderSearchStatusInput>,
      sortBy: GraphQLNullable<CommerceOrderByStatusSortOrder> = .init(
        CommerceOrderByStatusSortOrder(
          direction: .init(.desc),
          field: .init(.startDate)
        )
      ),
      limit: GraphQLNullable<Int32> = 10,
      offset: GraphQLNullable<Int32> = 0,
      guestDeviceId: GraphQLNullable<String>
    ) {
      self.customerId = customerId
      self.commerceOrderStatus = commerceOrderStatus
      self.sortBy = sortBy
      self.limit = limit
      self.offset = offset
      self.guestDeviceId = guestDeviceId
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "customerId": customerId,
      "commerceOrderStatus": commerceOrderStatus,
      "sortBy": sortBy,
      "limit": limit,
      "offset": offset,
      "guestDeviceId": guestDeviceId
    ] }

    public struct Data: HarnessAppGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        HarnessAppGatherTripsQuery.Data.self
      ] }

      /// Retrieve a single customer's full information by ID or from bearer token
      public var customer: Customer { __data["customer"] }

      public init(
        customer: Customer
      ) {
        self.init(unsafelyWithData: [
          "__typename": HarnessAppGraph.Objects.Query.typename,
          "customer": customer._fieldData,
        ])
      }

      /// Customer
      ///
      /// Parent Type: `Customer`
      public struct Customer: HarnessAppGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.Customer }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("ordersByStatus", OrdersByStatus?.self, arguments: [
            "statuses": [.variable("commerceOrderStatus")],
            "limit": .variable("limit"),
            "offset": .variable("offset"),
            "sortBy": .variable("sortBy")
          ]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          HarnessAppGatherTripsQuery.Data.Customer.self
        ] }

        /// Orders (trips) associated with this customer
        public var ordersByStatus: OrdersByStatus? { __data["ordersByStatus"] }

        public init(
          ordersByStatus: OrdersByStatus? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": HarnessAppGraph.Objects.Customer.typename,
            "ordersByStatus": ordersByStatus._fieldData,
          ])
        }

        /// Customer.OrdersByStatus
        ///
        /// Parent Type: `CustomerOrdersByStatusResponse`
        public struct OrdersByStatus: HarnessAppGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Unions.CustomerOrdersByStatusResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsCommerceOrderConnection.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.self
          ] }

          public var asCommerceOrderConnection: AsCommerceOrderConnection? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// Customer.OrdersByStatus.AsCommerceOrderConnection
          ///
          /// Parent Type: `CommerceOrderConnection`
          public struct AsCommerceOrderConnection: HarnessAppGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.CommerceOrderConnection }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("total", Int?.self),
              .field("pageInfo", PageInfo?.self),
              .field("edges", [Edge?].self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.self,
              HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.self
            ] }

            /// Total number of orders found
            public var total: Int? { __data["total"] }
            /// Pagination information
            public var pageInfo: PageInfo? { __data["pageInfo"] }
            /// Commerce order edge
            public var edges: [Edge?] { __data["edges"] }

            public init(
              total: Int? = nil,
              pageInfo: PageInfo? = nil,
              edges: [Edge?]
            ) {
              self.init(unsafelyWithData: [
                "__typename": HarnessAppGraph.Objects.CommerceOrderConnection.typename,
                "total": total,
                "pageInfo": pageInfo._fieldData,
                "edges": edges._fieldData,
              ])
            }

            /// Customer.OrdersByStatus.AsCommerceOrderConnection.PageInfo
            ///
            /// Parent Type: `PageInfo`
            public struct PageInfo: HarnessAppGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.PageInfo }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("hasNextPage", Bool?.self),
                .field("hasPreviousPage", Bool?.self),
                .field("previousOffset", Int?.self),
                .field("currentOffset", Int?.self),
                .field("nextOffset", Int?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.PageInfo.self
              ] }

              /// When paginating forwards, are there more items?
              public var hasNextPage: Bool? { __data["hasNextPage"] }
              /// When paginating backwards, are there more items?
              public var hasPreviousPage: Bool? { __data["hasPreviousPage"] }
              /// When paginating backwards, the offset to continue.
              public var previousOffset: Int? { __data["previousOffset"] }
              /// When paginating, the current offset for the request.
              public var currentOffset: Int? { __data["currentOffset"] }
              /// When paginating forwards, the offset to continue.
              public var nextOffset: Int? { __data["nextOffset"] }

              public init(
                hasNextPage: Bool? = nil,
                hasPreviousPage: Bool? = nil,
                previousOffset: Int? = nil,
                currentOffset: Int? = nil,
                nextOffset: Int? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": HarnessAppGraph.Objects.PageInfo.typename,
                  "hasNextPage": hasNextPage,
                  "hasPreviousPage": hasPreviousPage,
                  "previousOffset": previousOffset,
                  "currentOffset": currentOffset,
                  "nextOffset": nextOffset,
                ])
              }
            }

            /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge
            ///
            /// Parent Type: `CommerceOrderEdge`
            public struct Edge: HarnessAppGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.CommerceOrderEdge }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("node", Node?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.self
              ] }

              /// Order
              public var node: Node? { __data["node"] }

              public init(
                node: Node? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": HarnessAppGraph.Objects.CommerceOrderEdge.typename,
                  "node": node._fieldData,
                ])
              }

              /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node
              ///
              /// Parent Type: `CommerceOrder`
              public struct Node: HarnessAppGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.CommerceOrder }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("id", HarnessAppGraph.ID.self),
                  .field("items", [Item?]?.self),
                  .field("status", GraphQLEnum<HarnessAppGraph.CommerceOrderStatus>?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.self
                ] }

                /// Order ID
                public var id: HarnessAppGraph.ID { __data["id"] }
                /// Line items in the order
                public var items: [Item?]? { __data["items"] }
                /// Status of the order
                public var status: GraphQLEnum<HarnessAppGraph.CommerceOrderStatus>? { __data["status"] }

                public init(
                  id: HarnessAppGraph.ID,
                  items: [Item?]? = nil,
                  status: GraphQLEnum<HarnessAppGraph.CommerceOrderStatus>? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": HarnessAppGraph.Objects.CommerceOrder.typename,
                    "id": id,
                    "items": items._fieldData,
                    "status": status,
                  ])
                }

                /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item
                ///
                /// Parent Type: `CommerceOrderItem`
                public struct Item: HarnessAppGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.CommerceOrderItem }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("productType", ProductType?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.self
                  ] }

                  /// The type of product whether room reservation, insurance, etc
                  public var productType: ProductType? { __data["productType"] }

                  public init(
                    productType: ProductType? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": HarnessAppGraph.Objects.CommerceOrderItem.typename,
                      "productType": productType._fieldData,
                    ])
                  }

                  /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType
                  ///
                  /// Parent Type: `CommerceOrderItemProductType`
                  public struct ProductType: HarnessAppGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Unions.CommerceOrderItemProductType }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .inlineFragment(AsCommerceOrderItemProductTypeHotelRoom.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.self
                    ] }

                    public var asCommerceOrderItemProductTypeHotelRoom: AsCommerceOrderItemProductTypeHotelRoom? { _asInlineFragment() }

                    public init(
                      __typename: String
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": __typename,
                      ])
                    }

                    /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom
                    ///
                    /// Parent Type: `CommerceOrderItemProductTypeHotelRoom`
                    public struct AsCommerceOrderItemProductTypeHotelRoom: HarnessAppGraph.InlineFragment {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public typealias RootEntityType = HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType
                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.CommerceOrderItemProductTypeHotelRoom }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("hotelOperations", HotelOperations?.self, arguments: [
                          "source": "MOBILE",
                          "guestDeviceId": .variable("guestDeviceId")
                        ]),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.self,
                        HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self
                      ] }

                      /// The hotel operations
                      public var hotelOperations: HotelOperations? { __data["hotelOperations"] }

                      public init(
                        hotelOperations: HotelOperations? = nil
                      ) {
                        self.init(unsafelyWithData: [
                          "__typename": HarnessAppGraph.Objects.CommerceOrderItemProductTypeHotelRoom.typename,
                          "hotelOperations": hotelOperations._fieldData,
                        ])
                      }

                      /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations
                      ///
                      /// Parent Type: `CommerceOrderItemProductHotelOps`
                      public struct HotelOperations: HarnessAppGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.CommerceOrderItemProductHotelOps }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("key", Key.self),
                          .field("stay", Stay.self),
                          .field("digitalKey", DigitalKey?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.self
                        ] }

                        /// Composite key for the hotel stay
                        public var key: Key { __data["key"] }
                        /// Stay (trips) associated with the order
                        public var stay: Stay { __data["stay"] }
                        /// Digital key details associated with the order
                        public var digitalKey: DigitalKey? { __data["digitalKey"] }

                        public init(
                          key: Key,
                          stay: Stay,
                          digitalKey: DigitalKey? = nil
                        ) {
                          self.init(unsafelyWithData: [
                            "__typename": HarnessAppGraph.Objects.CommerceOrderItemProductHotelOps.typename,
                            "key": key._fieldData,
                            "stay": stay._fieldData,
                            "digitalKey": digitalKey._fieldData,
                          ])
                        }

                        /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Key
                        ///
                        /// Parent Type: `CommerceOrderItemProductHotelOpsKey`
                        public struct Key: HarnessAppGraph.SelectionSet {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.CommerceOrderItemProductHotelOpsKey }
                          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                            .field("__typename", String.self),
                            .field("guestDeviceId", String?.self),
                            .field("arrivalDate", HarnessAppGraph.Date.self),
                            .field("confirmationNumber", HarnessAppGraph.ID.self),
                            .field("propertyCode", String.self),
                            .field("source", GraphQLEnum<HarnessAppGraph.HotelOpsSourceChannel>.self),
                            .field("stayRequestedBy", String?.self),
                          ] }
                          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                            HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Key.self
                          ] }

                          /// Guest device id
                          public var guestDeviceId: String? { __data["guestDeviceId"] }
                          /// When the reservation begins
                          public var arrivalDate: HarnessAppGraph.Date { __data["arrivalDate"] }
                          /// Number used to look up a reservation
                          public var confirmationNumber: HarnessAppGraph.ID { __data["confirmationNumber"] }
                          /// Unique code assigned to the property
                          public var propertyCode: String { __data["propertyCode"] }
                          /// Source from where the information is provided
                          public var source: GraphQLEnum<HarnessAppGraph.HotelOpsSourceChannel> { __data["source"] }
                          /// Encoded/Encrypted token that represents a valid user. Will be sent to backend as x-requested-by header
                          public var stayRequestedBy: String? { __data["stayRequestedBy"] }

                          public init(
                            guestDeviceId: String? = nil,
                            arrivalDate: HarnessAppGraph.Date,
                            confirmationNumber: HarnessAppGraph.ID,
                            propertyCode: String,
                            source: GraphQLEnum<HarnessAppGraph.HotelOpsSourceChannel>,
                            stayRequestedBy: String? = nil
                          ) {
                            self.init(unsafelyWithData: [
                              "__typename": HarnessAppGraph.Objects.CommerceOrderItemProductHotelOpsKey.typename,
                              "guestDeviceId": guestDeviceId,
                              "arrivalDate": arrivalDate,
                              "confirmationNumber": confirmationNumber,
                              "propertyCode": propertyCode,
                              "source": source,
                              "stayRequestedBy": stayRequestedBy,
                            ])
                          }
                        }

                        /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Stay
                        ///
                        /// Parent Type: `HotelOpsStayResponse`
                        public struct Stay: HarnessAppGraph.SelectionSet {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Unions.HotelOpsStayResponse }
                          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                            .field("__typename", String.self),
                            .inlineFragment(AsHotelOpsStay.self),
                          ] }
                          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                            HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Stay.self
                          ] }

                          public var asHotelOpsStay: AsHotelOpsStay? { _asInlineFragment() }

                          public init(
                            __typename: String
                          ) {
                            self.init(unsafelyWithData: [
                              "__typename": __typename,
                            ])
                          }

                          /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Stay.AsHotelOpsStay
                          ///
                          /// Parent Type: `HotelOpsStay`
                          public struct AsHotelOpsStay: HarnessAppGraph.InlineFragment {
                            @_spi(Unsafe) public let __data: DataDict
                            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                            public typealias RootEntityType = HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Stay
                            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsStay }
                            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                              .field("stayStatus", StayStatus?.self),
                              .field("digitalKeyInfo", DigitalKeyInfo?.self),
                            ] }
                            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                              HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Stay.self,
                              HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Stay.AsHotelOpsStay.self
                            ] }

                            /// Guest stay status for the current stay
                            public var stayStatus: StayStatus? { __data["stayStatus"] }
                            /// Digital key requested information for the current guest stay
                            public var digitalKeyInfo: DigitalKeyInfo? { __data["digitalKeyInfo"] }

                            public init(
                              stayStatus: StayStatus? = nil,
                              digitalKeyInfo: DigitalKeyInfo? = nil
                            ) {
                              self.init(unsafelyWithData: [
                                "__typename": HarnessAppGraph.Objects.HotelOpsStay.typename,
                                "stayStatus": stayStatus._fieldData,
                                "digitalKeyInfo": digitalKeyInfo._fieldData,
                              ])
                            }

                            /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Stay.AsHotelOpsStay.StayStatus
                            ///
                            /// Parent Type: `HotelOpsStayStatus`
                            public struct StayStatus: HarnessAppGraph.SelectionSet {
                              @_spi(Unsafe) public let __data: DataDict
                              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsStayStatus }
                              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                                .field("__typename", String.self),
                                .field("skipTheDeskStatus", GraphQLEnum<HarnessAppGraph.HotelOpsSkipTheDeskStatus>?.self),
                                .field("reservationStatus", GraphQLEnum<HarnessAppGraph.HotelOpsStayReservationStatus>?.self),
                              ] }
                              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                                HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Stay.AsHotelOpsStay.StayStatus.self
                              ] }

                              /// Guest stay status of desk process can be skipped
                              public var skipTheDeskStatus: GraphQLEnum<HarnessAppGraph.HotelOpsSkipTheDeskStatus>? { __data["skipTheDeskStatus"] }
                              /// Guest reservation status
                              public var reservationStatus: GraphQLEnum<HarnessAppGraph.HotelOpsStayReservationStatus>? { __data["reservationStatus"] }

                              public init(
                                skipTheDeskStatus: GraphQLEnum<HarnessAppGraph.HotelOpsSkipTheDeskStatus>? = nil,
                                reservationStatus: GraphQLEnum<HarnessAppGraph.HotelOpsStayReservationStatus>? = nil
                              ) {
                                self.init(unsafelyWithData: [
                                  "__typename": HarnessAppGraph.Objects.HotelOpsStayStatus.typename,
                                  "skipTheDeskStatus": skipTheDeskStatus,
                                  "reservationStatus": reservationStatus,
                                ])
                              }
                            }

                            /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Stay.AsHotelOpsStay.DigitalKeyInfo
                            ///
                            /// Parent Type: `HotelOpsDigitalKeyInfo`
                            public struct DigitalKeyInfo: HarnessAppGraph.SelectionSet {
                              @_spi(Unsafe) public let __data: DataDict
                              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsDigitalKeyInfo }
                              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                                .field("__typename", String.self),
                                .field("keyStatus", GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyInfoStatus>?.self),
                                .field("vendor", GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyVendorType>?.self),
                              ] }
                              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                                HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.Stay.AsHotelOpsStay.DigitalKeyInfo.self
                              ] }

                              /// Information used to track the status of a digital key
                              public var keyStatus: GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyInfoStatus>? { __data["keyStatus"] }
                              /// Digital key vendor fulfilled the request
                              public var vendor: GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyVendorType>? { __data["vendor"] }

                              public init(
                                keyStatus: GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyInfoStatus>? = nil,
                                vendor: GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyVendorType>? = nil
                              ) {
                                self.init(unsafelyWithData: [
                                  "__typename": HarnessAppGraph.Objects.HotelOpsDigitalKeyInfo.typename,
                                  "keyStatus": keyStatus,
                                  "vendor": vendor,
                                ])
                              }
                            }
                          }
                        }

                        /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.DigitalKey
                        ///
                        /// Parent Type: `HotelOpsDigitalKeyResponse`
                        public struct DigitalKey: HarnessAppGraph.SelectionSet {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Unions.HotelOpsDigitalKeyResponse }
                          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                            .field("__typename", String.self),
                            .inlineFragment(AsHotelOpsDigitalKeyDetail.self),
                          ] }
                          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                            HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.DigitalKey.self
                          ] }

                          public var asHotelOpsDigitalKeyDetail: AsHotelOpsDigitalKeyDetail? { _asInlineFragment() }

                          public init(
                            __typename: String
                          ) {
                            self.init(unsafelyWithData: [
                              "__typename": __typename,
                            ])
                          }

                          /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.DigitalKey.AsHotelOpsDigitalKeyDetail
                          ///
                          /// Parent Type: `HotelOpsDigitalKeyDetail`
                          public struct AsHotelOpsDigitalKeyDetail: HarnessAppGraph.InlineFragment {
                            @_spi(Unsafe) public let __data: DataDict
                            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                            public typealias RootEntityType = HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.DigitalKey
                            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsDigitalKeyDetail }
                            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                              .field("key", Key?.self),
                            ] }
                            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                              HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.DigitalKey.self,
                              HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.DigitalKey.AsHotelOpsDigitalKeyDetail.self
                            ] }

                            /// Detail related to digital key
                            public var key: Key? { __data["key"] }

                            public init(
                              key: Key? = nil
                            ) {
                              self.init(unsafelyWithData: [
                                "__typename": HarnessAppGraph.Objects.HotelOpsDigitalKeyDetail.typename,
                                "key": key._fieldData,
                              ])
                            }

                            /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.DigitalKey.AsHotelOpsDigitalKeyDetail.Key
                            ///
                            /// Parent Type: `HotelOpsDigitalKey`
                            public struct Key: HarnessAppGraph.SelectionSet {
                              @_spi(Unsafe) public let __data: DataDict
                              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsDigitalKey }
                              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                                .field("__typename", String.self),
                                .field("isEligibleForKeyShare", Bool?.self),
                                .field("maxSharedDigitalRoomKeys", Int?.self),
                                .field("keyShareTokenValidityPeriod", String?.self),
                                .field("status", GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyStatus>?.self),
                                .field("issuedAt", HarnessAppGraph.DateTime?.self),
                                .field("expiresAt", HarnessAppGraph.DateTime?.self),
                                .field("isKeyLinkedToDevice", Bool?.self),
                                .field("additionalAccessInformation", [AdditionalAccessInformation?]?.self),
                              ] }
                              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                                HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.DigitalKey.AsHotelOpsDigitalKeyDetail.Key.self
                              ] }

                              /// Indicates eligibility for sharing the key.
                              public var isEligibleForKeyShare: Bool? { __data["isEligibleForKeyShare"] }
                              /// The maximum number of digital room keys that can be shared.
                              public var maxSharedDigitalRoomKeys: Int? { __data["maxSharedDigitalRoomKeys"] }
                              /// The duration for which a shared key token remains valid (e.g., “04:00”).
                              public var keyShareTokenValidityPeriod: String? { __data["keyShareTokenValidityPeriod"] }
                              /// Status of the digital key (e.g., authorized, requested, revoked, ready, ready no skip).
                              public var status: GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyStatus>? { __data["status"] }
                              /// Date and time of key issuance.
                              public var issuedAt: HarnessAppGraph.DateTime? { __data["issuedAt"] }
                              /// Expiration date and time of the key.
                              public var expiresAt: HarnessAppGraph.DateTime? { __data["expiresAt"] }
                              /// Indicates whether the key is linked to a specific device.
                              public var isKeyLinkedToDevice: Bool? { __data["isKeyLinkedToDevice"] }
                              /// List of non-room access details (e.g., gym, parking).
                              public var additionalAccessInformation: [AdditionalAccessInformation?]? { __data["additionalAccessInformation"] }

                              public init(
                                isEligibleForKeyShare: Bool? = nil,
                                maxSharedDigitalRoomKeys: Int? = nil,
                                keyShareTokenValidityPeriod: String? = nil,
                                status: GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyStatus>? = nil,
                                issuedAt: HarnessAppGraph.DateTime? = nil,
                                expiresAt: HarnessAppGraph.DateTime? = nil,
                                isKeyLinkedToDevice: Bool? = nil,
                                additionalAccessInformation: [AdditionalAccessInformation?]? = nil
                              ) {
                                self.init(unsafelyWithData: [
                                  "__typename": HarnessAppGraph.Objects.HotelOpsDigitalKey.typename,
                                  "isEligibleForKeyShare": isEligibleForKeyShare,
                                  "maxSharedDigitalRoomKeys": maxSharedDigitalRoomKeys,
                                  "keyShareTokenValidityPeriod": keyShareTokenValidityPeriod,
                                  "status": status,
                                  "issuedAt": issuedAt,
                                  "expiresAt": expiresAt,
                                  "isKeyLinkedToDevice": isKeyLinkedToDevice,
                                  "additionalAccessInformation": additionalAccessInformation._fieldData,
                                ])
                              }

                              /// Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.DigitalKey.AsHotelOpsDigitalKeyDetail.Key.AdditionalAccessInformation
                              ///
                              /// Parent Type: `HotelOpsAdditionalAccessInformation`
                              public struct AdditionalAccessInformation: HarnessAppGraph.SelectionSet {
                                @_spi(Unsafe) public let __data: DataDict
                                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsAdditionalAccessInformation }
                                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                                  .field("__typename", String.self),
                                  .field("name", String?.self),
                                ] }
                                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                                  HarnessAppGatherTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.Edge.Node.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.HotelOperations.DigitalKey.AsHotelOpsDigitalKeyDetail.Key.AdditionalAccessInformation.self
                                ] }

                                /// Description of non-room access (e.g., concierge, fitness center, gym, parking, lounge).
                                public var name: String? { __data["name"] }

                                public init(
                                  name: String? = nil
                                ) {
                                  self.init(unsafelyWithData: [
                                    "__typename": HarnessAppGraph.Objects.HotelOpsAdditionalAccessInformation.typename,
                                    "name": name,
                                  ])
                                }
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

}
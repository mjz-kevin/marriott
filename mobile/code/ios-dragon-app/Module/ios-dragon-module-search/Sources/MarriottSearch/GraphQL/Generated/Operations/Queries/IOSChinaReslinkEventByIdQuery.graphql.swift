// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  struct IOSChinaReslinkEventByIdQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaReslinkEventByIdQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaReslinkEventByIdQuery($input: GroupsGetReslinkEventByIdInput!, $groupReslink: Boolean!) { sales { __typename groupSales { __typename reslinkEventById(input: $input) { __typename ... on GroupsReslinkGuestEventRecord { id isActive startDate reslinkType eventCustomLinks { __typename link name } eventDescription eventName endDate customImageURLs { __typename link name } hotelGroupEventDetails { __typename groupBlockCode @include(if: $groupReslink) inventoryTypeCodes corporateCode overriddenEventStartDate overriddenMaxOccupancy overriddenEventEndDate groupEventDetails { __typename groupBlock { __typename propertyId sourceCRS groupContract { __typename pricePlans { __typename priceGridDetails { __typename amountRules { __typename inventoryTypes { __typename amountValue { __typename currencyCode numberOfDecimals value } code ratePlanCode rateModeCode computationTypeEnum } } } } derivedFields { __typename isHousingProtected } releaseInventory { __typename releaseInfo { __typename date } } timespans { __typename end start } } } } } } } } } }"#
      ))

    public var input: GroupsGetReslinkEventByIdInput
    public var groupReslink: Bool

    public init(
      input: GroupsGetReslinkEventByIdInput,
      groupReslink: Bool
    ) {
      self.input = input
      self.groupReslink = groupReslink
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "input": input,
      "groupReslink": groupReslink
    ] }

    public struct Data: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("sales", Sales.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaReslinkEventByIdQuery.Data.self
      ] }

      public var sales: Sales { __data["sales"] }

      public init(
        sales: Sales
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.Query.typename,
          "sales": sales._fieldData,
        ])
      }

      /// Sales
      ///
      /// Parent Type: `SalesQuery`
      public struct Sales: ShopUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.SalesQuery }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("groupSales", GroupSales.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaReslinkEventByIdQuery.Data.Sales.self
        ] }

        public var groupSales: GroupSales { __data["groupSales"] }

        public init(
          groupSales: GroupSales
        ) {
          self.init(unsafelyWithData: [
            "__typename": ShopUXLGraph.Objects.SalesQuery.typename,
            "groupSales": groupSales._fieldData,
          ])
        }

        /// Sales.GroupSales
        ///
        /// Parent Type: `GroupSalesQuery`
        public struct GroupSales: ShopUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupSalesQuery }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("reslinkEventById", ReslinkEventById.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.self
          ] }

          /// get reslink event by event Id
          public var reslinkEventById: ReslinkEventById { __data["reslinkEventById"] }

          public init(
            reslinkEventById: ReslinkEventById
          ) {
            self.init(unsafelyWithData: [
              "__typename": ShopUXLGraph.Objects.GroupSalesQuery.typename,
              "reslinkEventById": reslinkEventById._fieldData,
            ])
          }

          /// Sales.GroupSales.ReslinkEventById
          ///
          /// Parent Type: `GroupsGetReslinkEventByIdResponse`
          public struct ReslinkEventById: ShopUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Unions.GroupsGetReslinkEventByIdResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsGroupsReslinkGuestEventRecord.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.self
            ] }

            public var asGroupsReslinkGuestEventRecord: AsGroupsReslinkGuestEventRecord? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord
            ///
            /// Parent Type: `GroupsReslinkGuestEventRecord`
            public struct AsGroupsReslinkGuestEventRecord: ShopUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsReslinkGuestEventRecord }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("id", ShopUXLGraph.ID?.self),
                .field("isActive", Bool?.self),
                .field("startDate", ShopUXLGraph.Date?.self),
                .field("reslinkType", GraphQLEnum<ShopUXLGraph.GroupsReslinkEventType>?.self),
                .field("eventCustomLinks", [EventCustomLink].self),
                .field("eventDescription", String?.self),
                .field("eventName", String?.self),
                .field("endDate", ShopUXLGraph.Date?.self),
                .field("customImageURLs", [CustomImageURL].self),
                .field("hotelGroupEventDetails", [HotelGroupEventDetail].self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.self,
                IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.self
              ] }

              /// Identifier of the reslink event
              public var id: ShopUXLGraph.ID? { __data["id"] }
              /// Is the event still active
              public var isActive: Bool? { __data["isActive"] }
              /// Event start date
              public var startDate: ShopUXLGraph.Date? { __data["startDate"] }
              /// Type of reslink GRP/CORP
              public var reslinkType: GraphQLEnum<ShopUXLGraph.GroupsReslinkEventType>? { __data["reslinkType"] }
              /// Event name with link provided in the form data
              public var eventCustomLinks: [EventCustomLink] { __data["eventCustomLinks"] }
              /// Event description
              public var eventDescription: String? { __data["eventDescription"] }
              /// Event name
              public var eventName: String? { __data["eventName"] }
              /// Event end date
              public var endDate: ShopUXLGraph.Date? { __data["endDate"] }
              /// List of images uploaded while reslink creation
              public var customImageURLs: [CustomImageURL] { __data["customImageURLs"] }
              /// list of details for each hotel's group event
              /// that has been added to the reslink
              public var hotelGroupEventDetails: [HotelGroupEventDetail] { __data["hotelGroupEventDetails"] }

              public init(
                id: ShopUXLGraph.ID? = nil,
                isActive: Bool? = nil,
                startDate: ShopUXLGraph.Date? = nil,
                reslinkType: GraphQLEnum<ShopUXLGraph.GroupsReslinkEventType>? = nil,
                eventCustomLinks: [EventCustomLink],
                eventDescription: String? = nil,
                eventName: String? = nil,
                endDate: ShopUXLGraph.Date? = nil,
                customImageURLs: [CustomImageURL],
                hotelGroupEventDetails: [HotelGroupEventDetail]
              ) {
                self.init(unsafelyWithData: [
                  "__typename": ShopUXLGraph.Objects.GroupsReslinkGuestEventRecord.typename,
                  "id": id,
                  "isActive": isActive,
                  "startDate": startDate,
                  "reslinkType": reslinkType,
                  "eventCustomLinks": eventCustomLinks._fieldData,
                  "eventDescription": eventDescription,
                  "eventName": eventName,
                  "endDate": endDate,
                  "customImageURLs": customImageURLs._fieldData,
                  "hotelGroupEventDetails": hotelGroupEventDetails._fieldData,
                ])
              }

              /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.EventCustomLink
              ///
              /// Parent Type: `GroupsReslinkEventCustomLink`
              public struct EventCustomLink: ShopUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsReslinkEventCustomLink }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("link", String?.self),
                  .field("name", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.EventCustomLink.self
                ] }

                /// Event URL
                public var link: String? { __data["link"] }
                /// Event name
                public var name: String? { __data["name"] }

                public init(
                  link: String? = nil,
                  name: String? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": ShopUXLGraph.Objects.GroupsReslinkEventCustomLink.typename,
                    "link": link,
                    "name": name,
                  ])
                }
              }

              /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.CustomImageURL
              ///
              /// Parent Type: `GroupsReslinkEventCustomLink`
              public struct CustomImageURL: ShopUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsReslinkEventCustomLink }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("link", String?.self),
                  .field("name", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.CustomImageURL.self
                ] }

                /// Event URL
                public var link: String? { __data["link"] }
                /// Event name
                public var name: String? { __data["name"] }

                public init(
                  link: String? = nil,
                  name: String? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": ShopUXLGraph.Objects.GroupsReslinkEventCustomLink.typename,
                    "link": link,
                    "name": name,
                  ])
                }
              }

              /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail
              ///
              /// Parent Type: `GroupsReslinkGuestHotelGroupEventDetails`
              public struct HotelGroupEventDetail: ShopUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsReslinkGuestHotelGroupEventDetails }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("inventoryTypeCodes", [String]?.self),
                  .field("corporateCode", String?.self),
                  .field("overriddenEventStartDate", ShopUXLGraph.Date?.self),
                  .field("overriddenMaxOccupancy", String?.self),
                  .field("overriddenEventEndDate", ShopUXLGraph.Date?.self),
                  .field("groupEventDetails", GroupEventDetails?.self),
                  .include(if: "groupReslink", .field("groupBlockCode", String?.self)),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.self
                ] }

                /// stored list of MARSHA combo value of mini-hotel code + rate program code
                /// for group events that represent a single rate for a given inventory type.
                /// These codes represent the options available to book for
                /// someone using the reslink to book for this specific group event for
                /// properties on MARSHA.
                /// MARSHA-ONLY field, empty for ACRS properties.
                /// example: "AAMAAMA"
                public var groupBlockCode: String? { __data["groupBlockCode"] }
                /// stored list of inventory type codes for a given group event that represent
                /// a single rate for a given inventory type in ACRS.
                /// These codes represent the options available to book for
                /// someone using the reslink to book for this specific group event for
                /// properties on ACRS.
                /// MARSHA example: ["GENR", "DBDB"]
                /// ACRS example: ["GENR", "DBDB"]
                public var inventoryTypeCodes: [String]? { __data["inventoryTypeCodes"] }
                /// stored corporate code for corp group events
                public var corporateCode: String? { __data["corporateCode"] }
                /// stored user-edited / overridden group event start date/ arrival date
                public var overriddenEventStartDate: ShopUXLGraph.Date? { __data["overriddenEventStartDate"] }
                /// stored user-edited / overridden maximum occupancy
                public var overriddenMaxOccupancy: String? { __data["overriddenMaxOccupancy"] }
                /// stored user-edited / overridden group event end date/ departure date
                public var overriddenEventEndDate: ShopUXLGraph.Date? { __data["overriddenEventEndDate"] }
                /// details of the group event that the reslink is for.
                /// This needs to be fetched separately if requested.
                public var groupEventDetails: GroupEventDetails? { __data["groupEventDetails"] }

                public init(
                  groupBlockCode: String? = nil,
                  inventoryTypeCodes: [String]? = nil,
                  corporateCode: String? = nil,
                  overriddenEventStartDate: ShopUXLGraph.Date? = nil,
                  overriddenMaxOccupancy: String? = nil,
                  overriddenEventEndDate: ShopUXLGraph.Date? = nil,
                  groupEventDetails: GroupEventDetails? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": ShopUXLGraph.Objects.GroupsReslinkGuestHotelGroupEventDetails.typename,
                    "groupBlockCode": groupBlockCode,
                    "inventoryTypeCodes": inventoryTypeCodes,
                    "corporateCode": corporateCode,
                    "overriddenEventStartDate": overriddenEventStartDate,
                    "overriddenMaxOccupancy": overriddenMaxOccupancy,
                    "overriddenEventEndDate": overriddenEventEndDate,
                    "groupEventDetails": groupEventDetails._fieldData,
                  ])
                }

                /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails
                ///
                /// Parent Type: `GroupsReslinkGuestGroupEventDetails`
                public struct GroupEventDetails: ShopUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsReslinkGuestGroupEventDetails }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("groupBlock", GroupBlock?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.self
                  ] }

                  public var groupBlock: GroupBlock? { __data["groupBlock"] }

                  public init(
                    groupBlock: GroupBlock? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": ShopUXLGraph.Objects.GroupsReslinkGuestGroupEventDetails.typename,
                      "groupBlock": groupBlock._fieldData,
                    ])
                  }

                  /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock
                  ///
                  /// Parent Type: `GroupsGroupEventGroupBlock`
                  public struct GroupBlock: ShopUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsGroupEventGroupBlock }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("propertyId", ShopUXLGraph.ID.self),
                      .field("sourceCRS", String?.self),
                      .field("groupContract", GroupContract?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.self
                    ] }

                    /// Identifier of the property hosting the group event (example: NYCMQ).
                    /// Sourced directly from FAR so no additional orchestration is required.
                    public var propertyId: ShopUXLGraph.ID { __data["propertyId"] }
                    /// Source CRS Systems MARSHA or ACRS
                    public var sourceCRS: String? { __data["sourceCRS"] }
                    public var groupContract: GroupContract? { __data["groupContract"] }

                    public init(
                      propertyId: ShopUXLGraph.ID,
                      sourceCRS: String? = nil,
                      groupContract: GroupContract? = nil
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": ShopUXLGraph.Objects.GroupsGroupEventGroupBlock.typename,
                        "propertyId": propertyId,
                        "sourceCRS": sourceCRS,
                        "groupContract": groupContract._fieldData,
                      ])
                    }

                    /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract
                    ///
                    /// Parent Type: `GroupsGroupBlockGroupContract`
                    public struct GroupContract: ShopUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsGroupBlockGroupContract }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("pricePlans", [PricePlan].self),
                        .field("derivedFields", DerivedFields?.self),
                        .field("releaseInventory", ReleaseInventory.self),
                        .field("timespans", [Timespan]?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.self
                      ] }

                      /// price plans describing the rates for the group event's
                      /// various inventory types (products)
                      public var pricePlans: [PricePlan] { __data["pricePlans"] }
                      /// Fields derived by formatting service data for easier client consumption
                      public var derivedFields: DerivedFields? { __data["derivedFields"] }
                      /// advance booking restrictions
                      public var releaseInventory: ReleaseInventory { __data["releaseInventory"] }
                      /// timespans of the group event.
                      /// For ACRS, there is only 1 time span per group event
                      /// For MARSHA, a group event can have several timespans
                      public var timespans: [Timespan]? { __data["timespans"] }

                      public init(
                        pricePlans: [PricePlan],
                        derivedFields: DerivedFields? = nil,
                        releaseInventory: ReleaseInventory,
                        timespans: [Timespan]? = nil
                      ) {
                        self.init(unsafelyWithData: [
                          "__typename": ShopUXLGraph.Objects.GroupsGroupBlockGroupContract.typename,
                          "pricePlans": pricePlans._fieldData,
                          "derivedFields": derivedFields._fieldData,
                          "releaseInventory": releaseInventory._fieldData,
                          "timespans": timespans._fieldData,
                        ])
                      }

                      /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.PricePlan
                      ///
                      /// Parent Type: `GroupsGroupContractPricePlan`
                      public struct PricePlan: ShopUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsGroupContractPricePlan }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("priceGridDetails", PriceGridDetails?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.PricePlan.self
                        ] }

                        public var priceGridDetails: PriceGridDetails? { __data["priceGridDetails"] }

                        public init(
                          priceGridDetails: PriceGridDetails? = nil
                        ) {
                          self.init(unsafelyWithData: [
                            "__typename": ShopUXLGraph.Objects.GroupsGroupContractPricePlan.typename,
                            "priceGridDetails": priceGridDetails._fieldData,
                          ])
                        }

                        /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.PricePlan.PriceGridDetails
                        ///
                        /// Parent Type: `GroupsPricePlanPriceGridDetails`
                        public struct PriceGridDetails: ShopUXLGraph.SelectionSet {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsPricePlanPriceGridDetails }
                          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                            .field("__typename", String.self),
                            .field("amountRules", [AmountRule].self),
                          ] }
                          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                            IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.PricePlan.PriceGridDetails.self
                          ] }

                          public var amountRules: [AmountRule] { __data["amountRules"] }

                          public init(
                            amountRules: [AmountRule]
                          ) {
                            self.init(unsafelyWithData: [
                              "__typename": ShopUXLGraph.Objects.GroupsPricePlanPriceGridDetails.typename,
                              "amountRules": amountRules._fieldData,
                            ])
                          }

                          /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.PricePlan.PriceGridDetails.AmountRule
                          ///
                          /// Parent Type: `GroupsPriceGridDetailsAmountRule`
                          public struct AmountRule: ShopUXLGraph.SelectionSet {
                            @_spi(Unsafe) public let __data: DataDict
                            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsPriceGridDetailsAmountRule }
                            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                              .field("__typename", String.self),
                              .field("inventoryTypes", [InventoryType].self),
                            ] }
                            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                              IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.PricePlan.PriceGridDetails.AmountRule.self
                            ] }

                            /// The specific amount rules for each inventory type of the group event
                            /// for the time span of this amount rule
                            public var inventoryTypes: [InventoryType] { __data["inventoryTypes"] }

                            public init(
                              inventoryTypes: [InventoryType]
                            ) {
                              self.init(unsafelyWithData: [
                                "__typename": ShopUXLGraph.Objects.GroupsPriceGridDetailsAmountRule.typename,
                                "inventoryTypes": inventoryTypes._fieldData,
                              ])
                            }

                            /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.PricePlan.PriceGridDetails.AmountRule.InventoryType
                            ///
                            /// Parent Type: `GroupsAmountRuleInventoryType`
                            public struct InventoryType: ShopUXLGraph.SelectionSet {
                              @_spi(Unsafe) public let __data: DataDict
                              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsAmountRuleInventoryType }
                              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                                .field("__typename", String.self),
                                .field("amountValue", AmountValue?.self),
                                .field("code", String?.self),
                                .field("ratePlanCode", String?.self),
                                .field("rateModeCode", GraphQLEnum<ShopUXLGraph.GroupsRateMode>?.self),
                                .field("computationTypeEnum", GraphQLEnum<ShopUXLGraph.GroupsInventoryTypeComputationType>?.self),
                              ] }
                              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                                IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.PricePlan.PriceGridDetails.AmountRule.InventoryType.self
                              ] }

                              /// The cost of the inventory type at the specified computationType
                              public var amountValue: AmountValue? { __data["amountValue"] }
                              /// inventory type code
                              /// examples: "STDR", "DBDB", "GENR"
                              public var code: String? { __data["code"] }
                              /// MARSHA rate program code for this inventory type
                              /// MARSHA-ONLY field, null for ACRS properties
                              /// example: "DT1A"
                              public var ratePlanCode: String? { __data["ratePlanCode"] }
                              /// MARSHA-ONLY field, null for ACRS properties
                              /// MARSHA example: "base-rate"
                              /// ACRS semi equivalent is inventoryType.computationTypeEnum
                              /// ACRS example: "Flat", "AmountAdd", "AmountOff", etc.
                              public var rateModeCode: GraphQLEnum<ShopUXLGraph.GroupsRateMode>? { __data["rateModeCode"] }
                              /// Indicates how the amount rule's value is used for the
                              /// amount computation
                              public var computationTypeEnum: GraphQLEnum<ShopUXLGraph.GroupsInventoryTypeComputationType>? { __data["computationTypeEnum"] }

                              public init(
                                amountValue: AmountValue? = nil,
                                code: String? = nil,
                                ratePlanCode: String? = nil,
                                rateModeCode: GraphQLEnum<ShopUXLGraph.GroupsRateMode>? = nil,
                                computationTypeEnum: GraphQLEnum<ShopUXLGraph.GroupsInventoryTypeComputationType>? = nil
                              ) {
                                self.init(unsafelyWithData: [
                                  "__typename": ShopUXLGraph.Objects.GroupsAmountRuleInventoryType.typename,
                                  "amountValue": amountValue._fieldData,
                                  "code": code,
                                  "ratePlanCode": ratePlanCode,
                                  "rateModeCode": rateModeCode,
                                  "computationTypeEnum": computationTypeEnum,
                                ])
                              }

                              /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.PricePlan.PriceGridDetails.AmountRule.InventoryType.AmountValue
                              ///
                              /// Parent Type: `GroupsInventoryTypeAmountValue`
                              public struct AmountValue: ShopUXLGraph.SelectionSet {
                                @_spi(Unsafe) public let __data: DataDict
                                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsInventoryTypeAmountValue }
                                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                                  .field("__typename", String.self),
                                  .field("currencyCode", String?.self),
                                  .field("numberOfDecimals", Int?.self),
                                  .field("value", Int?.self),
                                ] }
                                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                                  IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.PricePlan.PriceGridDetails.AmountRule.InventoryType.AmountValue.self
                                ] }

                                /// example: "USD"
                                public var currencyCode: String? { __data["currencyCode"] }
                                /// example: 2 resulting in an amount of 100.00 USD
                                public var numberOfDecimals: Int? { __data["numberOfDecimals"] }
                                /// example: 10000
                                public var value: Int? { __data["value"] }

                                public init(
                                  currencyCode: String? = nil,
                                  numberOfDecimals: Int? = nil,
                                  value: Int? = nil
                                ) {
                                  self.init(unsafelyWithData: [
                                    "__typename": ShopUXLGraph.Objects.GroupsInventoryTypeAmountValue.typename,
                                    "currencyCode": currencyCode,
                                    "numberOfDecimals": numberOfDecimals,
                                    "value": value,
                                  ])
                                }
                              }
                            }
                          }
                        }
                      }

                      /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.DerivedFields
                      ///
                      /// Parent Type: `GroupsGroupContractDerivedFields`
                      public struct DerivedFields: ShopUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsGroupContractDerivedFields }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("isHousingProtected", Bool?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.DerivedFields.self
                        ] }

                        /// derived from housingStatusInd
                        public var isHousingProtected: Bool? { __data["isHousingProtected"] }

                        public init(
                          isHousingProtected: Bool? = nil
                        ) {
                          self.init(unsafelyWithData: [
                            "__typename": ShopUXLGraph.Objects.GroupsGroupContractDerivedFields.typename,
                            "isHousingProtected": isHousingProtected,
                          ])
                        }
                      }

                      /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.ReleaseInventory
                      ///
                      /// Parent Type: `GroupsGroupContractGroupReleaseInventory`
                      public struct ReleaseInventory: ShopUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsGroupContractGroupReleaseInventory }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("releaseInfo", ReleaseInfo?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.ReleaseInventory.self
                        ] }

                        /// date range of the restriction
                        public var releaseInfo: ReleaseInfo? { __data["releaseInfo"] }

                        public init(
                          releaseInfo: ReleaseInfo? = nil
                        ) {
                          self.init(unsafelyWithData: [
                            "__typename": ShopUXLGraph.Objects.GroupsGroupContractGroupReleaseInventory.typename,
                            "releaseInfo": releaseInfo._fieldData,
                          ])
                        }

                        /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.ReleaseInventory.ReleaseInfo
                        ///
                        /// Parent Type: `GroupsInventoryReleaseInfo`
                        public struct ReleaseInfo: ShopUXLGraph.SelectionSet {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsInventoryReleaseInfo }
                          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                            .field("__typename", String.self),
                            .field("date", ShopUXLGraph.Date?.self),
                          ] }
                          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                            IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.ReleaseInventory.ReleaseInfo.self
                          ] }

                          /// date range of the restriction
                          public var date: ShopUXLGraph.Date? { __data["date"] }

                          public init(
                            date: ShopUXLGraph.Date? = nil
                          ) {
                            self.init(unsafelyWithData: [
                              "__typename": ShopUXLGraph.Objects.GroupsInventoryReleaseInfo.typename,
                              "date": date,
                            ])
                          }
                        }
                      }

                      /// Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.Timespan
                      ///
                      /// Parent Type: `GroupsGroupContractTimeSpan`
                      public struct Timespan: ShopUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.GroupsGroupContractTimeSpan }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("end", ShopUXLGraph.Date?.self),
                          .field("start", ShopUXLGraph.Date?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail.GroupEventDetails.GroupBlock.GroupContract.Timespan.self
                        ] }

                        public var end: ShopUXLGraph.Date? { __data["end"] }
                        public var start: ShopUXLGraph.Date? { __data["start"] }

                        public init(
                          end: ShopUXLGraph.Date? = nil,
                          start: ShopUXLGraph.Date? = nil
                        ) {
                          self.init(unsafelyWithData: [
                            "__typename": ShopUXLGraph.Objects.GroupsGroupContractTimeSpan.typename,
                            "end": end,
                            "start": start,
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
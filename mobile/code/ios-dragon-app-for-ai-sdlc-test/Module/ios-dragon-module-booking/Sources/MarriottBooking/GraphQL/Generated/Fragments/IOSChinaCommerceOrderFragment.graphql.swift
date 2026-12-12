// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceOrderFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceOrderFragment on CommerceOrder { __typename id orderRevisionNumber totalPricing { __typename grandTotal { __typename ...iOSChinaDttMonetaryAmountFragment } } redemptionDetail { __typename totalPoints totalNumberOfFreeNights } items { __typename id basicInformation { __typename confirmationNumber } nuaInformation { __typename nuaEligibilityStatus { __typename eligibleForNuaUpgrade edges { __typename node { __typename id } } } } itemCategory { __typename ...iOSChinaLookupFragment } totalPricing { __typename grandTotal { __typename ...iOSChinaDttMonetaryAmountFragment } } redemptionDetail { __typename totalPoints totalNumberOfFreeNights } reservationRevisionNumber requestedBy quantity cartLineItemId } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrder }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", BookingUXLGraph.ID.self),
      .field("orderRevisionNumber", Int?.self),
      .field("totalPricing", TotalPricing?.self),
      .field("redemptionDetail", RedemptionDetail?.self),
      .field("items", [Item?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommerceOrderFragment.self
    ] }

    /// Order ID
    public var id: BookingUXLGraph.ID { __data["id"] }
    /// This field shows how many times the order has been updated, starts with 1, this has to be provided in update order request, so that order can validate if modification is being done on latest data
    public var orderRevisionNumber: Int? { __data["orderRevisionNumber"] }
    /// Total pricing of order
    public var totalPricing: TotalPricing? { __data["totalPricing"] }
    /// Redemption information for a points transaction
    public var redemptionDetail: RedemptionDetail? { __data["redemptionDetail"] }
    /// Line items in the order
    public var items: [Item?]? { __data["items"] }

    public init(
      id: BookingUXLGraph.ID,
      orderRevisionNumber: Int? = nil,
      totalPricing: TotalPricing? = nil,
      redemptionDetail: RedemptionDetail? = nil,
      items: [Item?]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.CommerceOrder.typename,
        "id": id,
        "orderRevisionNumber": orderRevisionNumber,
        "totalPricing": totalPricing._fieldData,
        "redemptionDetail": redemptionDetail._fieldData,
        "items": items._fieldData,
      ])
    }

    /// TotalPricing
    ///
    /// Parent Type: `CommerceOrderTotalPricing`
    public struct TotalPricing: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrderTotalPricing }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("grandTotal", GrandTotal?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceOrderFragment.TotalPricing.self
      ] }

      /// Price of order with taxes and fees
      public var grandTotal: GrandTotal? { __data["grandTotal"] }

      public init(
        grandTotal: GrandTotal? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceOrderTotalPricing.typename,
          "grandTotal": grandTotal._fieldData,
        ])
      }

      /// TotalPricing.GrandTotal
      ///
      /// Parent Type: `MonetaryAmount`
      public struct GrandTotal: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaDttMonetaryAmountFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceOrderFragment.TotalPricing.GrandTotal.self,
          IOSChinaDttMonetaryAmountFragment.self
        ] }

        /// Big Value
        public var amount: BookingUXLGraph.BigInt? { __data["amount"] }
        /// Currency for the value
        public var currency: String { __data["currency"] }
        /// Number of decimal points to apply to the value
        public var decimalPoint: Int? { __data["decimalPoint"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaDttMonetaryAmountFragment: IOSChinaDttMonetaryAmountFragment { _toFragment() }
        }

        public init(
          amount: BookingUXLGraph.BigInt? = nil,
          currency: String,
          decimalPoint: Int? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.MonetaryAmount.typename,
            "amount": amount,
            "currency": currency,
            "decimalPoint": decimalPoint,
          ])
        }
      }
    }

    /// RedemptionDetail
    ///
    /// Parent Type: `CommerceOrderRedemptionDetail`
    public struct RedemptionDetail: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrderRedemptionDetail }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("totalPoints", BookingUXLGraph.BigInt?.self),
        .field("totalNumberOfFreeNights", Int?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceOrderFragment.RedemptionDetail.self
      ] }

      /// Total number of points for the reservation
      public var totalPoints: BookingUXLGraph.BigInt? { __data["totalPoints"] }
      /// Total number of free nights
      public var totalNumberOfFreeNights: Int? { __data["totalNumberOfFreeNights"] }

      public init(
        totalPoints: BookingUXLGraph.BigInt? = nil,
        totalNumberOfFreeNights: Int? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceOrderRedemptionDetail.typename,
          "totalPoints": totalPoints,
          "totalNumberOfFreeNights": totalNumberOfFreeNights,
        ])
      }
    }

    /// Item
    ///
    /// Parent Type: `CommerceOrderItem`
    public struct Item: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrderItem }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", BookingUXLGraph.ID.self),
        .field("basicInformation", BasicInformation?.self),
        .field("nuaInformation", NuaInformation?.self),
        .field("itemCategory", ItemCategory?.self),
        .field("totalPricing", TotalPricing?.self),
        .field("redemptionDetail", RedemptionDetail?.self),
        .field("reservationRevisionNumber", Int?.self),
        .field("requestedBy", String?.self),
        .field("quantity", Int?.self),
        .field("cartLineItemId", BookingUXLGraph.ID?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceOrderFragment.Item.self
      ] }

      /// Identifier for this order line item
      public var id: BookingUXLGraph.ID { __data["id"] }
      /// Basic Information for item
      public var basicInformation: BasicInformation? { __data["basicInformation"] }
      /// NUA Information for this confirmation number
      public var nuaInformation: NuaInformation? { __data["nuaInformation"] }
      /// Item type, i.e. reservations-sleeping-rooms
      public var itemCategory: ItemCategory? { __data["itemCategory"] }
      /// Total pricing of order line item
      public var totalPricing: TotalPricing? { __data["totalPricing"] }
      /// Redemption data for a single room
      public var redemptionDetail: RedemptionDetail? { __data["redemptionDetail"] }
      /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
      public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
      /// Encoded token that represents a valid non-signed-in user.
      /// This is usually retrieved as part of the four factor lookup.
      /// Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// Item quantity
      public var quantity: Int? { __data["quantity"] }
      /// Identifier of the cart line item associated with this order line item
      public var cartLineItemId: BookingUXLGraph.ID? { __data["cartLineItemId"] }

      public init(
        id: BookingUXLGraph.ID,
        basicInformation: BasicInformation? = nil,
        nuaInformation: NuaInformation? = nil,
        itemCategory: ItemCategory? = nil,
        totalPricing: TotalPricing? = nil,
        redemptionDetail: RedemptionDetail? = nil,
        reservationRevisionNumber: Int? = nil,
        requestedBy: String? = nil,
        quantity: Int? = nil,
        cartLineItemId: BookingUXLGraph.ID? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceOrderItem.typename,
          "id": id,
          "basicInformation": basicInformation._fieldData,
          "nuaInformation": nuaInformation._fieldData,
          "itemCategory": itemCategory._fieldData,
          "totalPricing": totalPricing._fieldData,
          "redemptionDetail": redemptionDetail._fieldData,
          "reservationRevisionNumber": reservationRevisionNumber,
          "requestedBy": requestedBy,
          "quantity": quantity,
          "cartLineItemId": cartLineItemId,
        ])
      }

      /// Item.BasicInformation
      ///
      /// Parent Type: `CommerceOrderItemBasicInformation`
      public struct BasicInformation: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrderItemBasicInformation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("confirmationNumber", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceOrderFragment.Item.BasicInformation.self
        ] }

        /// Marriott confirmation number for room reservation
        public var confirmationNumber: String? { __data["confirmationNumber"] }

        public init(
          confirmationNumber: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceOrderItemBasicInformation.typename,
            "confirmationNumber": confirmationNumber,
          ])
        }
      }

      /// Item.NuaInformation
      ///
      /// Parent Type: `CommerceOrderItemNuaInformation`
      public struct NuaInformation: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrderItemNuaInformation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("nuaEligibilityStatus", NuaEligibilityStatus?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceOrderFragment.Item.NuaInformation.self
        ] }

        /// NUA Eligibility Status for this confirmation number
        public var nuaEligibilityStatus: NuaEligibilityStatus? { __data["nuaEligibilityStatus"] }

        public init(
          nuaEligibilityStatus: NuaEligibilityStatus? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceOrderItemNuaInformation.typename,
            "nuaEligibilityStatus": nuaEligibilityStatus._fieldData,
          ])
        }

        /// Item.NuaInformation.NuaEligibilityStatus
        ///
        /// Parent Type: `NuaEligibilityStatusConnection`
        public struct NuaEligibilityStatus: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.NuaEligibilityStatusConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("eligibleForNuaUpgrade", Bool?.self),
            .field("edges", [Edge?].self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceOrderFragment.Item.NuaInformation.NuaEligibilityStatus.self
          ] }

          /// whether eligible for Nua upgrade
          public var eligibleForNuaUpgrade: Bool? { __data["eligibleForNuaUpgrade"] }
          /// NUA eligible room types connection
          public var edges: [Edge?] { __data["edges"] }

          public init(
            eligibleForNuaUpgrade: Bool? = nil,
            edges: [Edge?]
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.NuaEligibilityStatusConnection.typename,
              "eligibleForNuaUpgrade": eligibleForNuaUpgrade,
              "edges": edges._fieldData,
            ])
          }

          /// Item.NuaInformation.NuaEligibilityStatus.Edge
          ///
          /// Parent Type: `NuaEligibleRoomTypesEdge`
          public struct Edge: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.NuaEligibleRoomTypesEdge }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("node", Node?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCommerceOrderFragment.Item.NuaInformation.NuaEligibilityStatus.Edge.self
            ] }

            /// Award room types
            public var node: Node? { __data["node"] }

            public init(
              node: Node? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.NuaEligibleRoomTypesEdge.typename,
                "node": node._fieldData,
              ])
            }

            /// Item.NuaInformation.NuaEligibilityStatus.Edge.Node
            ///
            /// Parent Type: `NuaEligibleRoomType`
            public struct Node: BookingUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.NuaEligibleRoomType }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("id", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaCommerceOrderFragment.Item.NuaInformation.NuaEligibilityStatus.Edge.Node.self
              ] }

              /// The identifier for the room, eg., exec, kste
              public var id: String? { __data["id"] }

              public init(
                id: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.NuaEligibleRoomType.typename,
                  "id": id,
                ])
              }
            }
          }
        }
      }

      /// Item.ItemCategory
      ///
      /// Parent Type: `Lookup`
      public struct ItemCategory: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaLookupFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceOrderFragment.Item.ItemCategory.self,
          IOSChinaLookupFragment.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language description
        public var description: String? { __data["description"] }
        /// The enumeration code for this lookup value
        public var enumCode: String? { __data["enumCode"] }
        /// In-language  label
        public var label: String? { __data["label"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaLookupFragment: IOSChinaLookupFragment { _toFragment() }
        }

        public init(
          code: String,
          description: String? = nil,
          enumCode: String? = nil,
          label: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.Lookup.typename,
            "code": code,
            "description": description,
            "enumCode": enumCode,
            "label": label,
          ])
        }
      }

      /// Item.TotalPricing
      ///
      /// Parent Type: `CommerceOrderItemTotalPricing`
      public struct TotalPricing: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrderItemTotalPricing }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("grandTotal", GrandTotal?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceOrderFragment.Item.TotalPricing.self
        ] }

        /// Price of order line item with taxes and fees
        public var grandTotal: GrandTotal? { __data["grandTotal"] }

        public init(
          grandTotal: GrandTotal? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceOrderItemTotalPricing.typename,
            "grandTotal": grandTotal._fieldData,
          ])
        }

        /// Item.TotalPricing.GrandTotal
        ///
        /// Parent Type: `MonetaryAmount`
        public struct GrandTotal: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaDttMonetaryAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceOrderFragment.Item.TotalPricing.GrandTotal.self,
            IOSChinaDttMonetaryAmountFragment.self
          ] }

          /// Big Value
          public var amount: BookingUXLGraph.BigInt? { __data["amount"] }
          /// Currency for the value
          public var currency: String { __data["currency"] }
          /// Number of decimal points to apply to the value
          public var decimalPoint: Int? { __data["decimalPoint"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaDttMonetaryAmountFragment: IOSChinaDttMonetaryAmountFragment { _toFragment() }
          }

          public init(
            amount: BookingUXLGraph.BigInt? = nil,
            currency: String,
            decimalPoint: Int? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.MonetaryAmount.typename,
              "amount": amount,
              "currency": currency,
              "decimalPoint": decimalPoint,
            ])
          }
        }
      }

      /// Item.RedemptionDetail
      ///
      /// Parent Type: `CommerceOrderItemRedemptionDetails`
      public struct RedemptionDetail: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrderItemRedemptionDetails }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("totalPoints", BookingUXLGraph.BigInt?.self),
          .field("totalNumberOfFreeNights", BookingUXLGraph.BigInt?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceOrderFragment.Item.RedemptionDetail.self
        ] }

        /// Total number of points for reservation
        public var totalPoints: BookingUXLGraph.BigInt? { __data["totalPoints"] }
        /// Total number of free nights
        public var totalNumberOfFreeNights: BookingUXLGraph.BigInt? { __data["totalNumberOfFreeNights"] }

        public init(
          totalPoints: BookingUXLGraph.BigInt? = nil,
          totalNumberOfFreeNights: BookingUXLGraph.BigInt? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceOrderItemRedemptionDetails.typename,
            "totalPoints": totalPoints,
            "totalNumberOfFreeNights": totalNumberOfFreeNights,
          ])
        }
      }
    }
  }

}
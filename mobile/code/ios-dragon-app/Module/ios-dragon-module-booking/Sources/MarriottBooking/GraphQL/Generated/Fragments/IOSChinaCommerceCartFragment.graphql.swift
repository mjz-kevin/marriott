// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceCartFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceCartFragment on CommerceCart { __typename id itemGroups { __typename id items { __typename id quantity productType { __typename ...iOSChinaCommerceCartProductTypeHotelRoomFragment } redemptionDetail { __typename ...iOSChinaCommerceCartItemRedemptionDetailsFragment } totalPricing { __typename fees { __typename ...iOSChinaDttMonetaryAmountFragment } subtotal { __typename ...iOSChinaDttMonetaryAmountFragment } taxes { __typename ...iOSChinaDttMonetaryAmountFragment } total { __typename ...iOSChinaDttMonetaryAmountFragment } } } redemptionDetail { __typename ...iOSChinaCommerceCartItemGroupRedemptionDetailsFragment } totalPricing { __typename fees { __typename ...iOSChinaDttMonetaryAmountFragment } subtotal { __typename ...iOSChinaDttMonetaryAmountFragment } taxes { __typename ...iOSChinaDttMonetaryAmountFragment } total { __typename ...iOSChinaDttMonetaryAmountFragment } } } redemptionDetail { __typename pointsRequiredToRedeem } totalPricing { __typename taxes { __typename ...iOSChinaDttMonetaryAmountFragment } fees { __typename ...iOSChinaDttMonetaryAmountFragment } subtotal { __typename ...iOSChinaDttMonetaryAmountFragment } grandTotal { __typename ...iOSChinaDttMonetaryAmountFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCart }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", BookingUXLGraph.ID.self),
      .field("itemGroups", [ItemGroup?]?.self),
      .field("redemptionDetail", RedemptionDetail?.self),
      .field("totalPricing", TotalPricing?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommerceCartFragment.self
    ] }

    /// Unique identifier for the cart
    public var id: BookingUXLGraph.ID { __data["id"] }
    /// Grouping of line items. Note: currently only a single item group can be used to create an order.
    public var itemGroups: [ItemGroup?]? { __data["itemGroups"] }
    /// Redemptions details for the entire cart
    public var redemptionDetail: RedemptionDetail? { __data["redemptionDetail"] }
    /// Total cost of all items groups in the cart
    public var totalPricing: TotalPricing? { __data["totalPricing"] }

    public init(
      id: BookingUXLGraph.ID,
      itemGroups: [ItemGroup?]? = nil,
      redemptionDetail: RedemptionDetail? = nil,
      totalPricing: TotalPricing? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.CommerceCart.typename,
        "id": id,
        "itemGroups": itemGroups._fieldData,
        "redemptionDetail": redemptionDetail._fieldData,
        "totalPricing": totalPricing._fieldData,
      ])
    }

    /// ItemGroup
    ///
    /// Parent Type: `CommerceCartItemGroup`
    public struct ItemGroup: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartItemGroup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", BookingUXLGraph.ID.self),
        .field("items", [Item?]?.self),
        .field("redemptionDetail", RedemptionDetail?.self),
        .field("totalPricing", TotalPricing?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartFragment.ItemGroup.self
      ] }

      /// Group line item id for the line item group belonging to an offer
      public var id: BookingUXLGraph.ID { __data["id"] }
      /// Details about the various products, quantity, guests, etc in the cart
      public var items: [Item?]? { __data["items"] }
      /// Details for redemption flows
      public var redemptionDetail: RedemptionDetail? { __data["redemptionDetail"] }
      /// Total cost of all items in the cart line item group
      public var totalPricing: TotalPricing? { __data["totalPricing"] }

      public init(
        id: BookingUXLGraph.ID,
        items: [Item?]? = nil,
        redemptionDetail: RedemptionDetail? = nil,
        totalPricing: TotalPricing? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceCartItemGroup.typename,
          "id": id,
          "items": items._fieldData,
          "redemptionDetail": redemptionDetail._fieldData,
          "totalPricing": totalPricing._fieldData,
        ])
      }

      /// ItemGroup.Item
      ///
      /// Parent Type: `CommerceCartItem`
      public struct Item: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartItem }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("id", BookingUXLGraph.ID?.self),
          .field("quantity", Int?.self),
          .field("productType", ProductType?.self),
          .field("redemptionDetail", RedemptionDetail?.self),
          .field("totalPricing", TotalPricing?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartFragment.ItemGroup.Item.self
        ] }

        /// Unique identifier for the cart line item
        public var id: BookingUXLGraph.ID? { __data["id"] }
        /// How many of the product to order
        public var quantity: Int? { __data["quantity"] }
        /// Type of product such as a room reservation, insurance, etc
        public var productType: ProductType? { __data["productType"] }
        /// Redemption data for a single room
        public var redemptionDetail: RedemptionDetail? { __data["redemptionDetail"] }
        /// Total cost of cart line item
        public var totalPricing: TotalPricing? { __data["totalPricing"] }

        public init(
          id: BookingUXLGraph.ID? = nil,
          quantity: Int? = nil,
          productType: ProductType? = nil,
          redemptionDetail: RedemptionDetail? = nil,
          totalPricing: TotalPricing? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceCartItem.typename,
            "id": id,
            "quantity": quantity,
            "productType": productType._fieldData,
            "redemptionDetail": redemptionDetail._fieldData,
            "totalPricing": totalPricing._fieldData,
          ])
        }

        /// ItemGroup.Item.ProductType
        ///
        /// Parent Type: `CommerceCartProductType`
        public struct ProductType: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceCartProductType }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsCommerceCartProductTypeHotelRoom.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartFragment.ItemGroup.Item.ProductType.self
          ] }

          public var asCommerceCartProductTypeHotelRoom: AsCommerceCartProductTypeHotelRoom? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// ItemGroup.Item.ProductType.AsCommerceCartProductTypeHotelRoom
          ///
          /// Parent Type: `CommerceCartProductTypeHotelRoom`
          public struct AsCommerceCartProductTypeHotelRoom: BookingUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaCommerceCartFragment.ItemGroup.Item.ProductType
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartProductTypeHotelRoom }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaCommerceCartProductTypeHotelRoomFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCommerceCartFragment.ItemGroup.Item.ProductType.self,
              IOSChinaCommerceCartFragment.ItemGroup.Item.ProductType.AsCommerceCartProductTypeHotelRoom.self,
              IOSChinaCommerceCartProductTypeHotelRoomFragment.self
            ] }

            /// When the reservation begins
            public var startDate: BookingUXLGraph.Date { __data["startDate"] }
            /// When the reservation ends
            public var endDate: BookingUXLGraph.Date { __data["endDate"] }
            /// Segment information consisting of offer details
            public var segments: [Segment?]? { __data["segments"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaCommerceCartProductTypeHotelRoomFragment: IOSChinaCommerceCartProductTypeHotelRoomFragment { _toFragment() }
            }

            public init(
              startDate: BookingUXLGraph.Date,
              endDate: BookingUXLGraph.Date,
              segments: [Segment?]? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.CommerceCartProductTypeHotelRoom.typename,
                "startDate": startDate,
                "endDate": endDate,
                "segments": segments._fieldData,
              ])
            }

            public typealias Segment = IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment
          }
        }

        /// ItemGroup.Item.RedemptionDetail
        ///
        /// Parent Type: `CommerceCartItemRedemptionDetails`
        public struct RedemptionDetail: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartItemRedemptionDetails }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaCommerceCartItemRedemptionDetailsFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartFragment.ItemGroup.Item.RedemptionDetail.self,
            IOSChinaCommerceCartItemRedemptionDetailsFragment.self
          ] }

          /// Certificates available for use
          public var awardDetails: [AwardDetail] { __data["awardDetails"] }
          /// Whether there is at least one certificate available for use
          public var isAwardsAvailable: Bool? { __data["isAwardsAvailable"] }
          /// Points purchase information for FNA scenarios
          public var pointsPurchaseInfo: PointsPurchaseInfo? { __data["pointsPurchaseInfo"] }
          /// Number of points that will be deducted from the account for the reservation including use of one or more Free Night Awards
          public var pointsRequiredToRedeem: BookingUXLGraph.BigInt? { __data["pointsRequiredToRedeem"] }
          /// Number of nights that are free
          public var totalNumberOfFreeNights: Int? { __data["totalNumberOfFreeNights"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaCommerceCartItemRedemptionDetailsFragment: IOSChinaCommerceCartItemRedemptionDetailsFragment { _toFragment() }
          }

          public init(
            awardDetails: [AwardDetail],
            isAwardsAvailable: Bool? = nil,
            pointsPurchaseInfo: PointsPurchaseInfo? = nil,
            pointsRequiredToRedeem: BookingUXLGraph.BigInt? = nil,
            totalNumberOfFreeNights: Int? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceCartItemRedemptionDetails.typename,
              "awardDetails": awardDetails._fieldData,
              "isAwardsAvailable": isAwardsAvailable,
              "pointsPurchaseInfo": pointsPurchaseInfo._fieldData,
              "pointsRequiredToRedeem": pointsRequiredToRedeem,
              "totalNumberOfFreeNights": totalNumberOfFreeNights,
            ])
          }

          public typealias AwardDetail = IOSChinaCommerceCartItemRedemptionDetailsFragment.AwardDetail

          public typealias PointsPurchaseInfo = IOSChinaCommerceCartItemRedemptionDetailsFragment.PointsPurchaseInfo
        }

        /// ItemGroup.Item.TotalPricing
        ///
        /// Parent Type: `CommerceCartItemTotalPricing`
        public struct TotalPricing: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartItemTotalPricing }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("fees", Fees?.self),
            .field("subtotal", Subtotal?.self),
            .field("taxes", Taxes?.self),
            .field("total", Total?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartFragment.ItemGroup.Item.TotalPricing.self
          ] }

          /// Amount of fees to be added to subtotal
          public var fees: Fees? { __data["fees"] }
          /// Price of cart line item before taxes and fees
          public var subtotal: Subtotal? { __data["subtotal"] }
          /// Amount of tax to be added to subtotal
          public var taxes: Taxes? { __data["taxes"] }
          /// Price of cart line item with taxes and fees
          public var total: Total? { __data["total"] }

          public init(
            fees: Fees? = nil,
            subtotal: Subtotal? = nil,
            taxes: Taxes? = nil,
            total: Total? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceCartItemTotalPricing.typename,
              "fees": fees._fieldData,
              "subtotal": subtotal._fieldData,
              "taxes": taxes._fieldData,
              "total": total._fieldData,
            ])
          }

          /// ItemGroup.Item.TotalPricing.Fees
          ///
          /// Parent Type: `MonetaryAmount`
          public struct Fees: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaDttMonetaryAmountFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCommerceCartFragment.ItemGroup.Item.TotalPricing.Fees.self,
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

          /// ItemGroup.Item.TotalPricing.Subtotal
          ///
          /// Parent Type: `MonetaryAmount`
          public struct Subtotal: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaDttMonetaryAmountFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCommerceCartFragment.ItemGroup.Item.TotalPricing.Subtotal.self,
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

          /// ItemGroup.Item.TotalPricing.Taxes
          ///
          /// Parent Type: `MonetaryAmount`
          public struct Taxes: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaDttMonetaryAmountFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCommerceCartFragment.ItemGroup.Item.TotalPricing.Taxes.self,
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

          /// ItemGroup.Item.TotalPricing.Total
          ///
          /// Parent Type: `MonetaryAmount`
          public struct Total: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaDttMonetaryAmountFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCommerceCartFragment.ItemGroup.Item.TotalPricing.Total.self,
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
      }

      /// ItemGroup.RedemptionDetail
      ///
      /// Parent Type: `CommerceCartItemGroupRedemptionDetails`
      public struct RedemptionDetail: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartItemGroupRedemptionDetails }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartFragment.ItemGroup.RedemptionDetail.self,
          IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.self
        ] }

        /// Difference in cost of points compared to previous product
        public var awardsDifferential: AwardsDifferential? { __data["awardsDifferential"] }
        /// Details for a points only redemption
        public var fullPointsRecommendation: FullPointsRecommendation? { __data["fullPointsRecommendation"] }
        /// Whether the user has enough points to redeem
        public var hasEnoughPoints: Bool? { __data["hasEnoughPoints"] }
        /// Whether there are awards that can be redeemed for this particular cart line item group
        public var isAwardsAvailable: Bool? { __data["isAwardsAvailable"] }
        /// Number of points left in account
        public var pointsBalance: BookingUXLGraph.BigInt? { __data["pointsBalance"] }
        /// Dates which do not cost any points due to Fifth Night Free
        public var pointsRedemptionFreeNightDates: [BookingUXLGraph.Date] { __data["pointsRedemptionFreeNightDates"] }
        /// Total points required for booking the reservation. This reflects either a full points booking or a booking with Free Night Awards.
        public var pointsRequiredToRedeem: BookingUXLGraph.BigInt? { __data["pointsRequiredToRedeem"] }
        /// Redemption option user selected
        public var redemptionOptionSelection: [GraphQLEnum<BookingUXLGraph.CommerceCartRedemptionOptionsSelection>] { __data["redemptionOptionSelection"] }
        /// What redemption options were requested
        public var redemptionRequestIndicators: RedemptionRequestIndicators? { __data["redemptionRequestIndicators"] }
        /// Remaining points after purchase for the given customer
        public var remainPurchasePoints: BookingUXLGraph.BigInt? { __data["remainPurchasePoints"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaCommerceCartItemGroupRedemptionDetailsFragment: IOSChinaCommerceCartItemGroupRedemptionDetailsFragment { _toFragment() }
        }

        public init(
          awardsDifferential: AwardsDifferential? = nil,
          fullPointsRecommendation: FullPointsRecommendation? = nil,
          hasEnoughPoints: Bool? = nil,
          isAwardsAvailable: Bool? = nil,
          pointsBalance: BookingUXLGraph.BigInt? = nil,
          pointsRedemptionFreeNightDates: [BookingUXLGraph.Date],
          pointsRequiredToRedeem: BookingUXLGraph.BigInt? = nil,
          redemptionOptionSelection: [GraphQLEnum<BookingUXLGraph.CommerceCartRedemptionOptionsSelection>],
          redemptionRequestIndicators: RedemptionRequestIndicators? = nil,
          remainPurchasePoints: BookingUXLGraph.BigInt? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceCartItemGroupRedemptionDetails.typename,
            "awardsDifferential": awardsDifferential._fieldData,
            "fullPointsRecommendation": fullPointsRecommendation._fieldData,
            "hasEnoughPoints": hasEnoughPoints,
            "isAwardsAvailable": isAwardsAvailable,
            "pointsBalance": pointsBalance,
            "pointsRedemptionFreeNightDates": pointsRedemptionFreeNightDates,
            "pointsRequiredToRedeem": pointsRequiredToRedeem,
            "redemptionOptionSelection": redemptionOptionSelection,
            "redemptionRequestIndicators": redemptionRequestIndicators._fieldData,
            "remainPurchasePoints": remainPurchasePoints,
          ])
        }

        public typealias AwardsDifferential = IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.AwardsDifferential

        public typealias FullPointsRecommendation = IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.FullPointsRecommendation

        public typealias RedemptionRequestIndicators = IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.RedemptionRequestIndicators
      }

      /// ItemGroup.TotalPricing
      ///
      /// Parent Type: `CommerceCartItemGroupTotalPricing`
      public struct TotalPricing: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartItemGroupTotalPricing }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("fees", Fees?.self),
          .field("subtotal", Subtotal?.self),
          .field("taxes", Taxes?.self),
          .field("total", Total?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartFragment.ItemGroup.TotalPricing.self
        ] }

        /// Amount of fees to be added to subtotal
        public var fees: Fees? { __data["fees"] }
        /// Price of cart line item group before taxes and fees
        public var subtotal: Subtotal? { __data["subtotal"] }
        /// Amount of tax to be added to subtotal
        public var taxes: Taxes? { __data["taxes"] }
        /// Price of cart line item group with taxes and fees
        public var total: Total? { __data["total"] }

        public init(
          fees: Fees? = nil,
          subtotal: Subtotal? = nil,
          taxes: Taxes? = nil,
          total: Total? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceCartItemGroupTotalPricing.typename,
            "fees": fees._fieldData,
            "subtotal": subtotal._fieldData,
            "taxes": taxes._fieldData,
            "total": total._fieldData,
          ])
        }

        /// ItemGroup.TotalPricing.Fees
        ///
        /// Parent Type: `MonetaryAmount`
        public struct Fees: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaDttMonetaryAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartFragment.ItemGroup.TotalPricing.Fees.self,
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

        /// ItemGroup.TotalPricing.Subtotal
        ///
        /// Parent Type: `MonetaryAmount`
        public struct Subtotal: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaDttMonetaryAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartFragment.ItemGroup.TotalPricing.Subtotal.self,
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

        /// ItemGroup.TotalPricing.Taxes
        ///
        /// Parent Type: `MonetaryAmount`
        public struct Taxes: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaDttMonetaryAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartFragment.ItemGroup.TotalPricing.Taxes.self,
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

        /// ItemGroup.TotalPricing.Total
        ///
        /// Parent Type: `MonetaryAmount`
        public struct Total: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaDttMonetaryAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartFragment.ItemGroup.TotalPricing.Total.self,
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
    }

    /// RedemptionDetail
    ///
    /// Parent Type: `CommerceCartRedemptionDetails`
    public struct RedemptionDetail: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartRedemptionDetails }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("pointsRequiredToRedeem", BookingUXLGraph.BigInt?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartFragment.RedemptionDetail.self
      ] }

      /// Total points required for the entire cart
      public var pointsRequiredToRedeem: BookingUXLGraph.BigInt? { __data["pointsRequiredToRedeem"] }

      public init(
        pointsRequiredToRedeem: BookingUXLGraph.BigInt? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceCartRedemptionDetails.typename,
          "pointsRequiredToRedeem": pointsRequiredToRedeem,
        ])
      }
    }

    /// TotalPricing
    ///
    /// Parent Type: `CommerceCartTotalPricing`
    public struct TotalPricing: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartTotalPricing }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("taxes", Taxes?.self),
        .field("fees", Fees?.self),
        .field("subtotal", Subtotal?.self),
        .field("grandTotal", GrandTotal?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartFragment.TotalPricing.self
      ] }

      /// Amount of tax to be added to subtotal
      public var taxes: Taxes? { __data["taxes"] }
      /// Amount of fees to be added to subtotal
      public var fees: Fees? { __data["fees"] }
      /// Price of all items in cart before taxes and fees
      public var subtotal: Subtotal? { __data["subtotal"] }
      /// Price of all items in cart with taxes and fees
      public var grandTotal: GrandTotal? { __data["grandTotal"] }

      public init(
        taxes: Taxes? = nil,
        fees: Fees? = nil,
        subtotal: Subtotal? = nil,
        grandTotal: GrandTotal? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceCartTotalPricing.typename,
          "taxes": taxes._fieldData,
          "fees": fees._fieldData,
          "subtotal": subtotal._fieldData,
          "grandTotal": grandTotal._fieldData,
        ])
      }

      /// TotalPricing.Taxes
      ///
      /// Parent Type: `MonetaryAmount`
      public struct Taxes: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaDttMonetaryAmountFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartFragment.TotalPricing.Taxes.self,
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

      /// TotalPricing.Fees
      ///
      /// Parent Type: `MonetaryAmount`
      public struct Fees: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaDttMonetaryAmountFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartFragment.TotalPricing.Fees.self,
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

      /// TotalPricing.Subtotal
      ///
      /// Parent Type: `MonetaryAmount`
      public struct Subtotal: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaDttMonetaryAmountFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartFragment.TotalPricing.Subtotal.self,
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
          IOSChinaCommerceCartFragment.TotalPricing.GrandTotal.self,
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
  }

}
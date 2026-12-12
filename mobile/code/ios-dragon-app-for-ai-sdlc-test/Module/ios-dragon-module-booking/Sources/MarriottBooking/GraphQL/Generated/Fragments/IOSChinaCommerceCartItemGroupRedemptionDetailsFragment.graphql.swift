// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceCartItemGroupRedemptionDetailsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceCartItemGroupRedemptionDetailsFragment on CommerceCartItemGroupRedemptionDetails { __typename awardsDifferential { __typename redeemCurrencyType value } fullPointsRecommendation { __typename pointsPurchaseInfo { __typename additionalPointsRequiredCost { __typename ...iOSChinaDttMonetaryAmountFragment } additionalPointsRequiredRounded canUserPurchasePoints isFullPoints pointPurchaseIncrementUnit pointPurchaseIncrementUnitCost { __typename ...iOSChinaDttMonetaryAmountFragment } totalPointsCost } pointsRequiredToRedeem totalNumberOfNights } hasEnoughPoints isAwardsAvailable pointsBalance pointsRedemptionFreeNightDates pointsRequiredToRedeem redemptionOptionSelection redemptionRequestIndicators { __typename isApplyFnaWithTopOff isFreeNightAwardRequired isFullPointsRequired } remainPurchasePoints }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartItemGroupRedemptionDetails }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("awardsDifferential", AwardsDifferential?.self),
      .field("fullPointsRecommendation", FullPointsRecommendation?.self),
      .field("hasEnoughPoints", Bool?.self),
      .field("isAwardsAvailable", Bool?.self),
      .field("pointsBalance", BookingUXLGraph.BigInt?.self),
      .field("pointsRedemptionFreeNightDates", [BookingUXLGraph.Date].self),
      .field("pointsRequiredToRedeem", BookingUXLGraph.BigInt?.self),
      .field("redemptionOptionSelection", [GraphQLEnum<BookingUXLGraph.CommerceCartRedemptionOptionsSelection>].self),
      .field("redemptionRequestIndicators", RedemptionRequestIndicators?.self),
      .field("remainPurchasePoints", BookingUXLGraph.BigInt?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// AwardsDifferential
    ///
    /// Parent Type: `CommerceCartAwardsDifferential`
    public struct AwardsDifferential: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartAwardsDifferential }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("redeemCurrencyType", GraphQLEnum<BookingUXLGraph.CommerceCartRedeemCurrencyType>?.self),
        .field("value", BookingUXLGraph.BigInt?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.AwardsDifferential.self
      ] }

      /// Currency of the award difference (example: Points / Certificate)
      public var redeemCurrencyType: GraphQLEnum<BookingUXLGraph.CommerceCartRedeemCurrencyType>? { __data["redeemCurrencyType"] }
      /// Value of the award difference (example: -15000)
      public var value: BookingUXLGraph.BigInt? { __data["value"] }

      public init(
        redeemCurrencyType: GraphQLEnum<BookingUXLGraph.CommerceCartRedeemCurrencyType>? = nil,
        value: BookingUXLGraph.BigInt? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceCartAwardsDifferential.typename,
          "redeemCurrencyType": redeemCurrencyType,
          "value": value,
        ])
      }
    }

    /// FullPointsRecommendation
    ///
    /// Parent Type: `CommerceCartFullPointsRecommendation`
    public struct FullPointsRecommendation: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartFullPointsRecommendation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("pointsPurchaseInfo", PointsPurchaseInfo?.self),
        .field("pointsRequiredToRedeem", BookingUXLGraph.BigInt?.self),
        .field("totalNumberOfNights", Int?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.FullPointsRecommendation.self
      ] }

      /// Points purchase information
      public var pointsPurchaseInfo: PointsPurchaseInfo? { __data["pointsPurchaseInfo"] }
      /// Total cost covered by the offer in the cart
      public var pointsRequiredToRedeem: BookingUXLGraph.BigInt? { __data["pointsRequiredToRedeem"] }
      /// Number of nights covered by the recommendation
      public var totalNumberOfNights: Int? { __data["totalNumberOfNights"] }

      public init(
        pointsPurchaseInfo: PointsPurchaseInfo? = nil,
        pointsRequiredToRedeem: BookingUXLGraph.BigInt? = nil,
        totalNumberOfNights: Int? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceCartFullPointsRecommendation.typename,
          "pointsPurchaseInfo": pointsPurchaseInfo._fieldData,
          "pointsRequiredToRedeem": pointsRequiredToRedeem,
          "totalNumberOfNights": totalNumberOfNights,
        ])
      }

      /// FullPointsRecommendation.PointsPurchaseInfo
      ///
      /// Parent Type: `CommerceCartRedemptionPointsPurchaseInfo`
      public struct PointsPurchaseInfo: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartRedemptionPointsPurchaseInfo }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("additionalPointsRequiredCost", AdditionalPointsRequiredCost?.self),
          .field("additionalPointsRequiredRounded", BookingUXLGraph.BigInt?.self),
          .field("canUserPurchasePoints", Bool?.self),
          .field("isFullPoints", Bool.self),
          .field("pointPurchaseIncrementUnit", String?.self),
          .field("pointPurchaseIncrementUnitCost", PointPurchaseIncrementUnitCost?.self),
          .field("totalPointsCost", BookingUXLGraph.BigInt?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.FullPointsRecommendation.PointsPurchaseInfo.self
        ] }

        /// How much money is required to purchase the additional points
        public var additionalPointsRequiredCost: AdditionalPointsRequiredCost? { __data["additionalPointsRequiredCost"] }
        /// How many more points are needed
        public var additionalPointsRequiredRounded: BookingUXLGraph.BigInt? { __data["additionalPointsRequiredRounded"] }
        /// Whether user can purchase additional points
        public var canUserPurchasePoints: Bool? { __data["canUserPurchasePoints"] }
        /// Whether this is a full points flow
        public var isFullPoints: Bool { __data["isFullPoints"] }
        /// Unit of purchase increment
        public var pointPurchaseIncrementUnit: String? { __data["pointPurchaseIncrementUnit"] }
        /// Cost to purchase increment
        public var pointPurchaseIncrementUnitCost: PointPurchaseIncrementUnitCost? { __data["pointPurchaseIncrementUnitCost"] }
        /// Total points required for booking the reservation
        public var totalPointsCost: BookingUXLGraph.BigInt? { __data["totalPointsCost"] }

        public init(
          additionalPointsRequiredCost: AdditionalPointsRequiredCost? = nil,
          additionalPointsRequiredRounded: BookingUXLGraph.BigInt? = nil,
          canUserPurchasePoints: Bool? = nil,
          isFullPoints: Bool,
          pointPurchaseIncrementUnit: String? = nil,
          pointPurchaseIncrementUnitCost: PointPurchaseIncrementUnitCost? = nil,
          totalPointsCost: BookingUXLGraph.BigInt? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceCartRedemptionPointsPurchaseInfo.typename,
            "additionalPointsRequiredCost": additionalPointsRequiredCost._fieldData,
            "additionalPointsRequiredRounded": additionalPointsRequiredRounded,
            "canUserPurchasePoints": canUserPurchasePoints,
            "isFullPoints": isFullPoints,
            "pointPurchaseIncrementUnit": pointPurchaseIncrementUnit,
            "pointPurchaseIncrementUnitCost": pointPurchaseIncrementUnitCost._fieldData,
            "totalPointsCost": totalPointsCost,
          ])
        }

        /// FullPointsRecommendation.PointsPurchaseInfo.AdditionalPointsRequiredCost
        ///
        /// Parent Type: `MonetaryAmount`
        public struct AdditionalPointsRequiredCost: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaDttMonetaryAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.FullPointsRecommendation.PointsPurchaseInfo.AdditionalPointsRequiredCost.self,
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

        /// FullPointsRecommendation.PointsPurchaseInfo.PointPurchaseIncrementUnitCost
        ///
        /// Parent Type: `MonetaryAmount`
        public struct PointPurchaseIncrementUnitCost: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaDttMonetaryAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.FullPointsRecommendation.PointsPurchaseInfo.PointPurchaseIncrementUnitCost.self,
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

    /// RedemptionRequestIndicators
    ///
    /// Parent Type: `CommerceCartRedemptionRequestIndicators`
    public struct RedemptionRequestIndicators: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartRedemptionRequestIndicators }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("isApplyFnaWithTopOff", Bool?.self),
        .field("isFreeNightAwardRequired", Bool?.self),
        .field("isFullPointsRequired", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartItemGroupRedemptionDetailsFragment.RedemptionRequestIndicators.self
      ] }

      /// Whether Free Night Awards with top-off be applied
      public var isApplyFnaWithTopOff: Bool? { __data["isApplyFnaWithTopOff"] }
      /// Whether certificate recommendations be returned
      public var isFreeNightAwardRequired: Bool? { __data["isFreeNightAwardRequired"] }
      /// Whether full points recommendation be returned
      public var isFullPointsRequired: Bool? { __data["isFullPointsRequired"] }

      public init(
        isApplyFnaWithTopOff: Bool? = nil,
        isFreeNightAwardRequired: Bool? = nil,
        isFullPointsRequired: Bool? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceCartRedemptionRequestIndicators.typename,
          "isApplyFnaWithTopOff": isApplyFnaWithTopOff,
          "isFreeNightAwardRequired": isFreeNightAwardRequired,
          "isFullPointsRequired": isFullPointsRequired,
        ])
      }
    }
  }

}
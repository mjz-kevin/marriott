// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceCartItemRedemptionDetailsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceCartItemRedemptionDetailsFragment on CommerceCartItemRedemptionDetails { __typename awardDetails { __typename awardNumber awardPointsValue awardTypeCode description expirationDate isSelected numberOfNightsCovered redemptionQuantity shortDescription topOff { __typename description points shortDescription } } isAwardsAvailable pointsPurchaseInfo { __typename additionalPointsRequiredCost { __typename ...iOSChinaDttMonetaryAmountFragment } additionalPointsRequiredRounded canUserPurchasePoints isFullPoints pointPurchaseIncrementUnit pointPurchaseIncrementUnitCost { __typename ...iOSChinaDttMonetaryAmountFragment } totalPointsCost } pointsRequiredToRedeem totalNumberOfFreeNights }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartItemRedemptionDetails }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("awardDetails", [AwardDetail].self),
      .field("isAwardsAvailable", Bool?.self),
      .field("pointsPurchaseInfo", PointsPurchaseInfo?.self),
      .field("pointsRequiredToRedeem", BookingUXLGraph.BigInt?.self),
      .field("totalNumberOfFreeNights", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// AwardDetail
    ///
    /// Parent Type: `CommerceCartItemAwardRecommendations`
    public struct AwardDetail: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartItemAwardRecommendations }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("awardNumber", String?.self),
        .field("awardPointsValue", BookingUXLGraph.BigInt?.self),
        .field("awardTypeCode", String?.self),
        .field("description", String?.self),
        .field("expirationDate", BookingUXLGraph.Date?.self),
        .field("isSelected", Bool?.self),
        .field("numberOfNightsCovered", Int?.self),
        .field("redemptionQuantity", Int?.self),
        .field("shortDescription", String?.self),
        .field("topOff", TopOff?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartItemRedemptionDetailsFragment.AwardDetail.self
      ] }

      /// Certificate number
      public var awardNumber: String? { __data["awardNumber"] }
      /// Maximum number of points this award can cover
      public var awardPointsValue: BookingUXLGraph.BigInt? { __data["awardPointsValue"] }
      /// Award type code
      public var awardTypeCode: String? { __data["awardTypeCode"] }
      /// Award description
      public var description: String? { __data["description"] }
      /// Up till when is this certificate usable
      public var expirationDate: BookingUXLGraph.Date? { __data["expirationDate"] }
      /// Indicates whether this award is selected for use
      public var isSelected: Bool? { __data["isSelected"] }
      /// Number of nights the certificate covers
      public var numberOfNightsCovered: Int? { __data["numberOfNightsCovered"] }
      /// Number of rooms covered
      public var redemptionQuantity: Int? { __data["redemptionQuantity"] }
      /// Award short description
      public var shortDescription: String? { __data["shortDescription"] }
      /// Additional points needed to use this award
      public var topOff: TopOff? { __data["topOff"] }

      public init(
        awardNumber: String? = nil,
        awardPointsValue: BookingUXLGraph.BigInt? = nil,
        awardTypeCode: String? = nil,
        description: String? = nil,
        expirationDate: BookingUXLGraph.Date? = nil,
        isSelected: Bool? = nil,
        numberOfNightsCovered: Int? = nil,
        redemptionQuantity: Int? = nil,
        shortDescription: String? = nil,
        topOff: TopOff? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceCartItemAwardRecommendations.typename,
          "awardNumber": awardNumber,
          "awardPointsValue": awardPointsValue,
          "awardTypeCode": awardTypeCode,
          "description": description,
          "expirationDate": expirationDate,
          "isSelected": isSelected,
          "numberOfNightsCovered": numberOfNightsCovered,
          "redemptionQuantity": redemptionQuantity,
          "shortDescription": shortDescription,
          "topOff": topOff._fieldData,
        ])
      }

      /// AwardDetail.TopOff
      ///
      /// Parent Type: `CommerceCartItemAwardRecommendationsTopOff`
      public struct TopOff: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartItemAwardRecommendationsTopOff }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("description", String?.self),
          .field("points", BookingUXLGraph.BigInt?.self),
          .field("shortDescription", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartItemRedemptionDetailsFragment.AwardDetail.TopOff.self
        ] }

        /// Award description
        public var description: String? { __data["description"] }
        /// How many points to be used from account to make up the difference between the award and the cost
        public var points: BookingUXLGraph.BigInt? { __data["points"] }
        /// Award short description
        public var shortDescription: String? { __data["shortDescription"] }

        public init(
          description: String? = nil,
          points: BookingUXLGraph.BigInt? = nil,
          shortDescription: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceCartItemAwardRecommendationsTopOff.typename,
            "description": description,
            "points": points,
            "shortDescription": shortDescription,
          ])
        }
      }
    }

    /// PointsPurchaseInfo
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
        IOSChinaCommerceCartItemRedemptionDetailsFragment.PointsPurchaseInfo.self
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

      /// PointsPurchaseInfo.AdditionalPointsRequiredCost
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
          IOSChinaCommerceCartItemRedemptionDetailsFragment.PointsPurchaseInfo.AdditionalPointsRequiredCost.self,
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

      /// PointsPurchaseInfo.PointPurchaseIncrementUnitCost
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
          IOSChinaCommerceCartItemRedemptionDetailsFragment.PointsPurchaseInfo.PointPurchaseIncrementUnitCost.self,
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
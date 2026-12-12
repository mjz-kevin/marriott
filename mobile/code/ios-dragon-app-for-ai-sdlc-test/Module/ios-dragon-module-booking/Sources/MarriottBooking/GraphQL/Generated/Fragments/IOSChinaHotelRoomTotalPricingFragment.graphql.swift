// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomTotalPricingFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomTotalPricingFragment on HotelRoomTotalPricing { __typename quantity rateModes { __typename cancelFee { __typename ...iOSChinaRateAmountCashFragment } grandTotal { __typename ...iOSChinaRateAmountCashFragment } pointsPerQuantity { __typename ...iOSChinaRateAmountPointsFragment } subtotalPerQuantity { __typename ...iOSChinaRateAmountCashFragment } subtotalPlusFeesPerQuantity { __typename ...iOSChinaRateAmountCashFragment } subtotalPlusMandatoryFeesPerQuantity { __typename ...iOSChinaRateAmountCashFragment } totalMandatoryFeesPerQuantity { __typename ...iOSChinaRateAmountCashFragment } totalTaxesPerQuantity { __typename ...iOSChinaRateAmountCashFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTotalPricing }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("quantity", Int?.self),
      .field("rateModes", RateModes?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomTotalPricingFragment.self
    ] }

    /// Product Quantity
    public var quantity: Int? { __data["quantity"] }
    /// Rate details broken down by modes
    public var rateModes: RateModes? { __data["rateModes"] }

    public init(
      quantity: Int? = nil,
      rateModes: RateModes? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomTotalPricing.typename,
        "quantity": quantity,
        "rateModes": rateModes._fieldData,
      ])
    }

    /// RateModes
    ///
    /// Parent Type: `HotelRoomTotalPricingRateModes`
    public struct RateModes: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTotalPricingRateModes }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("cancelFee", CancelFee?.self),
        .field("grandTotal", GrandTotal?.self),
        .field("pointsPerQuantity", PointsPerQuantity?.self),
        .field("subtotalPerQuantity", SubtotalPerQuantity?.self),
        .field("subtotalPlusFeesPerQuantity", SubtotalPlusFeesPerQuantity?.self),
        .field("subtotalPlusMandatoryFeesPerQuantity", SubtotalPlusMandatoryFeesPerQuantity?.self),
        .field("totalMandatoryFeesPerQuantity", TotalMandatoryFeesPerQuantity?.self),
        .field("totalTaxesPerQuantity", TotalTaxesPerQuantity?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomTotalPricingFragment.RateModes.self
      ] }

      /// Cancel fee, all quantity, all taxes and fees, all nights
      public var cancelFee: CancelFee? { __data["cancelFee"] }
      /// Grand total, all quantity, all taxes and fees, all nights
      public var grandTotal: GrandTotal? { __data["grandTotal"] }
      /// Points Per Quantity
      public var pointsPerQuantity: PointsPerQuantity? { __data["pointsPerQuantity"] }
      /// Subtotal for All Rooms
      public var subtotalPerQuantity: SubtotalPerQuantity? { __data["subtotalPerQuantity"] }
      /// Subtotal for All Rooms
      public var subtotalPlusFeesPerQuantity: SubtotalPlusFeesPerQuantity? { __data["subtotalPlusFeesPerQuantity"] }
      /// Subtotal including mandatory fees per quantity
      public var subtotalPlusMandatoryFeesPerQuantity: SubtotalPlusMandatoryFeesPerQuantity? { __data["subtotalPlusMandatoryFeesPerQuantity"] }
      /// Total mandatory fees for All Rooms
      public var totalMandatoryFeesPerQuantity: TotalMandatoryFeesPerQuantity? { __data["totalMandatoryFeesPerQuantity"] }
      /// Total taxes for All Rooms
      public var totalTaxesPerQuantity: TotalTaxesPerQuantity? { __data["totalTaxesPerQuantity"] }

      public init(
        cancelFee: CancelFee? = nil,
        grandTotal: GrandTotal? = nil,
        pointsPerQuantity: PointsPerQuantity? = nil,
        subtotalPerQuantity: SubtotalPerQuantity? = nil,
        subtotalPlusFeesPerQuantity: SubtotalPlusFeesPerQuantity? = nil,
        subtotalPlusMandatoryFeesPerQuantity: SubtotalPlusMandatoryFeesPerQuantity? = nil,
        totalMandatoryFeesPerQuantity: TotalMandatoryFeesPerQuantity? = nil,
        totalTaxesPerQuantity: TotalTaxesPerQuantity? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomTotalPricingRateModes.typename,
          "cancelFee": cancelFee._fieldData,
          "grandTotal": grandTotal._fieldData,
          "pointsPerQuantity": pointsPerQuantity._fieldData,
          "subtotalPerQuantity": subtotalPerQuantity._fieldData,
          "subtotalPlusFeesPerQuantity": subtotalPlusFeesPerQuantity._fieldData,
          "subtotalPlusMandatoryFeesPerQuantity": subtotalPlusMandatoryFeesPerQuantity._fieldData,
          "totalMandatoryFeesPerQuantity": totalMandatoryFeesPerQuantity._fieldData,
          "totalTaxesPerQuantity": totalTaxesPerQuantity._fieldData,
        ])
      }

      /// RateModes.CancelFee
      ///
      /// Parent Type: `RateAmountCash`
      public struct CancelFee: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaRateAmountCashFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTotalPricingFragment.RateModes.CancelFee.self,
          IOSChinaRateAmountCashFragment.self
        ] }

        /// Specific value amounts for this rate
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
        }

        public init(
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
            "amount": amount._fieldData,
          ])
        }

        public typealias Amount = IOSChinaRateAmountCashFragment.Amount
      }

      /// RateModes.GrandTotal
      ///
      /// Parent Type: `RateAmountCash`
      public struct GrandTotal: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaRateAmountCashFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTotalPricingFragment.RateModes.GrandTotal.self,
          IOSChinaRateAmountCashFragment.self
        ] }

        /// Specific value amounts for this rate
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
        }

        public init(
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
            "amount": amount._fieldData,
          ])
        }

        public typealias Amount = IOSChinaRateAmountCashFragment.Amount
      }

      /// RateModes.PointsPerQuantity
      ///
      /// Parent Type: `RateAmountPoints`
      public struct PointsPerQuantity: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountPoints }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaRateAmountPointsFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTotalPricingFragment.RateModes.PointsPerQuantity.self,
          IOSChinaRateAmountPointsFragment.self
        ] }

        /// How many free nights come with this rate
        public var freeNights: Int? { __data["freeNights"] }
        /// Number of points representing free nights
        public var freeNightsPoints: Int? { __data["freeNightsPoints"] }
        /// Whether rate is a seasonal redemption
        public var isSeasonalRedemption: Bool? { __data["isSeasonalRedemption"] }
        /// Points used for a redemption reservation
        public var points: Int? { __data["points"] }
        /// Number of points saved with this rate
        public var pointsSaved: Int? { __data["pointsSaved"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaRateAmountPointsFragment: IOSChinaRateAmountPointsFragment { _toFragment() }
        }

        public init(
          freeNights: Int? = nil,
          freeNightsPoints: Int? = nil,
          isSeasonalRedemption: Bool? = nil,
          points: Int? = nil,
          pointsSaved: Int? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.RateAmountPoints.typename,
            "freeNights": freeNights,
            "freeNightsPoints": freeNightsPoints,
            "isSeasonalRedemption": isSeasonalRedemption,
            "points": points,
            "pointsSaved": pointsSaved,
          ])
        }
      }

      /// RateModes.SubtotalPerQuantity
      ///
      /// Parent Type: `RateAmountCash`
      public struct SubtotalPerQuantity: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaRateAmountCashFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTotalPricingFragment.RateModes.SubtotalPerQuantity.self,
          IOSChinaRateAmountCashFragment.self
        ] }

        /// Specific value amounts for this rate
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
        }

        public init(
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
            "amount": amount._fieldData,
          ])
        }

        public typealias Amount = IOSChinaRateAmountCashFragment.Amount
      }

      /// RateModes.SubtotalPlusFeesPerQuantity
      ///
      /// Parent Type: `RateAmountCash`
      public struct SubtotalPlusFeesPerQuantity: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaRateAmountCashFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTotalPricingFragment.RateModes.SubtotalPlusFeesPerQuantity.self,
          IOSChinaRateAmountCashFragment.self
        ] }

        /// Specific value amounts for this rate
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
        }

        public init(
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
            "amount": amount._fieldData,
          ])
        }

        public typealias Amount = IOSChinaRateAmountCashFragment.Amount
      }

      /// RateModes.SubtotalPlusMandatoryFeesPerQuantity
      ///
      /// Parent Type: `RateAmountCash`
      public struct SubtotalPlusMandatoryFeesPerQuantity: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaRateAmountCashFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTotalPricingFragment.RateModes.SubtotalPlusMandatoryFeesPerQuantity.self,
          IOSChinaRateAmountCashFragment.self
        ] }

        /// Specific value amounts for this rate
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
        }

        public init(
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
            "amount": amount._fieldData,
          ])
        }

        public typealias Amount = IOSChinaRateAmountCashFragment.Amount
      }

      /// RateModes.TotalMandatoryFeesPerQuantity
      ///
      /// Parent Type: `RateAmountCash`
      public struct TotalMandatoryFeesPerQuantity: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaRateAmountCashFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTotalPricingFragment.RateModes.TotalMandatoryFeesPerQuantity.self,
          IOSChinaRateAmountCashFragment.self
        ] }

        /// Specific value amounts for this rate
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
        }

        public init(
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
            "amount": amount._fieldData,
          ])
        }

        public typealias Amount = IOSChinaRateAmountCashFragment.Amount
      }

      /// RateModes.TotalTaxesPerQuantity
      ///
      /// Parent Type: `RateAmountCash`
      public struct TotalTaxesPerQuantity: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaRateAmountCashFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTotalPricingFragment.RateModes.TotalTaxesPerQuantity.self,
          IOSChinaRateAmountCashFragment.self
        ] }

        /// Specific value amounts for this rate
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
        }

        public init(
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
            "amount": amount._fieldData,
          ])
        }

        public typealias Amount = IOSChinaRateAmountCashFragment.Amount
      }
    }
  }

}
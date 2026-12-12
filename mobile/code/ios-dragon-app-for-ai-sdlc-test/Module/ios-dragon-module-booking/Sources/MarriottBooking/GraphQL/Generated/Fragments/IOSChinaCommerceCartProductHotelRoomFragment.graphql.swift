// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceCartProductHotelRoomFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceCartProductHotelRoomFragment on CommerceCartProductHotelRoom { __typename acceptedPaymentMethods { __typename ...iOSChinaHotelRoomAcceptedPaymentMethodFragment } rateDetails { __typename startDate endDate isRedemption isFna isFreeNight fnaTopOffPoints isPointSaver rate { __typename ...iOSChinaRateAmountCashFragment ...iOSChinaRateAmountCashAndPointsFragment ...iOSChinaRateAmountPointsFragment } } totalPricing { __typename feeDetails { __typename amount { __typename ...iOSChinaDttMonetaryAmountFragment } code description } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartProductHotelRoom }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("acceptedPaymentMethods", AcceptedPaymentMethods?.self),
      .field("rateDetails", [RateDetail?]?.self),
      .field("totalPricing", TotalPricing?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommerceCartProductHotelRoomFragment.self
    ] }

    /// Hotel room accepted payment methods
    public var acceptedPaymentMethods: AcceptedPaymentMethods? { __data["acceptedPaymentMethods"] }
    /// Details about the cost of the product including a nightly breakdown
    public var rateDetails: [RateDetail?]? { __data["rateDetails"] }
    /// Cost of the hotel room
    public var totalPricing: TotalPricing? { __data["totalPricing"] }

    public init(
      acceptedPaymentMethods: AcceptedPaymentMethods? = nil,
      rateDetails: [RateDetail?]? = nil,
      totalPricing: TotalPricing? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.CommerceCartProductHotelRoom.typename,
        "acceptedPaymentMethods": acceptedPaymentMethods._fieldData,
        "rateDetails": rateDetails._fieldData,
        "totalPricing": totalPricing._fieldData,
      ])
    }

    /// AcceptedPaymentMethods
    ///
    /// Parent Type: `HotelRoomAcceptedPaymentMethod`
    public struct AcceptedPaymentMethods: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAcceptedPaymentMethod }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaHotelRoomAcceptedPaymentMethodFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartProductHotelRoomFragment.AcceptedPaymentMethods.self,
        IOSChinaHotelRoomAcceptedPaymentMethodFragment.self
      ] }

      /// Accepted payment methods
      public var acceptedPaymentMethods: [AcceptedPaymentMethod?]? { __data["acceptedPaymentMethods"] }
      /// Accepted credit card brands
      public var creditCards: [CreditCard?]? { __data["creditCards"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaHotelRoomAcceptedPaymentMethodFragment: IOSChinaHotelRoomAcceptedPaymentMethodFragment { _toFragment() }
      }

      public init(
        acceptedPaymentMethods: [AcceptedPaymentMethod?]? = nil,
        creditCards: [CreditCard?]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomAcceptedPaymentMethod.typename,
          "acceptedPaymentMethods": acceptedPaymentMethods._fieldData,
          "creditCards": creditCards._fieldData,
        ])
      }

      public typealias AcceptedPaymentMethod = IOSChinaHotelRoomAcceptedPaymentMethodFragment.AcceptedPaymentMethod

      public typealias CreditCard = IOSChinaHotelRoomAcceptedPaymentMethodFragment.CreditCard
    }

    /// RateDetail
    ///
    /// Parent Type: `CommerceCartProductHotelRoomRateDetails`
    public struct RateDetail: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartProductHotelRoomRateDetails }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("startDate", BookingUXLGraph.Date?.self),
        .field("endDate", BookingUXLGraph.Date?.self),
        .field("isRedemption", Bool?.self),
        .field("isFna", Bool?.self),
        .field("isFreeNight", Bool?.self),
        .field("fnaTopOffPoints", BookingUXLGraph.BigInt?.self),
        .field("isPointSaver", Bool?.self),
        .field("rate", Rate?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.self
      ] }

      /// Start date of rate (yyyy-mm-dd)
      public var startDate: BookingUXLGraph.Date? { __data["startDate"] }
      /// End date of rate (yyyy-mm-dd)
      public var endDate: BookingUXLGraph.Date? { __data["endDate"] }
      /// Whether the night is using points to book
      public var isRedemption: Bool? { __data["isRedemption"] }
      /// Whether this night is covered by a Free Night Award
      public var isFna: Bool? { __data["isFna"] }
      /// Whether the night cost no points. This is part of "Fifth Night Free".
      public var isFreeNight: Bool? { __data["isFreeNight"] }
      /// Amount of points that need to be used in order to cover points cost above the FNA
      public var fnaTopOffPoints: BookingUXLGraph.BigInt? { __data["fnaTopOffPoints"] }
      /// Whether the points cost is at a lower "PointSaver" rate
      public var isPointSaver: Bool? { __data["isPointSaver"] }
      /// Rate details
      public var rate: Rate? { __data["rate"] }

      public init(
        startDate: BookingUXLGraph.Date? = nil,
        endDate: BookingUXLGraph.Date? = nil,
        isRedemption: Bool? = nil,
        isFna: Bool? = nil,
        isFreeNight: Bool? = nil,
        fnaTopOffPoints: BookingUXLGraph.BigInt? = nil,
        isPointSaver: Bool? = nil,
        rate: Rate? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceCartProductHotelRoomRateDetails.typename,
          "startDate": startDate,
          "endDate": endDate,
          "isRedemption": isRedemption,
          "isFna": isFna,
          "isFreeNight": isFreeNight,
          "fnaTopOffPoints": fnaTopOffPoints,
          "isPointSaver": isPointSaver,
          "rate": rate._fieldData,
        ])
      }

      /// RateDetail.Rate
      ///
      /// Parent Type: `CommerceCartProductHrrdRate`
      public struct Rate: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceCartProductHrrdRate }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsRateAmountCash.self),
          .inlineFragment(AsRateAmountCashAndPoints.self),
          .inlineFragment(AsRateAmountPoints.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.Rate.self
        ] }

        public var asRateAmountCash: AsRateAmountCash? { _asInlineFragment() }
        public var asRateAmountCashAndPoints: AsRateAmountCashAndPoints? { _asInlineFragment() }
        public var asRateAmountPoints: AsRateAmountPoints? { _asInlineFragment() }

        public init(
          __typename: String
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
          ])
        }

        /// RateDetail.Rate.AsRateAmountCash
        ///
        /// Parent Type: `RateAmountCash`
        public struct AsRateAmountCash: BookingUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.Rate
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaRateAmountCashFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.Rate.self,
            IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.Rate.AsRateAmountCash.self,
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

        /// RateDetail.Rate.AsRateAmountCashAndPoints
        ///
        /// Parent Type: `RateAmountCashAndPoints`
        public struct AsRateAmountCashAndPoints: BookingUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.Rate
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCashAndPoints }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaRateAmountCashAndPointsFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.Rate.self,
            IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.Rate.AsRateAmountCashAndPoints.self,
            IOSChinaRateAmountCashAndPointsFragment.self
          ] }

          /// Specific value amounts for this rate
          public var amount: Amount? { __data["amount"] }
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

            public var iOSChinaRateAmountCashAndPointsFragment: IOSChinaRateAmountCashAndPointsFragment { _toFragment() }
          }

          public init(
            amount: Amount? = nil,
            freeNights: Int? = nil,
            freeNightsPoints: Int? = nil,
            isSeasonalRedemption: Bool? = nil,
            points: Int? = nil,
            pointsSaved: Int? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.RateAmountCashAndPoints.typename,
              "amount": amount._fieldData,
              "freeNights": freeNights,
              "freeNightsPoints": freeNightsPoints,
              "isSeasonalRedemption": isSeasonalRedemption,
              "points": points,
              "pointsSaved": pointsSaved,
            ])
          }

          public typealias Amount = IOSChinaRateAmountCashAndPointsFragment.Amount
        }

        /// RateDetail.Rate.AsRateAmountPoints
        ///
        /// Parent Type: `RateAmountPoints`
        public struct AsRateAmountPoints: BookingUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.Rate
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountPoints }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaRateAmountPointsFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.Rate.self,
            IOSChinaCommerceCartProductHotelRoomFragment.RateDetail.Rate.AsRateAmountPoints.self,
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
      }
    }

    /// TotalPricing
    ///
    /// Parent Type: `CommerceCartProductHotelRoomTotalPricing`
    public struct TotalPricing: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartProductHotelRoomTotalPricing }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("feeDetails", [FeeDetail?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartProductHotelRoomFragment.TotalPricing.self
      ] }

      /// Fee related information for an offer or product
      public var feeDetails: [FeeDetail?]? { __data["feeDetails"] }

      public init(
        feeDetails: [FeeDetail?]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceCartProductHotelRoomTotalPricing.typename,
          "feeDetails": feeDetails._fieldData,
        ])
      }

      /// TotalPricing.FeeDetail
      ///
      /// Parent Type: `CommerceTaxAndFeeDetail`
      public struct FeeDetail: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceTaxAndFeeDetail }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("amount", Amount?.self),
          .field("code", String?.self),
          .field("description", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartProductHotelRoomFragment.TotalPricing.FeeDetail.self
        ] }

        /// The amount for tax and fee
        public var amount: Amount? { __data["amount"] }
        /// Tax and fee code
        public var code: String? { __data["code"] }
        /// Tax and fee description
        public var description: String? { __data["description"] }

        public init(
          amount: Amount? = nil,
          code: String? = nil,
          description: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceTaxAndFeeDetail.typename,
            "amount": amount._fieldData,
            "code": code,
            "description": description,
          ])
        }

        /// TotalPricing.FeeDetail.Amount
        ///
        /// Parent Type: `MonetaryAmount`
        public struct Amount: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaDttMonetaryAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartProductHotelRoomFragment.TotalPricing.FeeDetail.Amount.self,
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

}
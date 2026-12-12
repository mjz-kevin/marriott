// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomNrpAddOnsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomNrpAddOnsFragment on HotelRoomNrpAddOns { __typename id descriptions minimumQuantityAvailable name nonRoomProductType termsAndConditions { __typename cancelFee { __typename amount { __typename ...iOSChinaDttMonetaryAmountFragment } } freeCancellationUntil } totalPricing { __typename total { __typename ...iOSChinaDttMonetaryAmountFragment } taxes { __typename ...iOSChinaDttMonetaryAmountFragment } taxDetails { __typename ...iOSChinaCommerceTaxAndFeeDetailFragment } subtotal { __typename ...iOSChinaDttMonetaryAmountFragment } fees { __typename ...iOSChinaDttMonetaryAmountFragment } feeDetails { __typename ...iOSChinaCommerceTaxAndFeeDetailFragment } } endDate startDate ratePlanCode inventoryTypeCode }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomNrpAddOns }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", BookingUXLGraph.ID.self),
      .field("descriptions", [String].self),
      .field("minimumQuantityAvailable", Int?.self),
      .field("name", String?.self),
      .field("nonRoomProductType", GraphQLEnum<BookingUXLGraph.CommerceNrpAddOnType>.self),
      .field("termsAndConditions", TermsAndConditions?.self),
      .field("totalPricing", TotalPricing?.self),
      .field("endDate", BookingUXLGraph.Date?.self),
      .field("startDate", BookingUXLGraph.Date?.self),
      .field("ratePlanCode", String?.self),
      .field("inventoryTypeCode", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomNrpAddOnsFragment.self
    ] }

    /// Product or Offer Id for the non-room product add-on or offer
    public var id: BookingUXLGraph.ID { __data["id"] }
    /// Descriptions of the non room product
    public var descriptions: [String] { __data["descriptions"] }
    /// Number of request slots available for the add-on for the entire stay
    public var minimumQuantityAvailable: Int? { __data["minimumQuantityAvailable"] }
    /// Name of the non room product
    public var name: String? { __data["name"] }
    /// Type of non room product add on or non room offer
    public var nonRoomProductType: GraphQLEnum<BookingUXLGraph.CommerceNrpAddOnType> { __data["nonRoomProductType"] }
    /// Terms and conditions for the non-room product add-on
    public var termsAndConditions: TermsAndConditions? { __data["termsAndConditions"] }
    /// Total cost of the add-on
    public var totalPricing: TotalPricing? { __data["totalPricing"] }
    /// Applicable end date for each product
    public var endDate: BookingUXLGraph.Date? { __data["endDate"] }
    /// Applicable start date for each product
    public var startDate: BookingUXLGraph.Date? { __data["startDate"] }
    /// Rate plan code
    public var ratePlanCode: String? { __data["ratePlanCode"] }
    /// Business code representing an inventory type
    public var inventoryTypeCode: String? { __data["inventoryTypeCode"] }

    public init(
      id: BookingUXLGraph.ID,
      descriptions: [String],
      minimumQuantityAvailable: Int? = nil,
      name: String? = nil,
      nonRoomProductType: GraphQLEnum<BookingUXLGraph.CommerceNrpAddOnType>,
      termsAndConditions: TermsAndConditions? = nil,
      totalPricing: TotalPricing? = nil,
      endDate: BookingUXLGraph.Date? = nil,
      startDate: BookingUXLGraph.Date? = nil,
      ratePlanCode: String? = nil,
      inventoryTypeCode: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomNrpAddOns.typename,
        "id": id,
        "descriptions": descriptions,
        "minimumQuantityAvailable": minimumQuantityAvailable,
        "name": name,
        "nonRoomProductType": nonRoomProductType,
        "termsAndConditions": termsAndConditions._fieldData,
        "totalPricing": totalPricing._fieldData,
        "endDate": endDate,
        "startDate": startDate,
        "ratePlanCode": ratePlanCode,
        "inventoryTypeCode": inventoryTypeCode,
      ])
    }

    /// TermsAndConditions
    ///
    /// Parent Type: `HotelRoomNrpAddOnsTermsAndConditions`
    public struct TermsAndConditions: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomNrpAddOnsTermsAndConditions }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("cancelFee", CancelFee?.self),
        .field("freeCancellationUntil", BookingUXLGraph.DateTime?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomNrpAddOnsFragment.TermsAndConditions.self
      ] }

      /// Cancel fee, per quantity, all taxes and fees
      public var cancelFee: CancelFee? { __data["cancelFee"] }
      /// Deadline by which the room can be cancelled without charges
      public var freeCancellationUntil: BookingUXLGraph.DateTime? { __data["freeCancellationUntil"] }

      public init(
        cancelFee: CancelFee? = nil,
        freeCancellationUntil: BookingUXLGraph.DateTime? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomNrpAddOnsTermsAndConditions.typename,
          "cancelFee": cancelFee._fieldData,
          "freeCancellationUntil": freeCancellationUntil,
        ])
      }

      /// TermsAndConditions.CancelFee
      ///
      /// Parent Type: `RateAmountCash`
      public struct CancelFee: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("amount", Amount?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomNrpAddOnsFragment.TermsAndConditions.CancelFee.self
        ] }

        /// Specific value amounts for this rate
        public var amount: Amount? { __data["amount"] }

        public init(
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
            "amount": amount._fieldData,
          ])
        }

        /// TermsAndConditions.CancelFee.Amount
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
            IOSChinaHotelRoomNrpAddOnsFragment.TermsAndConditions.CancelFee.Amount.self,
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

    /// TotalPricing
    ///
    /// Parent Type: `HotelRoomNrpAddOnsTotalPricing`
    public struct TotalPricing: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomNrpAddOnsTotalPricing }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("total", Total?.self),
        .field("taxes", Taxes?.self),
        .field("taxDetails", [TaxDetail?]?.self),
        .field("subtotal", Subtotal?.self),
        .field("fees", Fees?.self),
        .field("feeDetails", [FeeDetail?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomNrpAddOnsFragment.TotalPricing.self
      ] }

      /// Price of add-on with taxes and fees
      public var total: Total? { __data["total"] }
      /// Amount of tax to be added to subtotal
      public var taxes: Taxes? { __data["taxes"] }
      /// Tax related information for an offer or product
      public var taxDetails: [TaxDetail?]? { __data["taxDetails"] }
      /// Price of add-on before taxes and fees
      public var subtotal: Subtotal? { __data["subtotal"] }
      /// Amount of fees to be added to subtotal
      public var fees: Fees? { __data["fees"] }
      /// Fee related information for the non-room product add-on
      public var feeDetails: [FeeDetail?]? { __data["feeDetails"] }

      public init(
        total: Total? = nil,
        taxes: Taxes? = nil,
        taxDetails: [TaxDetail?]? = nil,
        subtotal: Subtotal? = nil,
        fees: Fees? = nil,
        feeDetails: [FeeDetail?]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomNrpAddOnsTotalPricing.typename,
          "total": total._fieldData,
          "taxes": taxes._fieldData,
          "taxDetails": taxDetails._fieldData,
          "subtotal": subtotal._fieldData,
          "fees": fees._fieldData,
          "feeDetails": feeDetails._fieldData,
        ])
      }

      /// TotalPricing.Total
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
          IOSChinaHotelRoomNrpAddOnsFragment.TotalPricing.Total.self,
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
          IOSChinaHotelRoomNrpAddOnsFragment.TotalPricing.Taxes.self,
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

      /// TotalPricing.TaxDetail
      ///
      /// Parent Type: `CommerceTaxAndFeeDetail`
      public struct TaxDetail: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceTaxAndFeeDetail }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaCommerceTaxAndFeeDetailFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomNrpAddOnsFragment.TotalPricing.TaxDetail.self,
          IOSChinaCommerceTaxAndFeeDetailFragment.self
        ] }

        /// Tax and fee code
        public var code: String? { __data["code"] }
        /// Tax and fee description
        public var description: String? { __data["description"] }
        /// The amount for tax and fee
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaCommerceTaxAndFeeDetailFragment: IOSChinaCommerceTaxAndFeeDetailFragment { _toFragment() }
        }

        public init(
          code: String? = nil,
          description: String? = nil,
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceTaxAndFeeDetail.typename,
            "code": code,
            "description": description,
            "amount": amount._fieldData,
          ])
        }

        public typealias Amount = IOSChinaCommerceTaxAndFeeDetailFragment.Amount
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
          IOSChinaHotelRoomNrpAddOnsFragment.TotalPricing.Subtotal.self,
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
          IOSChinaHotelRoomNrpAddOnsFragment.TotalPricing.Fees.self,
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

      /// TotalPricing.FeeDetail
      ///
      /// Parent Type: `CommerceTaxAndFeeDetail`
      public struct FeeDetail: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceTaxAndFeeDetail }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaCommerceTaxAndFeeDetailFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomNrpAddOnsFragment.TotalPricing.FeeDetail.self,
          IOSChinaCommerceTaxAndFeeDetailFragment.self
        ] }

        /// Tax and fee code
        public var code: String? { __data["code"] }
        /// Tax and fee description
        public var description: String? { __data["description"] }
        /// The amount for tax and fee
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaCommerceTaxAndFeeDetailFragment: IOSChinaCommerceTaxAndFeeDetailFragment { _toFragment() }
        }

        public init(
          code: String? = nil,
          description: String? = nil,
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceTaxAndFeeDetail.typename,
            "code": code,
            "description": description,
            "amount": amount._fieldData,
          ])
        }

        public typealias Amount = IOSChinaCommerceTaxAndFeeDetailFragment.Amount
      }
    }
  }

}
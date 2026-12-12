// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment on CommerceOrderItemProductHotelSleepingRoomSegment { __typename id product { __typename id basicInformation { __typename ...iOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment } media { __typename photoGallery(limit: $hotelRoomPhotoGalleryLimit) { __typename ...iOSChinaTripsCommerceProductImageConnectionFragment } } termsAndConditions { __typename ...iOSChinaTripsHotelRoomTermsAndConditionsFragment } quantity rate { __typename ...iOSChinaTripsCommerceOrderProductHotelRoomRateFragment } rateDetails { __typename ...iOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment } totalPricing { __typename ...iOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment } guestCount { __typename childAges numberInParty numberOfAdults numberOfChildren } totalRate { __typename rateAmountsByMode { __typename average { __typename fees { __typename ...iOSChinaTripsMonetaryAmountFragment } subtotal { __typename ...iOSChinaTripsMonetaryAmountFragment } taxes { __typename ...iOSChinaTripsMonetaryAmountFragment } total { __typename ...iOSChinaTripsMonetaryAmountFragment } } } } } startDate endDate hasNonRoomProductAddOns addOns { __typename id status startDate endDate description category { __typename ...iOSChinaTripsLookupFragment } maxAllowableRequests numberOfRequestSlots requestCode } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelSleepingRoomSegment }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID.self),
      .field("product", Product?.self),
      .field("startDate", TripsUXLGraph.Date?.self),
      .field("endDate", TripsUXLGraph.Date?.self),
      .field("hasNonRoomProductAddOns", Bool?.self),
      .field("addOns", [AddOn?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.self
    ] }

    /// Identifies the segment inside the reservation all along the reservation life
    public var id: TripsUXLGraph.ID { __data["id"] }
    /// Product for this segment such as a hotel room
    public var product: Product? { __data["product"] }
    /// Start date or checkIn date
    public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
    /// End date or checkOut date
    public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
    /// This is true for parent segment which has child segments with non room products within the reservation
    public var hasNonRoomProductAddOns: Bool? { __data["hasNonRoomProductAddOns"] }
    /// Details regarding the add-ons (guaranteed or non guaranteed for Marsha/DSP, non guaranteed for ACRS), also called as special requests, attached to an order or reservation
    public var addOns: [AddOn?]? { __data["addOns"] }

    /// Product
    ///
    /// Parent Type: `CommerceOrderProductHotelRoom`
    public struct Product: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoom }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", TripsUXLGraph.ID.self),
        .field("basicInformation", BasicInformation?.self),
        .field("media", Media?.self),
        .field("termsAndConditions", TermsAndConditions?.self),
        .field("quantity", Int?.self),
        .field("rate", Rate?.self),
        .field("rateDetails", [RateDetail?]?.self),
        .field("totalPricing", TotalPricing?.self),
        .field("guestCount", GuestCount?.self),
        .field("totalRate", TotalRate?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.self
      ] }

      /// Unique identifier for the product or offer
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Basic information about the hotel room
      public var basicInformation: BasicInformation? { __data["basicInformation"] }
      /// Photos of the product
      public var media: Media? { __data["media"] }
      /// Hotel room terms & conditions
      public var termsAndConditions: TermsAndConditions? { __data["termsAndConditions"] }
      /// How many of the product
      public var quantity: Int? { __data["quantity"] }
      /// High level information about the rate for the product
      public var rate: Rate? { __data["rate"] }
      /// Details about the cost of the product including a nightly breakdown
      public var rateDetails: [RateDetail?]? { __data["rateDetails"] }
      /// Cost of the hotel room
      public var totalPricing: TotalPricing? { __data["totalPricing"] }
      /// Number of guests and child ages
      public var guestCount: GuestCount? { __data["guestCount"] }
      /// Cost of the hotel room (detailed)
      public var totalRate: TotalRate? { __data["totalRate"] }

      /// Product.BasicInformation
      ///
      /// Parent Type: `CommerceOrderProductHotelRoomBasicInformation`
      public struct BasicInformation: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomBasicInformation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.BasicInformation.self,
          IOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment.self
        ] }

        /// Product name i.e. guest room
        public var name: String? { __data["name"] }
        /// Reservation end date in YYYY-MM-DD format
        public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
        /// Product description i.e. 1 queen
        public var description: String? { __data["description"] }
        /// Reservation start date in YYYY-MM-DD format
        public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
        /// Requested rooms
        public var roomsRequested: Int? { __data["roomsRequested"] }
        /// The product rate is a CRS redemption rate
        public var isRedemption: Bool? { __data["isRedemption"] }
        /// Number of nights in reservation
        public var lengthOfStay: Int? { __data["lengthOfStay"] }
        /// Name, description
        public var longDescription: String? { __data["longDescription"] }
        /// Indicates whether the rate is from MARSHA, DSP or ACRS
        public var sourceOfRate: GraphQLEnum<TripsUXLGraph.CommerceProductRateSource>? { __data["sourceOfRate"] }
        /// Inventory Type
        public var type: String? { __data["type"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment: IOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment { _toFragment() }
        }
      }

      /// Product.Media
      ///
      /// Parent Type: `CommerceOrderProductHotelRoomMedia`
      public struct Media: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomMedia }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("photoGallery", PhotoGallery?.self, arguments: ["limit": .variable("hotelRoomPhotoGalleryLimit")]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.Media.self
        ] }

        /// Photos of the room tagged for a photo gallery (from DAC API)
        public var photoGallery: PhotoGallery? { __data["photoGallery"] }

        /// Product.Media.PhotoGallery
        ///
        /// Parent Type: `CommerceProductImageConnection`
        public struct PhotoGallery: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceProductImageConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaTripsCommerceProductImageConnectionFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.Media.PhotoGallery.self,
            IOSChinaTripsCommerceProductImageConnectionFragment.self
          ] }

          /// Product image connection edges
          public var edges: [Edge?]? { __data["edges"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsCommerceProductImageConnectionFragment: IOSChinaTripsCommerceProductImageConnectionFragment { _toFragment() }
          }

          public typealias Edge = IOSChinaTripsCommerceProductImageConnectionFragment.Edge
        }
      }

      /// Product.TermsAndConditions
      ///
      /// Parent Type: `HotelRoomTermsAndConditions`
      public struct TermsAndConditions: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditions }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsHotelRoomTermsAndConditionsFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.TermsAndConditions.self,
          IOSChinaTripsHotelRoomTermsAndConditionsFragment.self
        ] }

        /// Cancel fee, per quantity, all taxes and fees
        public var cancelFee: CancelFee? { __data["cancelFee"] }
        /// Policies related to cancellation
        public var cancellationPolicy: CancellationPolicy? { __data["cancellationPolicy"] }
        /// Certificates required at check-in
        public var certificationRequired: Bool? { __data["certificationRequired"] }
        /// Policies related to deposit
        public var depositPolicy: DepositPolicy? { __data["depositPolicy"] }
        /// Deadline by which the room can be cancelled without charges
        public var freeCancellationUntil: TripsUXLGraph.DateTime? { __data["freeCancellationUntil"] }
        /// Policies related to guarantee
        public var guaranteePolicy: GuaranteePolicy? { __data["guaranteePolicy"] }
        /// Hotel room maximum occupancy
        public var maximumOccupancy: Int? { __data["maximumOccupancy"] }
        /// If terms & conditions are required to be accepted
        public var mustAcceptTermsAndConditions: Bool? { __data["mustAcceptTermsAndConditions"] }
        /// rewardBenefit
        public var rewardBenefit: RewardBenefit? { __data["rewardBenefit"] }
        /// Container of rules
        public var rules: [Rule?]? { __data["rules"] }
        /// Id Required at check-in
        public var verificationRequired: Bool? { __data["verificationRequired"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsHotelRoomTermsAndConditionsFragment: IOSChinaTripsHotelRoomTermsAndConditionsFragment { _toFragment() }
        }

        public typealias CancelFee = IOSChinaTripsHotelRoomTermsAndConditionsFragment.CancelFee

        public typealias CancellationPolicy = IOSChinaTripsHotelRoomTermsAndConditionsFragment.CancellationPolicy

        public typealias DepositPolicy = IOSChinaTripsHotelRoomTermsAndConditionsFragment.DepositPolicy

        public typealias GuaranteePolicy = IOSChinaTripsHotelRoomTermsAndConditionsFragment.GuaranteePolicy

        public typealias RewardBenefit = IOSChinaTripsHotelRoomTermsAndConditionsFragment.RewardBenefit

        public typealias Rule = IOSChinaTripsHotelRoomTermsAndConditionsFragment.Rule
      }

      /// Product.Rate
      ///
      /// Parent Type: `CommerceOrderProductHotelRoomRate`
      public struct Rate: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomRate }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceOrderProductHotelRoomRateFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.Rate.self,
          IOSChinaTripsCommerceOrderProductHotelRoomRateFragment.self
        ] }

        /// Name of rate
        public var name: String? { __data["name"] }
        /// Description of rate
        public var description: String? { __data["description"] }
        /// Code for this rate plan (example: AP7A)
        public var ratePlanCode: String? { __data["ratePlanCode"] }
        /// The rate type code or redemption type code
        public var ratePlanType: RatePlanType? { __data["ratePlanType"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderProductHotelRoomRateFragment: IOSChinaTripsCommerceOrderProductHotelRoomRateFragment { _toFragment() }
        }

        public typealias RatePlanType = IOSChinaTripsCommerceOrderProductHotelRoomRateFragment.RatePlanType
      }

      /// Product.RateDetail
      ///
      /// Parent Type: `CommerceOrderProductHotelRoomRateDetails`
      public struct RateDetail: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomRateDetails }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.RateDetail.self,
          IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.self
        ] }

        /// Combination of awardType and awardNumber for the night.
        public var awardDetails: [AwardDetail?]? { __data["awardDetails"] }
        /// Rate plan code
        public var id: String? { __data["id"] }
        /// Rate name
        public var name: String? { __data["name"] }
        /// Rate description
        public var description: String? { __data["description"] }
        /// Rate details broken down by modes
        public var rate: Rate? { __data["rate"] }
        /// Whether this night is covered by a Free Night Award
        public var isFna: Bool? { __data["isFna"] }
        /// Whether the night cost no points. This is part of "Fifth Night Free".
        public var isFreeNight: Bool? { __data["isFreeNight"] }
        /// Whether the night is using points to book
        public var isRedemption: Bool? { __data["isRedemption"] }
        /// Number of days for the reservation
        public var lengthOfStay: Int? { __data["lengthOfStay"] }
        /// Start date of rate (yyyy-mm-dd)
        public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
        /// End date of rate (yyyy-mm-dd)
        public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
        /// Amount of points that need to be used in order to cover points cost above the FNA
        public var fnaTopOffPoints: TripsUXLGraph.BigInt? { __data["fnaTopOffPoints"] }
        /// Amount of points required for the a better room. These points must be deducted even for a free night
        public var upgradePoints: TripsUXLGraph.BigInt? { __data["upgradePoints"] }
        /// The category of rate plan
        public var ratePlanCategory: String? { __data["ratePlanCategory"] }
        /// Type of rate plan
        public var ratePlanType: String? { __data["ratePlanType"] }
        /// Set of enums describing the rate plan type
        public var ratePlanTypeDescription: String? { __data["ratePlanTypeDescription"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment: IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment { _toFragment() }
        }

        public typealias AwardDetail = IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.AwardDetail

        public typealias Rate = IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate
      }

      /// Product.TotalPricing
      ///
      /// Parent Type: `CommerceOrderProductHotelRoomTotalPricing`
      public struct TotalPricing: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomTotalPricing }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.TotalPricing.self,
          IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.self
        ] }

        /// Fee related information for an offer or product
        public var feeDetails: [FeeDetail?]? { __data["feeDetails"] }
        /// Amount of fees to be added to subtotal
        public var fees: Fees? { __data["fees"] }
        /// Price product before taxes and fees
        public var subtotal: Subtotal? { __data["subtotal"] }
        /// Tax related information for an offer or product
        public var taxDetails: [TaxDetail?]? { __data["taxDetails"] }
        /// Amount of tax to be added to subtotal
        public var taxes: Taxes? { __data["taxes"] }
        /// Price of product with taxes and fees
        public var total: Total? { __data["total"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment: IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment { _toFragment() }
        }

        public typealias FeeDetail = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.FeeDetail

        public typealias Fees = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Fees

        public typealias Subtotal = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Subtotal

        public typealias TaxDetail = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.TaxDetail

        public typealias Taxes = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Taxes

        public typealias Total = IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.Total
      }

      /// Product.GuestCount
      ///
      /// Parent Type: `CommerceGuestCount`
      public struct GuestCount: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestCount }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("childAges", [Int?]?.self),
          .field("numberInParty", Int?.self),
          .field("numberOfAdults", Int?.self),
          .field("numberOfChildren", Int?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.GuestCount.self
        ] }

        /// How old are the children who will be in this room
        public var childAges: [Int?]? { __data["childAges"] }
        /// How many people will be staying in the room
        public var numberInParty: Int? { __data["numberInParty"] }
        /// Number of adults in party
        public var numberOfAdults: Int? { __data["numberOfAdults"] }
        /// Number of children in party
        public var numberOfChildren: Int? { __data["numberOfChildren"] }
      }

      /// Product.TotalRate
      ///
      /// Parent Type: `CommerceOrderProductHotelRoomTotalRate`
      public struct TotalRate: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomTotalRate }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("rateAmountsByMode", RateAmountsByMode?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.TotalRate.self
        ] }

        /// Rates by modes, such as average daily, highest, etc
        public var rateAmountsByMode: RateAmountsByMode? { __data["rateAmountsByMode"] }

        /// Product.TotalRate.RateAmountsByMode
        ///
        /// Parent Type: `CommerceOrderProductHotelRoomTotalRateRateAmountsByMode`
        public struct RateAmountsByMode: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomTotalRateRateAmountsByMode }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("average", Average?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.TotalRate.RateAmountsByMode.self
          ] }

          /// Average nightly rate
          public var average: Average? { __data["average"] }

          /// Product.TotalRate.RateAmountsByMode.Average
          ///
          /// Parent Type: `CommerceOrderProductHotelRoomTotalRateRateAmounts`
          public struct Average: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomTotalRateRateAmounts }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("fees", Fees?.self),
              .field("subtotal", Subtotal?.self),
              .field("taxes", Taxes?.self),
              .field("total", Total?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.TotalRate.RateAmountsByMode.Average.self
            ] }

            /// Amount of fees to be added to subtotal
            public var fees: Fees? { __data["fees"] }
            /// Price product before taxes and fees
            public var subtotal: Subtotal? { __data["subtotal"] }
            /// Amount of tax to be added to subtotal
            public var taxes: Taxes? { __data["taxes"] }
            /// Price of product with taxes and fees
            public var total: Total? { __data["total"] }

            /// Product.TotalRate.RateAmountsByMode.Average.Fees
            ///
            /// Parent Type: `MonetaryAmount`
            public struct Fees: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaTripsMonetaryAmountFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.TotalRate.RateAmountsByMode.Average.Fees.self,
                IOSChinaTripsMonetaryAmountFragment.self
              ] }

              /// Big Value
              public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
              /// Currency for the value
              public var currency: String { __data["currency"] }
              /// Number of decimal points to apply to the value
              public var decimalPoint: Int? { __data["decimalPoint"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
              }
            }

            /// Product.TotalRate.RateAmountsByMode.Average.Subtotal
            ///
            /// Parent Type: `MonetaryAmount`
            public struct Subtotal: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaTripsMonetaryAmountFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.TotalRate.RateAmountsByMode.Average.Subtotal.self,
                IOSChinaTripsMonetaryAmountFragment.self
              ] }

              /// Big Value
              public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
              /// Currency for the value
              public var currency: String { __data["currency"] }
              /// Number of decimal points to apply to the value
              public var decimalPoint: Int? { __data["decimalPoint"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
              }
            }

            /// Product.TotalRate.RateAmountsByMode.Average.Taxes
            ///
            /// Parent Type: `MonetaryAmount`
            public struct Taxes: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaTripsMonetaryAmountFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.TotalRate.RateAmountsByMode.Average.Taxes.self,
                IOSChinaTripsMonetaryAmountFragment.self
              ] }

              /// Big Value
              public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
              /// Currency for the value
              public var currency: String { __data["currency"] }
              /// Number of decimal points to apply to the value
              public var decimalPoint: Int? { __data["decimalPoint"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
              }
            }

            /// Product.TotalRate.RateAmountsByMode.Average.Total
            ///
            /// Parent Type: `MonetaryAmount`
            public struct Total: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaTripsMonetaryAmountFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product.TotalRate.RateAmountsByMode.Average.Total.self,
                IOSChinaTripsMonetaryAmountFragment.self
              ] }

              /// Big Value
              public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
              /// Currency for the value
              public var currency: String { __data["currency"] }
              /// Number of decimal points to apply to the value
              public var decimalPoint: Int? { __data["decimalPoint"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
              }
            }
          }
        }
      }
    }

    /// AddOn
    ///
    /// Parent Type: `CommerceOrderAddOn`
    public struct AddOn: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderAddOn }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", String?.self),
        .field("status", GraphQLEnum<TripsUXLGraph.ProductAddOnRequestStatus>?.self),
        .field("startDate", TripsUXLGraph.Date?.self),
        .field("endDate", TripsUXLGraph.Date?.self),
        .field("description", String?.self),
        .field("category", Category?.self),
        .field("maxAllowableRequests", Int?.self),
        .field("numberOfRequestSlots", Int?.self),
        .field("requestCode", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.AddOn.self
      ] }

      /// Sequence number representing id of this object, example: SPR001
      public var id: String? { __data["id"] }
      /// Status of add-on request, i.e. guaranteed, denied, requested, etc.
      public var status: GraphQLEnum<TripsUXLGraph.ProductAddOnRequestStatus>? { __data["status"] }
      /// Start date for add-on request, YYYY-MM-DD
      public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
      /// End date for add-on request, YYYY-MM-DD
      public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
      /// Description of add-on
      public var description: String? { __data["description"] }
      /// Add-on category, i.e. kitchen type, bed type, accessibility, etc.
      public var category: Category? { __data["category"] }
      /// Maximum number of preferences that can be specified
      public var maxAllowableRequests: Int? { __data["maxAllowableRequests"] }
      /// Number of units of the add-on requested
      public var numberOfRequestSlots: Int? { __data["numberOfRequestSlots"] }
      /// Request code of special request preference or add-on
      public var requestCode: String? { __data["requestCode"] }

      /// AddOn.Category
      ///
      /// Parent Type: `Lookup`
      public struct Category: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsLookupFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.AddOn.Category.self,
          IOSChinaTripsLookupFragment.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language  label
        public var label: String? { __data["label"] }
        /// In-language description
        public var description: String? { __data["description"] }
        /// The enumeration code for this lookup value
        public var enumCode: String? { __data["enumCode"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsLookupFragment: IOSChinaTripsLookupFragment { _toFragment() }
        }
      }
    }
  }

}
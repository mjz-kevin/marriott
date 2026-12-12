// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment on CommerceOrderProductHotelRoomRateDetails { __typename awardDetails { __typename awardNumber awardTypeCode } id name description rate { __typename ...iOSChinaTripsCommerceOrderProductHrrdRateFragment } isFna isFreeNight isRedemption lengthOfStay startDate endDate fnaTopOffPoints upgradePoints ratePlanCategory ratePlanType ratePlanTypeDescription }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomRateDetails }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("awardDetails", [AwardDetail?]?.self),
      .field("id", String?.self),
      .field("name", String?.self),
      .field("description", String?.self),
      .field("rate", Rate?.self),
      .field("isFna", Bool?.self),
      .field("isFreeNight", Bool?.self),
      .field("isRedemption", Bool?.self),
      .field("lengthOfStay", Int?.self),
      .field("startDate", TripsUXLGraph.Date?.self),
      .field("endDate", TripsUXLGraph.Date?.self),
      .field("fnaTopOffPoints", TripsUXLGraph.BigInt?.self),
      .field("upgradePoints", TripsUXLGraph.BigInt?.self),
      .field("ratePlanCategory", String?.self),
      .field("ratePlanType", String?.self),
      .field("ratePlanTypeDescription", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// AwardDetail
    ///
    /// Parent Type: `CommerceProductRateDetailAwardDetails`
    public struct AwardDetail: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceProductRateDetailAwardDetails }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("awardNumber", String?.self),
        .field("awardTypeCode", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.AwardDetail.self
      ] }

      /// The certificate or award's number if attached to this night. Note that the 'other certificate' or 'award like but points redemption types' like STAN, SAVR, UPGR, etc. also have an award number associated to it
      public var awardNumber: String? { __data["awardNumber"] }
      /// If this night has any certificate/award attached then its code else, 'other certificate' or 'award like but points redemption types' for e.g. STAN, SAVR, UPGR, CAPT, etc
      public var awardTypeCode: String? { __data["awardTypeCode"] }
    }

    /// Rate
    ///
    /// Parent Type: `CommerceOrderProductHrrdRate`
    public struct Rate: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceOrderProductHrrdRate }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceOrderProductHrrdRateFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate.self
      ] }

      public var asRateAmountCash: AsRateAmountCash? { _asInlineFragment() }
      public var asRateAmountCashAndPoints: AsRateAmountCashAndPoints? { _asInlineFragment() }
      public var asRateAmountPoints: AsRateAmountPoints? { _asInlineFragment() }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceOrderProductHrrdRateFragment: IOSChinaTripsCommerceOrderProductHrrdRateFragment { _toFragment() }
      }

      /// Rate.AsRateAmountCash
      ///
      /// Parent Type: `RateAmountCash`
      public struct AsRateAmountCash: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmountCash }
        @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate.self,
          IOSChinaTripsCommerceOrderProductHrrdRateFragment.AsRateAmountCash.self,
          IOSChinaTripsRateAmountCashFragment.self
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate.self,
          IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate.AsRateAmountCash.self,
          IOSChinaTripsCommerceOrderProductHrrdRateFragment.self,
          IOSChinaTripsCommerceOrderProductHrrdRateFragment.AsRateAmountCash.self,
          IOSChinaTripsRateAmountCashFragment.self
        ] }

        /// Specific value amounts for this rate
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderProductHrrdRateFragment: IOSChinaTripsCommerceOrderProductHrrdRateFragment { _toFragment() }
          public var iOSChinaTripsRateAmountCashFragment: IOSChinaTripsRateAmountCashFragment { _toFragment() }
        }

        public typealias Amount = IOSChinaTripsRateAmountCashFragment.Amount
      }

      /// Rate.AsRateAmountCashAndPoints
      ///
      /// Parent Type: `RateAmountCashAndPoints`
      public struct AsRateAmountCashAndPoints: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmountCashAndPoints }
        @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate.self,
          IOSChinaTripsCommerceOrderProductHrrdRateFragment.AsRateAmountCashAndPoints.self,
          IOSChinaTripsRateAmountCashAndPointsFragment.self
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate.self,
          IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate.AsRateAmountCashAndPoints.self,
          IOSChinaTripsCommerceOrderProductHrrdRateFragment.self,
          IOSChinaTripsCommerceOrderProductHrrdRateFragment.AsRateAmountCashAndPoints.self,
          IOSChinaTripsRateAmountCashAndPointsFragment.self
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

          public var iOSChinaTripsCommerceOrderProductHrrdRateFragment: IOSChinaTripsCommerceOrderProductHrrdRateFragment { _toFragment() }
          public var iOSChinaTripsRateAmountCashAndPointsFragment: IOSChinaTripsRateAmountCashAndPointsFragment { _toFragment() }
        }

        public typealias Amount = IOSChinaTripsRateAmountCashAndPointsFragment.Amount
      }

      /// Rate.AsRateAmountPoints
      ///
      /// Parent Type: `RateAmountPoints`
      public struct AsRateAmountPoints: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmountPoints }
        @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate.self,
          IOSChinaTripsCommerceOrderProductHrrdRateFragment.AsRateAmountPoints.self,
          IOSChinaTripsRateAmountPointsFragment.self
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate.self,
          IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.Rate.AsRateAmountPoints.self,
          IOSChinaTripsCommerceOrderProductHrrdRateFragment.self,
          IOSChinaTripsCommerceOrderProductHrrdRateFragment.AsRateAmountPoints.self,
          IOSChinaTripsRateAmountPointsFragment.self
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

          public var iOSChinaTripsCommerceOrderProductHrrdRateFragment: IOSChinaTripsCommerceOrderProductHrrdRateFragment { _toFragment() }
          public var iOSChinaTripsRateAmountPointsFragment: IOSChinaTripsRateAmountPointsFragment { _toFragment() }
        }
      }
    }
  }

}
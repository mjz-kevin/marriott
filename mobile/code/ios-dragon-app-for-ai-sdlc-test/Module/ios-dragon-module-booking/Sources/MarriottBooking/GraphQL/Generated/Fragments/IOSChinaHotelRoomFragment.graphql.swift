// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomFragment on HotelRoom { __typename id availabilityAttributes { __typename ...iOSChinaHotelRoomAvailabilityAttributesFragment } totalPricing { __typename ...iOSChinaHotelRoomTotalPricingFragment } basicInformation { __typename ...iOSChinaHotelRoomBasicInformationFragment } rates { __typename ...iOSChinaHotelRoomRateFragment } roomDetails { __typename ...iOSChinaHotelRoomRoomDetailsFragment } roomAttributes { __typename ...iOSChinaHotelRoomAttributeFragment } rateDetails { __typename ...iOSChinaHotelRoomRateDetailsFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoom }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", BookingUXLGraph.ID.self),
      .field("availabilityAttributes", AvailabilityAttributes?.self),
      .field("totalPricing", TotalPricing?.self),
      .field("basicInformation", BasicInformation?.self),
      .field("rates", Rates?.self),
      .field("roomDetails", RoomDetails?.self),
      .field("roomAttributes", [RoomAttribute?]?.self),
      .field("rateDetails", [RateDetail?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomFragment.self
    ] }

    /// Hotel room product Id
    public var id: BookingUXLGraph.ID { __data["id"] }
    /// Hotel room availability attributes
    public var availabilityAttributes: AvailabilityAttributes? { __data["availabilityAttributes"] }
    /// Hotel room total pricing with all rates
    public var totalPricing: TotalPricing? { __data["totalPricing"] }
    /// Hotel room basic information
    public var basicInformation: BasicInformation? { __data["basicInformation"] }
    /// Hotel room rates
    public var rates: Rates? { __data["rates"] }
    /// Hotel Room Details
    public var roomDetails: RoomDetails? { __data["roomDetails"] }
    /// Hotel room attributes, ERS properties only
    public var roomAttributes: [RoomAttribute?]? { __data["roomAttributes"] }
    /// Hotel room rate details
    public var rateDetails: [RateDetail?]? { __data["rateDetails"] }

    public init(
      id: BookingUXLGraph.ID,
      availabilityAttributes: AvailabilityAttributes? = nil,
      totalPricing: TotalPricing? = nil,
      basicInformation: BasicInformation? = nil,
      rates: Rates? = nil,
      roomDetails: RoomDetails? = nil,
      roomAttributes: [RoomAttribute?]? = nil,
      rateDetails: [RateDetail?]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoom.typename,
        "id": id,
        "availabilityAttributes": availabilityAttributes._fieldData,
        "totalPricing": totalPricing._fieldData,
        "basicInformation": basicInformation._fieldData,
        "rates": rates._fieldData,
        "roomDetails": roomDetails._fieldData,
        "roomAttributes": roomAttributes._fieldData,
        "rateDetails": rateDetails._fieldData,
      ])
    }

    /// AvailabilityAttributes
    ///
    /// Parent Type: `HotelRoomAvailabilityAttributes`
    public struct AvailabilityAttributes: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAvailabilityAttributes }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaHotelRoomAvailabilityAttributesFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomFragment.AvailabilityAttributes.self,
        IOSChinaHotelRoomAvailabilityAttributesFragment.self
      ] }

      /// If room is in low quantity available
      public var isNearSellout: Bool? { __data["isNearSellout"] }
      /// If room requires platinum membership privilege to book
      public var isPlatinumPrivilege: Bool? { __data["isPlatinumPrivilege"] }
      /// Category of rate
      public var productRateCategory: ProductRateCategory? { __data["productRateCategory"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaHotelRoomAvailabilityAttributesFragment: IOSChinaHotelRoomAvailabilityAttributesFragment { _toFragment() }
      }

      public init(
        isNearSellout: Bool? = nil,
        isPlatinumPrivilege: Bool? = nil,
        productRateCategory: ProductRateCategory? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomAvailabilityAttributes.typename,
          "isNearSellout": isNearSellout,
          "isPlatinumPrivilege": isPlatinumPrivilege,
          "productRateCategory": productRateCategory._fieldData,
        ])
      }

      public typealias ProductRateCategory = IOSChinaHotelRoomAvailabilityAttributesFragment.ProductRateCategory
    }

    /// TotalPricing
    ///
    /// Parent Type: `HotelRoomTotalPricing`
    public struct TotalPricing: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTotalPricing }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaHotelRoomTotalPricingFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomFragment.TotalPricing.self,
        IOSChinaHotelRoomTotalPricingFragment.self
      ] }

      /// Product Quantity
      public var quantity: Int? { __data["quantity"] }
      /// Rate details broken down by modes
      public var rateModes: RateModes? { __data["rateModes"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaHotelRoomTotalPricingFragment: IOSChinaHotelRoomTotalPricingFragment { _toFragment() }
      }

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

      public typealias RateModes = IOSChinaHotelRoomTotalPricingFragment.RateModes
    }

    /// BasicInformation
    ///
    /// Parent Type: `HotelRoomBasicInformation`
    public struct BasicInformation: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomBasicInformation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaHotelRoomBasicInformationFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomFragment.BasicInformation.self,
        IOSChinaHotelRoomBasicInformationFragment.self
      ] }

      /// Actual Rooms Available, exists only for ERS
      public var actualRoomsAvailable: Int? { __data["actualRoomsAvailable"] }
      /// Rooms for sleeping or Rooms for meeting
      public var category: Category? { __data["category"] }
      /// Whether the product offers a club level
      public var clubLevel: Bool? { __data["clubLevel"] }
      /// Whether the product requires a deposit
      public var depositRequired: Bool? { __data["depositRequired"] }
      /// Product description i.e. 1 queen
      public var description: String? { __data["description"] }
      /// Direct Children, exists only for ERS
      public var directChildren: [String?]? { __data["directChildren"] }
      /// Direct Parents, exists only for ERS
      public var directParents: [String?]? { __data["directParents"] }
      /// Reservation end date in YYYY-MM-DD format
      public var endDate: BookingUXLGraph.Date? { __data["endDate"] }
      /// Last possible cancellation time in UTC: YYYY-MM-DDTHH:MM:SSZ, i.e. 2021-08-25T00:00:00Z
      public var freeCancellationUntil: BookingUXLGraph.DateTime? { __data["freeCancellationUntil"] }
      /// The product is designated to be property sell only
      public var isHousingProtected: Bool? { __data["isHousingProtected"] }
      /// Whether rate is for members only
      public var isMembersOnly: Bool? { __data["isMembersOnly"] }
      /// The product rate is a MARSHA redemption rate
      public var isRedemption: Bool? { __data["isRedemption"] }
      /// For DSP properties, whether this room is a representative room or an 'add-on' room
      public var isRepresentativeRoom: Bool? { __data["isRepresentativeRoom"] }
      /// Number of nights in reservation
      public var lengthOfStay: Int? { __data["lengthOfStay"] }
      /// Name, description
      public var longDescription: String? { __data["longDescription"] }
      /// Product name i.e. guest room
      public var name: String? { __data["name"] }
      /// 'Offered', 'Available', 'Unavailable', 'Protected', 'Held', or 'Booked'
      public var productStatus: GraphQLEnum<BookingUXLGraph.HotelRoomStatus>? { __data["productStatus"] }
      /// Hotel room basic info rate plan
      public var ratePlan: [RatePlan?]? { __data["ratePlan"] }
      /// Available Rooms, exists only for ERS
      public var roomsAvailable: Int? { __data["roomsAvailable"] }
      /// Requested rooms, exists only for ERS
      public var roomsRequested: Int? { __data["roomsRequested"] }
      /// Indicates whether the rate is from MARSHA, DSP or ACRS
      public var sourceOfRate: GraphQLEnum<BookingUXLGraph.CommerceProductRateSource>? { __data["sourceOfRate"] }
      /// Reservation start date in YYYY-MM-DD format
      public var startDate: BookingUXLGraph.Date? { __data["startDate"] }
      /// 'Offered', 'Available', 'Unavailable', 'Protected', 'Held', or 'Booked'
      public var status: Status? { __data["status"] }
      /// Room Type
      public var type: String? { __data["type"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaHotelRoomBasicInformationFragment: IOSChinaHotelRoomBasicInformationFragment { _toFragment() }
      }

      public init(
        actualRoomsAvailable: Int? = nil,
        category: Category? = nil,
        clubLevel: Bool? = nil,
        depositRequired: Bool? = nil,
        description: String? = nil,
        directChildren: [String?]? = nil,
        directParents: [String?]? = nil,
        endDate: BookingUXLGraph.Date? = nil,
        freeCancellationUntil: BookingUXLGraph.DateTime? = nil,
        isHousingProtected: Bool? = nil,
        isMembersOnly: Bool? = nil,
        isRedemption: Bool? = nil,
        isRepresentativeRoom: Bool? = nil,
        lengthOfStay: Int? = nil,
        longDescription: String? = nil,
        name: String? = nil,
        productStatus: GraphQLEnum<BookingUXLGraph.HotelRoomStatus>? = nil,
        ratePlan: [RatePlan?]? = nil,
        roomsAvailable: Int? = nil,
        roomsRequested: Int? = nil,
        sourceOfRate: GraphQLEnum<BookingUXLGraph.CommerceProductRateSource>? = nil,
        startDate: BookingUXLGraph.Date? = nil,
        status: Status? = nil,
        type: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomBasicInformation.typename,
          "actualRoomsAvailable": actualRoomsAvailable,
          "category": category._fieldData,
          "clubLevel": clubLevel,
          "depositRequired": depositRequired,
          "description": description,
          "directChildren": directChildren,
          "directParents": directParents,
          "endDate": endDate,
          "freeCancellationUntil": freeCancellationUntil,
          "isHousingProtected": isHousingProtected,
          "isMembersOnly": isMembersOnly,
          "isRedemption": isRedemption,
          "isRepresentativeRoom": isRepresentativeRoom,
          "lengthOfStay": lengthOfStay,
          "longDescription": longDescription,
          "name": name,
          "productStatus": productStatus,
          "ratePlan": ratePlan._fieldData,
          "roomsAvailable": roomsAvailable,
          "roomsRequested": roomsRequested,
          "sourceOfRate": sourceOfRate,
          "startDate": startDate,
          "status": status._fieldData,
          "type": type,
        ])
      }

      public typealias Category = IOSChinaHotelRoomBasicInformationFragment.Category

      public typealias RatePlan = IOSChinaHotelRoomBasicInformationFragment.RatePlan

      public typealias Status = IOSChinaHotelRoomBasicInformationFragment.Status
    }

    /// Rates
    ///
    /// Parent Type: `HotelRoomRate`
    public struct Rates: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRate }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaHotelRoomRateFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomFragment.Rates.self,
        IOSChinaHotelRoomRateFragment.self
      ] }

      /// Short description for this rate
      public var description: String? { __data["description"] }
      /// Name for rate, i.e. member exclusive offer
      public var name: String? { __data["name"] }
      /// Rate details broken down by modes
      public var rateModes: RateModes? { __data["rateModes"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaHotelRoomRateFragment: IOSChinaHotelRoomRateFragment { _toFragment() }
      }

      public init(
        description: String? = nil,
        name: String? = nil,
        rateModes: RateModes? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomRate.typename,
          "description": description,
          "name": name,
          "rateModes": rateModes._fieldData,
        ])
      }

      public typealias RateModes = IOSChinaHotelRoomRateFragment.RateModes
    }

    /// RoomDetails
    ///
    /// Parent Type: `HotelRoomDetails`
    public struct RoomDetails: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomDetails }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaHotelRoomRoomDetailsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomFragment.RoomDetails.self,
        IOSChinaHotelRoomRoomDetailsFragment.self
      ] }

      /// General number of people that can sleep in the room
      public var baseOccupancy: Int? { __data["baseOccupancy"] }
      /// Indicates when an extra person charge is applicable to the guest. For instance, if the value is set to 2 and a guest makes a reservation for 2 people then an extra charge will be applied for the second person.
      public var extraPersonStart: Int? { __data["extraPersonStart"] }
      /// Maximum number of adult occupants
      public var maximumAdultOccupancy: Int? { __data["maximumAdultOccupancy"] }
      /// Maximum number of child occupants
      public var maximumChildOccupancy: Int? { __data["maximumChildOccupancy"] }
      /// How many additional people beyond the base occupancy are allowed in the room
      public var maximumNumberExtraGuests: Int? { __data["maximumNumberExtraGuests"] }
      /// Maximum number of people that can be accepted in the room. (baseOccupancy + maximumNumberExtraGuests)
      public var maximumNumberParticipant: Int? { __data["maximumNumberParticipant"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaHotelRoomRoomDetailsFragment: IOSChinaHotelRoomRoomDetailsFragment { _toFragment() }
      }

      public init(
        baseOccupancy: Int? = nil,
        extraPersonStart: Int? = nil,
        maximumAdultOccupancy: Int? = nil,
        maximumChildOccupancy: Int? = nil,
        maximumNumberExtraGuests: Int? = nil,
        maximumNumberParticipant: Int? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomDetails.typename,
          "baseOccupancy": baseOccupancy,
          "extraPersonStart": extraPersonStart,
          "maximumAdultOccupancy": maximumAdultOccupancy,
          "maximumChildOccupancy": maximumChildOccupancy,
          "maximumNumberExtraGuests": maximumNumberExtraGuests,
          "maximumNumberParticipant": maximumNumberParticipant,
        ])
      }
    }

    /// RoomAttribute
    ///
    /// Parent Type: `HotelRoomAttribute`
    public struct RoomAttribute: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAttribute }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaHotelRoomAttributeFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomFragment.RoomAttribute.self,
        IOSChinaHotelRoomAttributeFragment.self
      ] }

      /// Room Id
      public var id: String? { __data["id"] }
      /// Room sub-attributes
      public var attributes: [Attribute?]? { __data["attributes"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaHotelRoomAttributeFragment: IOSChinaHotelRoomAttributeFragment { _toFragment() }
      }

      public init(
        id: String? = nil,
        attributes: [Attribute?]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomAttribute.typename,
          "id": id,
          "attributes": attributes._fieldData,
        ])
      }

      public typealias Attribute = IOSChinaHotelRoomAttributeFragment.Attribute
    }

    /// RateDetail
    ///
    /// Parent Type: `HotelRoomRateDetails`
    public struct RateDetail: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateDetails }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaHotelRoomRateDetailsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomFragment.RateDetail.self,
        IOSChinaHotelRoomRateDetailsFragment.self
      ] }

      /// Point total redeemed
      public var awardPointTotal: Int? { __data["awardPointTotal"] }
      /// if rate plan is commissionable
      public var commissionable: Bool? { __data["commissionable"] }
      /// Rate description
      public var description: String? { __data["description"] }
      /// FNA Awards + Top Off that the customer used to cover a stay. For top off cert customer can use points from their bucket
      public var fnaTopOffPoints: Int? { __data["fnaTopOffPoints"] }
      /// The rate plan is designated to be property sell only
      public var housingRestricted: Bool? { __data["housingRestricted"] }
      /// Rate id number
      public var id: String? { __data["id"] }
      /// Whether rate includes free night
      public var isFreeNight: Bool? { __data["isFreeNight"] }
      /// Whether rate is for members only
      public var isMembersOnly: Bool? { __data["isMembersOnly"] }
      /// The rate plan is a MARSHA redemption rate
      public var isRedemption: Bool? { __data["isRedemption"] }
      /// Number of days in rate request
      public var lengthOfStay: Int? { __data["lengthOfStay"] }
      /// Market code is populated by marketSegmentCode + proxyRateProgram (rate id)
      public var marketCode: String? { __data["marketCode"] }
      /// The code of the associated mini hotel
      public var miniHotelCode: String? { __data["miniHotelCode"] }
      /// Rate name
      public var name: String? { __data["name"] }
      /// Rate details broken down by modes
      public var rateModes: RateModes? { __data["rateModes"] }
      /// The rate type code or redemption type code
      public var ratePlanType: RatePlanType? { __data["ratePlanType"] }
      /// Start date of rate request (yyyy-mm-dd)
      public var startDate: BookingUXLGraph.Date? { __data["startDate"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaHotelRoomRateDetailsFragment: IOSChinaHotelRoomRateDetailsFragment { _toFragment() }
      }

      public init(
        awardPointTotal: Int? = nil,
        commissionable: Bool? = nil,
        description: String? = nil,
        fnaTopOffPoints: Int? = nil,
        housingRestricted: Bool? = nil,
        id: String? = nil,
        isFreeNight: Bool? = nil,
        isMembersOnly: Bool? = nil,
        isRedemption: Bool? = nil,
        lengthOfStay: Int? = nil,
        marketCode: String? = nil,
        miniHotelCode: String? = nil,
        name: String? = nil,
        rateModes: RateModes? = nil,
        ratePlanType: RatePlanType? = nil,
        startDate: BookingUXLGraph.Date? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomRateDetails.typename,
          "awardPointTotal": awardPointTotal,
          "commissionable": commissionable,
          "description": description,
          "fnaTopOffPoints": fnaTopOffPoints,
          "housingRestricted": housingRestricted,
          "id": id,
          "isFreeNight": isFreeNight,
          "isMembersOnly": isMembersOnly,
          "isRedemption": isRedemption,
          "lengthOfStay": lengthOfStay,
          "marketCode": marketCode,
          "miniHotelCode": miniHotelCode,
          "name": name,
          "rateModes": rateModes._fieldData,
          "ratePlanType": ratePlanType._fieldData,
          "startDate": startDate,
        ])
      }

      public typealias RateModes = IOSChinaHotelRoomRateDetailsFragment.RateModes

      public typealias RatePlanType = IOSChinaHotelRoomRateDetailsFragment.RatePlanType
    }
  }

}
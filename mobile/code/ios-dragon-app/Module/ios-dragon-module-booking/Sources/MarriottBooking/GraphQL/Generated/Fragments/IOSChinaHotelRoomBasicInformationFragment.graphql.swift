// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomBasicInformationFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomBasicInformationFragment on HotelRoomBasicInformation { __typename actualRoomsAvailable category { __typename ...iOSChinaLookupFragment } clubLevel depositRequired description directChildren directParents endDate freeCancellationUntil isHousingProtected isMembersOnly isRedemption isRepresentativeRoom lengthOfStay longDescription name productStatus ratePlan { __typename date ratePlanCode ratePlanType qualifiedRateRestriction { __typename guestAltCustIdPresentedInd guestAuthorizedInd rateRestrictedInd restrictedRateType rrvServiceAvailableInd } } roomsAvailable roomsRequested sourceOfRate startDate status { __typename ...iOSChinaLookupFragment } type }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomBasicInformation }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("actualRoomsAvailable", Int?.self),
      .field("category", Category?.self),
      .field("clubLevel", Bool?.self),
      .field("depositRequired", Bool?.self),
      .field("description", String?.self),
      .field("directChildren", [String?]?.self),
      .field("directParents", [String?]?.self),
      .field("endDate", BookingUXLGraph.Date?.self),
      .field("freeCancellationUntil", BookingUXLGraph.DateTime?.self),
      .field("isHousingProtected", Bool?.self),
      .field("isMembersOnly", Bool?.self),
      .field("isRedemption", Bool?.self),
      .field("isRepresentativeRoom", Bool?.self),
      .field("lengthOfStay", Int?.self),
      .field("longDescription", String?.self),
      .field("name", String?.self),
      .field("productStatus", GraphQLEnum<BookingUXLGraph.HotelRoomStatus>?.self),
      .field("ratePlan", [RatePlan?]?.self),
      .field("roomsAvailable", Int?.self),
      .field("roomsRequested", Int?.self),
      .field("sourceOfRate", GraphQLEnum<BookingUXLGraph.CommerceProductRateSource>?.self),
      .field("startDate", BookingUXLGraph.Date?.self),
      .field("status", Status?.self),
      .field("type", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// Category
    ///
    /// Parent Type: `Lookup`
    public struct Category: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomBasicInformationFragment.Category.self,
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

    /// RatePlan
    ///
    /// Parent Type: `HotelRoomBasicInfoRatePlan`
    public struct RatePlan: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomBasicInfoRatePlan }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("date", BookingUXLGraph.Date?.self),
        .field("ratePlanCode", String?.self),
        .field("ratePlanType", String?.self),
        .field("qualifiedRateRestriction", QualifiedRateRestriction?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomBasicInformationFragment.RatePlan.self
      ] }

      /// rate plan date, YYYY-MM-DD
      public var date: BookingUXLGraph.Date? { __data["date"] }
      /// Rate Plan Code
      public var ratePlanCode: String? { __data["ratePlanCode"] }
      /// Rate Plan Type
      public var ratePlanType: String? { __data["ratePlanType"] }
      /// Conditions to be eligible for a rate
      public var qualifiedRateRestriction: QualifiedRateRestriction? { __data["qualifiedRateRestriction"] }

      public init(
        date: BookingUXLGraph.Date? = nil,
        ratePlanCode: String? = nil,
        ratePlanType: String? = nil,
        qualifiedRateRestriction: QualifiedRateRestriction? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomBasicInfoRatePlan.typename,
          "date": date,
          "ratePlanCode": ratePlanCode,
          "ratePlanType": ratePlanType,
          "qualifiedRateRestriction": qualifiedRateRestriction._fieldData,
        ])
      }

      /// RatePlan.QualifiedRateRestriction
      ///
      /// Parent Type: `CommerceProductHotelRoomRatePlanDetailQualifiedRateRestriction`
      public struct QualifiedRateRestriction: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceProductHotelRoomRatePlanDetailQualifiedRateRestriction }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("guestAltCustIdPresentedInd", Bool?.self),
          .field("guestAuthorizedInd", Bool?.self),
          .field("rateRestrictedInd", Bool?.self),
          .field("restrictedRateType", GraphQLEnum<BookingUXLGraph.HotelRoomRateRestrictedType>?.self),
          .field("rrvServiceAvailableInd", Bool?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomBasicInformationFragment.RatePlan.QualifiedRateRestriction.self
        ] }

        /// Indicates whether the Alt Cust ID is present in the request or not
        public var guestAltCustIdPresentedInd: Bool? { __data["guestAltCustIdPresentedInd"] }
        /// Indicates if the guest is authorized to book this rate or not
        public var guestAuthorizedInd: Bool? { __data["guestAuthorizedInd"] }
        /// Indicates whether the rate is restricted or not
        public var rateRestrictedInd: Bool? { __data["rateRestrictedInd"] }
        /// Type of Restricted Rate
        public var restrictedRateType: GraphQLEnum<BookingUXLGraph.HotelRoomRateRestrictedType>? { __data["restrictedRateType"] }
        /// Whether the RRV service was available when this rate was retrieved. This will always be ‘true’ when an RRV response is sent to the caller. If the ASP Service discovers the RRV Service is not available / does not respond, the ASP Service will set fields within this qualifiedRateRestriction container to show the rate is not restricted, the guest is authorized to reserve the rate, and this @rrvServiceAvailable field will be set to ‘false’. The Offers in the ASP Response will be updated with these settings, which will be referenced by the RCM Service during Hold Rate or Commit Reservation scenarios.
        public var rrvServiceAvailableInd: Bool? { __data["rrvServiceAvailableInd"] }

        public init(
          guestAltCustIdPresentedInd: Bool? = nil,
          guestAuthorizedInd: Bool? = nil,
          rateRestrictedInd: Bool? = nil,
          restrictedRateType: GraphQLEnum<BookingUXLGraph.HotelRoomRateRestrictedType>? = nil,
          rrvServiceAvailableInd: Bool? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceProductHotelRoomRatePlanDetailQualifiedRateRestriction.typename,
            "guestAltCustIdPresentedInd": guestAltCustIdPresentedInd,
            "guestAuthorizedInd": guestAuthorizedInd,
            "rateRestrictedInd": rateRestrictedInd,
            "restrictedRateType": restrictedRateType,
            "rrvServiceAvailableInd": rrvServiceAvailableInd,
          ])
        }
      }
    }

    /// Status
    ///
    /// Parent Type: `Lookup`
    public struct Status: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomBasicInformationFragment.Status.self,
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
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderItemBasicInformationFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderItemBasicInformationFragment on CommerceOrderItemBasicInformation { __typename id confirmationNumber cancellationNumber startDate endDate creationDate creatorChannelId bookingLanguage status { __typename ...iOSChinaTripsLookupFragment } isCancellable isCertificateAttached isInHouse isModifiable isOta isPlatinumOverride isRedemption isSvoOwner lengthOfStay numberOfNights sourceOfRate }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemBasicInformation }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID?.self),
      .field("confirmationNumber", String?.self),
      .field("cancellationNumber", String?.self),
      .field("startDate", TripsUXLGraph.Date?.self),
      .field("endDate", TripsUXLGraph.Date?.self),
      .field("creationDate", TripsUXLGraph.DateTime?.self),
      .field("creatorChannelId", String?.self),
      .field("bookingLanguage", String?.self),
      .field("status", Status?.self),
      .field("isCancellable", Bool?.self),
      .field("isCertificateAttached", Bool?.self),
      .field("isInHouse", Bool?.self),
      .field("isModifiable", Bool?.self),
      .field("isOta", Bool?.self),
      .field("isPlatinumOverride", Bool?.self),
      .field("isRedemption", Bool?.self),
      .field("isSvoOwner", Bool?.self),
      .field("lengthOfStay", Int?.self),
      .field("numberOfNights", Int?.self),
      .field("sourceOfRate", GraphQLEnum<TripsUXLGraph.CommerceProductRateSource>?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderItemBasicInformationFragment.self
    ] }

    /// Order line item identifier
    public var id: TripsUXLGraph.ID? { __data["id"] }
    /// Marriott confirmation number for room reservation
    public var confirmationNumber: String? { __data["confirmationNumber"] }
    /// Cancellation number for cancelled items
    public var cancellationNumber: String? { __data["cancellationNumber"] }
    /// Start date (check in date)
    public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
    /// End date (check out date)
    public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
    /// Order item creation date
    public var creationDate: TripsUXLGraph.DateTime? { __data["creationDate"] }
    /// Id of the party that created the booking
    public var creatorChannelId: String? { __data["creatorChannelId"] }
    /// Booking language of the trip
    public var bookingLanguage: String? { __data["bookingLanguage"] }
    /// Reserved, active, physical checked-in, mobile checked-in, etc.
    public var status: Status? { __data["status"] }
    /// Whether item can be cancelled
    public var isCancellable: Bool? { __data["isCancellable"] }
    /// Whether item used certificate
    public var isCertificateAttached: Bool? { __data["isCertificateAttached"] }
    /// In house
    public var isInHouse: Bool? { __data["isInHouse"] }
    /// Whether item can be changed
    public var isModifiable: Bool? { __data["isModifiable"] }
    /// Whether booking is Online Travel Agent reservation
    public var isOta: Bool? { __data["isOta"] }
    /// Override for platinum
    public var isPlatinumOverride: Bool? { __data["isPlatinumOverride"] }
    /// Whether item is redemption
    public var isRedemption: Bool? { __data["isRedemption"] }
    /// For Vistana properties, if reservation is owner's week
    public var isSvoOwner: Bool? { __data["isSvoOwner"] }
    /// Length of stay
    public var lengthOfStay: Int? { __data["lengthOfStay"] }
    /// Number of nights of stay
    public var numberOfNights: Int? { __data["numberOfNights"] }
    /// Indicates whether the rate is a MARSHA, DSP or ACRS rate
    public var sourceOfRate: GraphQLEnum<TripsUXLGraph.CommerceProductRateSource>? { __data["sourceOfRate"] }

    /// Status
    ///
    /// Parent Type: `Lookup`
    public struct Status: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemBasicInformationFragment.Status.self,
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
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsDigitalKeyFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsDigitalKeyFragment on HotelOpsDigitalKey { __typename id deviceId issuedAt lockVendor status validityStartAt isKeyDownloaded isKeyIssued isEligibleForKeyShare expiresAt downloadedAt isTermsAndConditionsAccepted maxSharedDigitalRoomKeys remainingSharedDigitalRoomKeys additionalAccessInformation { __typename id name } keyShareTokenValidityPeriod isKeyLinkedToDevice }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsDigitalKey }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID?.self),
      .field("deviceId", TripsUXLGraph.ID?.self),
      .field("issuedAt", TripsUXLGraph.DateTime?.self),
      .field("lockVendor", GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyVendorType>?.self),
      .field("status", GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyStatus>?.self),
      .field("validityStartAt", TripsUXLGraph.DateTime?.self),
      .field("isKeyDownloaded", Bool?.self),
      .field("isKeyIssued", Bool?.self),
      .field("isEligibleForKeyShare", Bool?.self),
      .field("expiresAt", TripsUXLGraph.DateTime?.self),
      .field("downloadedAt", TripsUXLGraph.DateTime?.self),
      .field("isTermsAndConditionsAccepted", Bool?.self),
      .field("maxSharedDigitalRoomKeys", Int?.self),
      .field("remainingSharedDigitalRoomKeys", Int?.self),
      .field("additionalAccessInformation", [AdditionalAccessInformation?]?.self),
      .field("keyShareTokenValidityPeriod", String?.self),
      .field("isKeyLinkedToDevice", Bool?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsDigitalKeyFragment.self
    ] }

    /// Unique identifier for the digital key.
    public var id: TripsUXLGraph.ID? { __data["id"] }
    /// Unique identifier for the guest device
    public var deviceId: TripsUXLGraph.ID? { __data["deviceId"] }
    /// Date and time of key issuance.
    public var issuedAt: TripsUXLGraph.DateTime? { __data["issuedAt"] }
    /// Type of lock vendor (e.g., electronic lock system provider).
    public var lockVendor: GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyVendorType>? { __data["lockVendor"] }
    /// Status of the digital key (e.g., authorized, requested, revoked, ready, ready no skip).
    public var status: GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyStatus>? { __data["status"] }
    /// Start date and time of key validity.
    public var validityStartAt: TripsUXLGraph.DateTime? { __data["validityStartAt"] }
    /// Date and time of first key usage.
    public var isKeyDownloaded: Bool? { __data["isKeyDownloaded"] }
    /// Indicates whether the key has been issued.
    public var isKeyIssued: Bool? { __data["isKeyIssued"] }
    /// Indicates eligibility for sharing the key.
    public var isEligibleForKeyShare: Bool? { __data["isEligibleForKeyShare"] }
    /// Expiration date and time of the key.
    public var expiresAt: TripsUXLGraph.DateTime? { __data["expiresAt"] }
    /// Date and time of key download.
    public var downloadedAt: TripsUXLGraph.DateTime? { __data["downloadedAt"] }
    /// Indicates whether the terms and conditions have been accepted.
    public var isTermsAndConditionsAccepted: Bool? { __data["isTermsAndConditionsAccepted"] }
    /// The maximum number of digital room keys that can be shared.
    public var maxSharedDigitalRoomKeys: Int? { __data["maxSharedDigitalRoomKeys"] }
    /// The remaining number of shared digital room keys.
    public var remainingSharedDigitalRoomKeys: Int? { __data["remainingSharedDigitalRoomKeys"] }
    /// List of non-room access details (e.g., gym, parking).
    public var additionalAccessInformation: [AdditionalAccessInformation?]? { __data["additionalAccessInformation"] }
    /// The duration for which a shared key token remains valid (e.g., “04:00”).
    public var keyShareTokenValidityPeriod: String? { __data["keyShareTokenValidityPeriod"] }
    /// Indicates whether the key is linked to a specific device.
    public var isKeyLinkedToDevice: Bool? { __data["isKeyLinkedToDevice"] }

    /// AdditionalAccessInformation
    ///
    /// Parent Type: `HotelOpsAdditionalAccessInformation`
    public struct AdditionalAccessInformation: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsAdditionalAccessInformation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", TripsUXLGraph.ID?.self),
        .field("name", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsDigitalKeyFragment.AdditionalAccessInformation.self
      ] }

      /// Unique identifier (between 1-20) for the access information.
      public var id: TripsUXLGraph.ID? { __data["id"] }
      /// Description of non-room access (e.g., concierge, fitness center, gym, parking, lounge).
      public var name: String? { __data["name"] }
    }
  }

}
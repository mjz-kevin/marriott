// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsDigitalKeyDetailFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsDigitalKeyDetailFragment on HotelOpsDigitalKeyDetail { __typename key { __typename ...iOSChinaTripsHotelOpsDigitalKeyFragment } sharedKeys { __typename ...iOSChinaTripsHotelOpsSharedDigitalKeyFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsDigitalKeyDetail }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("key", Key?.self),
      .field("sharedKeys", [SharedKey].self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsDigitalKeyDetailFragment.self
    ] }

    /// Detail related to digital key
    public var key: Key? { __data["key"] }
    /// Detail related to shared digital key
    public var sharedKeys: [SharedKey] { __data["sharedKeys"] }

    /// Key
    ///
    /// Parent Type: `HotelOpsDigitalKey`
    public struct Key: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsDigitalKey }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsDigitalKeyFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsDigitalKeyDetailFragment.Key.self,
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

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsDigitalKeyFragment: IOSChinaTripsHotelOpsDigitalKeyFragment { _toFragment() }
      }

      public typealias AdditionalAccessInformation = IOSChinaTripsHotelOpsDigitalKeyFragment.AdditionalAccessInformation
    }

    /// SharedKey
    ///
    /// Parent Type: `HotelOpsSharedDigitalKey`
    public struct SharedKey: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsSharedDigitalKey }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelOpsSharedDigitalKeyFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsDigitalKeyDetailFragment.SharedKey.self,
        IOSChinaTripsHotelOpsSharedDigitalKeyFragment.self
      ] }

      /// A unique identifier for the shared key.
      public var id: TripsUXLGraph.ID? { __data["id"] }
      /// The recipient profile information.
      public var recipient: Recipient? { __data["recipient"] }
      /// The status of the request for the shared key.
      public var status: GraphQLEnum<TripsUXLGraph.HotelOpsSharedDigitalKeyStatus>? { __data["status"] }
      /// The token associated with the shared key.
      public var token: String? { __data["token"] }
      /// The expiration date and time of the token.
      public var tokenExpiresAt: TripsUXLGraph.DateTime? { __data["tokenExpiresAt"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelOpsSharedDigitalKeyFragment: IOSChinaTripsHotelOpsSharedDigitalKeyFragment { _toFragment() }
      }

      public typealias Recipient = IOSChinaTripsHotelOpsSharedDigitalKeyFragment.Recipient
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsSharedDigitalKeyFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsSharedDigitalKeyFragment on HotelOpsSharedDigitalKey { __typename id recipient { __typename id givenName surName nickName rewardsNumber } status token tokenExpiresAt }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsSharedDigitalKey }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID?.self),
      .field("recipient", Recipient?.self),
      .field("status", GraphQLEnum<TripsUXLGraph.HotelOpsSharedDigitalKeyStatus>?.self),
      .field("token", String?.self),
      .field("tokenExpiresAt", TripsUXLGraph.DateTime?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// Recipient
    ///
    /// Parent Type: `HotelOpsProfile`
    public struct Recipient: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsProfile }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", TripsUXLGraph.ID?.self),
        .field("givenName", String?.self),
        .field("surName", String?.self),
        .field("nickName", String?.self),
        .field("rewardsNumber", TripsUXLGraph.ID?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsSharedDigitalKeyFragment.Recipient.self
      ] }

      /// An alternative customer identifier
      public var id: TripsUXLGraph.ID? { __data["id"] }
      /// The customer's first name/given name.
      public var givenName: String? { __data["givenName"] }
      /// The customer's last name/sur name.
      public var surName: String? { __data["surName"] }
      /// The name that the customer prefers to be addressed by.
      public var nickName: String? { __data["nickName"] }
      /// The unique identifier provided by the rewards program that is associated with the customer's account.
      public var rewardsNumber: TripsUXLGraph.ID? { __data["rewardsNumber"] }
    }
  }

}
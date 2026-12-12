// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceGuestCountFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceGuestCountFragment on CommerceGuestCount { __typename childAges numberInParty numberOfAdults numberOfChildren }"#
    }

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
      IOSChinaTripsCommerceGuestCountFragment.self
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

}
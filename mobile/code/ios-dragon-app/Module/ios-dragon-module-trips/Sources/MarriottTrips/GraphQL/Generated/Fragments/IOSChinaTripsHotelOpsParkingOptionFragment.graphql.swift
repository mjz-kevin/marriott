// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsParkingOptionFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsParkingOptionFragment on HotelOpsParkingOption { __typename code location description price isSelected }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsParkingOption }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String?.self),
      .field("location", String?.self),
      .field("description", String?.self),
      .field("price", String?.self),
      .field("isSelected", Bool?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsParkingOptionFragment.self
    ] }

    /// Unique parking code
    public var code: String? { __data["code"] }
    /// Parking location
    public var location: String? { __data["location"] }
    /// Parking description
    public var description: String? { __data["description"] }
    /// Parking charge
    public var price: String? { __data["price"] }
    /// Whether this parking option is selected or not
    public var isSelected: Bool? { __data["isSelected"] }
  }

}
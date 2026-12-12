// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomRoomDetailsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomRoomDetailsFragment on HotelRoomDetails { __typename baseOccupancy extraPersonStart maximumAdultOccupancy maximumChildOccupancy maximumNumberExtraGuests maximumNumberParticipant }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomDetails }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("baseOccupancy", Int?.self),
      .field("extraPersonStart", Int?.self),
      .field("maximumAdultOccupancy", Int?.self),
      .field("maximumChildOccupancy", Int?.self),
      .field("maximumNumberExtraGuests", Int?.self),
      .field("maximumNumberParticipant", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

}
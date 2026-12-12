// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Customer Wishlist Input
  struct CustomerWishlistInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: GraphQLNullable<String> = nil,
      name: GraphQLNullable<String> = nil,
      startDate: GraphQLNullable<Date> = nil,
      endDate: GraphQLNullable<Date> = nil,
      numberOfRooms: GraphQLNullable<Int32> = nil,
      numberOfGuests: GraphQLNullable<Int32> = nil,
      properties: GraphQLNullable<[String?]> = nil
    ) {
      __data = InputDict([
        "id": id,
        "name": name,
        "startDate": startDate,
        "endDate": endDate,
        "numberOfRooms": numberOfRooms,
        "numberOfGuests": numberOfGuests,
        "properties": properties
      ])
    }

    /// unique identifier
    public var id: GraphQLNullable<String> {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// name of the wishlist
    public var name: GraphQLNullable<String> {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }

    /// start date of the trip ISO 8601
    public var startDate: GraphQLNullable<Date> {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }

    /// end date of the trip ISO 8601
    public var endDate: GraphQLNullable<Date> {
      get { __data["endDate"] }
      set { __data["endDate"] = newValue }
    }

    /// number of rooms
    public var numberOfRooms: GraphQLNullable<Int32> {
      get { __data["numberOfRooms"] }
      set { __data["numberOfRooms"] = newValue }
    }

    /// number of guests (incl children)
    public var numberOfGuests: GraphQLNullable<Int32> {
      get { __data["numberOfGuests"] }
      set { __data["numberOfGuests"] = newValue }
    }

    /// properties associated with wishlist
    public var properties: GraphQLNullable<[String?]> {
      get { __data["properties"] }
      set { __data["properties"] = newValue }
    }
  }

}
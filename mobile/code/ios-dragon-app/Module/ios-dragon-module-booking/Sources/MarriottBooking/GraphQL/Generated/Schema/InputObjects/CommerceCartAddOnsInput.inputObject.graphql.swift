// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// The special request codes or hotel room add-ons
  struct CommerceCartAddOnsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: GraphQLNullable<String> = nil,
      endDate: GraphQLNullable<Date> = nil,
      requestCode: String,
      startDate: GraphQLNullable<Date> = nil
    ) {
      __data = InputDict([
        "id": id,
        "endDate": endDate,
        "requestCode": requestCode,
        "startDate": startDate
      ])
    }

    /// Unique identifier of the add-on
    public var id: GraphQLNullable<String> {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// End date for add-on request, YYYY-MM-DD
    public var endDate: GraphQLNullable<Date> {
      get { __data["endDate"] }
      set { __data["endDate"] = newValue }
    }

    /// Request code of special request preference or add-on
    public var requestCode: String {
      get { __data["requestCode"] }
      set { __data["requestCode"] = newValue }
    }

    /// Start date for add-on request, YYYY-MM-DD
    public var startDate: GraphQLNullable<Date> {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }
  }

}
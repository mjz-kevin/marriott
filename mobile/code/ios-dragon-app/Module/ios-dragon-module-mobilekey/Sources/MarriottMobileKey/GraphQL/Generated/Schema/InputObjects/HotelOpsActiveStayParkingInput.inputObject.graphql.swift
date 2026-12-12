// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Parking option input
  struct HotelOpsActiveStayParkingInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      code: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "code": code
      ])
    }

    /// Unique code assigned to the parking option
    public var code: GraphQLNullable<String> {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }
  }

}
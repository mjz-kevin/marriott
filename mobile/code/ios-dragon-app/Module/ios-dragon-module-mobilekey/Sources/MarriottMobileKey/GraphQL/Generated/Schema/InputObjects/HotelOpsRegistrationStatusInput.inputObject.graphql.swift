// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for confirming the status of device registration
  struct HotelOpsRegistrationStatusInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      status: String,
      code: GraphQLNullable<String> = nil,
      message: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "status": status,
        "code": code,
        "message": message
      ])
    }

    /// The status of the transaction.
    public var status: String {
      get { __data["status"] }
      set { __data["status"] = newValue }
    }

    /// The status code for the device registration
    public var code: GraphQLNullable<String> {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }

    /// Additional information related to the device registration status
    public var message: GraphQLNullable<String> {
      get { __data["message"] }
      set { __data["message"] = newValue }
    }
  }

}
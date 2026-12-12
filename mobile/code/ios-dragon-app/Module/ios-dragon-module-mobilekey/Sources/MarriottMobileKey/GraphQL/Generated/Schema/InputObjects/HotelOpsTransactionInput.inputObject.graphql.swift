// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input type represents the transaction details for the mutation.
  struct HotelOpsTransactionInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      status: String,
      eventOccurredAt: DateTime,
      duration: GraphQLNullable<Int32> = nil,
      code: GraphQLNullable<String> = nil,
      message: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "status": status,
        "eventOccurredAt": eventOccurredAt,
        "duration": duration,
        "code": code,
        "message": message
      ])
    }

    /// The status of the transaction.
    public var status: String {
      get { __data["status"] }
      set { __data["status"] = newValue }
    }

    /// The date and time of the transaction.
    public var eventOccurredAt: DateTime {
      get { __data["eventOccurredAt"] }
      set { __data["eventOccurredAt"] = newValue }
    }

    /// The duration of the transaction in seconds.
    public var duration: GraphQLNullable<Int32> {
      get { __data["duration"] }
      set { __data["duration"] = newValue }
    }

    /// The status code for the digital key transaction.
    public var code: GraphQLNullable<String> {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }

    /// Additional information related to the digital key transaction.
    public var message: GraphQLNullable<String> {
      get { __data["message"] }
      set { __data["message"] = newValue }
    }
  }

}
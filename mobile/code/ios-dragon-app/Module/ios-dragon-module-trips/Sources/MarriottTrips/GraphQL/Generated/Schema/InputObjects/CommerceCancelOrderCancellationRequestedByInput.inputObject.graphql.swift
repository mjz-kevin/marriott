// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// The inputs for the person details who is requesting the cancellation
  struct CommerceCancelOrderCancellationRequestedByInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      givenName: String,
      surname: GraphQLNullable<String> = nil,
      title: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "givenName": givenName,
        "surname": surname,
        "title": title
      ])
    }

    /// Given (first) name (example: John)
    public var givenName: String {
      get { __data["givenName"] }
      set { __data["givenName"] = newValue }
    }

    /// Surname (last name) (example: Smith)
    public var surname: GraphQLNullable<String> {
      get { __data["surname"] }
      set { __data["surname"] = newValue }
    }

    /// Title of the user (example: Mr., Mrs.)
    public var title: GraphQLNullable<String> {
      get { __data["title"] }
      set { __data["title"] = newValue }
    }
  }

}
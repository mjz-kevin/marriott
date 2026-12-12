// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct CustomerActivationReadinessInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      activationSource: String,
      username: String,
      givenName: String,
      surname: String,
      country: String,
      postalCode: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "activationSource": activationSource,
        "username": username,
        "givenName": givenName,
        "surname": surname,
        "country": country,
        "postalCode": postalCode
      ])
    }

    public var activationSource: String {
      get { __data["activationSource"] }
      set { __data["activationSource"] = newValue }
    }

    public var username: String {
      get { __data["username"] }
      set { __data["username"] = newValue }
    }

    public var givenName: String {
      get { __data["givenName"] }
      set { __data["givenName"] = newValue }
    }

    public var surname: String {
      get { __data["surname"] }
      set { __data["surname"] = newValue }
    }

    public var country: String {
      get { __data["country"] }
      set { __data["country"] = newValue }
    }

    public var postalCode: GraphQLNullable<String> {
      get { __data["postalCode"] }
      set { __data["postalCode"] = newValue }
    }
  }

}
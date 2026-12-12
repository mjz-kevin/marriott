// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct CommerceGuestNameLocalInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      givenName: String,
      surname: String,
      localeCode: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "givenName": givenName,
        "surname": surname,
        "localeCode": localeCode
      ])
    }

    /// Given (first) name
    public var givenName: String {
      get { __data["givenName"] }
      set { __data["givenName"] = newValue }
    }

    /// Surname (last name)
    public var surname: String {
      get { __data["surname"] }
      set { __data["surname"] = newValue }
    }

    /// Locale code to identify local language (example: zh)
    public var localeCode: GraphQLNullable<String> {
      get { __data["localeCode"] }
      set { __data["localeCode"] = newValue }
    }
  }

}
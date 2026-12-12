// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Guest name input parameters
  struct CommerceGuestNameInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      title: GraphQLNullable<String> = nil,
      titleText: GraphQLNullable<String> = nil,
      givenName: String,
      surname: String,
      local: GraphQLNullable<CommerceGuestNameLocalInput> = nil
    ) {
      __data = InputDict([
        "title": title,
        "titleText": titleText,
        "givenName": givenName,
        "surname": surname,
        "local": local
      ])
    }

    /// Title of the user (example: Mr., Mrs.)
    public var title: GraphQLNullable<String> {
      get { __data["title"] }
      set { __data["title"] = newValue }
    }

    /// Title text for guest name (example: The Honorable)
    public var titleText: GraphQLNullable<String> {
      get { __data["titleText"] }
      set { __data["titleText"] = newValue }
    }

    /// Given (first) name (example: John)
    public var givenName: String {
      get { __data["givenName"] }
      set { __data["givenName"] = newValue }
    }

    /// Surname (last name) (example: Smith)
    public var surname: String {
      get { __data["surname"] }
      set { __data["surname"] = newValue }
    }

    /// Guest name in local language
    public var local: GraphQLNullable<CommerceGuestNameLocalInput> {
      get { __data["local"] }
      set { __data["local"] = newValue }
    }
  }

}
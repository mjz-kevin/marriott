// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Input for Cutsomer Name Update
  nonisolated struct CustomerNameInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      title: GraphQLNullable<LookupInput> = nil,
      givenName: String,
      middleName: GraphQLNullable<String> = nil,
      surname: String,
      suffix: GraphQLNullable<LookupInput> = nil
    ) {
      __data = InputDict([
        "title": title,
        "givenName": givenName,
        "middleName": middleName,
        "surname": surname,
        "suffix": suffix
      ])
    }

    /// Title
    public var title: GraphQLNullable<LookupInput> {
      get { __data["title"] }
      set { __data["title"] = newValue }
    }

    /// Given name or first name
    public var givenName: String {
      get { __data["givenName"] }
      set { __data["givenName"] = newValue }
    }

    /// Middle name
    public var middleName: GraphQLNullable<String> {
      get { __data["middleName"] }
      set { __data["middleName"] = newValue }
    }

    /// Surname or last name
    public var surname: String {
      get { __data["surname"] }
      set { __data["surname"] = newValue }
    }

    /// suffix
    public var suffix: GraphQLNullable<LookupInput> {
      get { __data["suffix"] }
      set { __data["suffix"] = newValue }
    }
  }

}
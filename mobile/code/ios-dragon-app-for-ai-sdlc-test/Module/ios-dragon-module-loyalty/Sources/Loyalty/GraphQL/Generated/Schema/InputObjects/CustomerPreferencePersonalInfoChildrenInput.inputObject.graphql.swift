// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct CustomerPreferencePersonalInfoChildrenInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      name: String,
      age: GraphQLNullable<Int32> = nil,
      lastModifiedDate: Date
    ) {
      __data = InputDict([
        "name": name,
        "age": age,
        "lastModifiedDate": lastModifiedDate
      ])
    }

    /// Name of child
    public var name: String {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }

    /// Age of child
    public var age: GraphQLNullable<Int32> {
      get { __data["age"] }
      set { __data["age"] = newValue }
    }

    /// Last Modified Date
    public var lastModifiedDate: Date {
      get { __data["lastModifiedDate"] }
      set { __data["lastModifiedDate"] = newValue }
    }
  }

}
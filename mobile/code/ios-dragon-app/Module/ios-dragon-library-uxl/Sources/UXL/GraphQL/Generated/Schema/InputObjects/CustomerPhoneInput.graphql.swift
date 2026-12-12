// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Input to update the cutsomer phone detaila
  nonisolated struct CustomerPhoneInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      country: GraphQLNullable<LookupInput> = nil,
      number: GraphQLNullable<String> = nil,
      type: GraphQLNullable<LookupInput> = nil
    ) {
      __data = InputDict([
        "country": country,
        "number": number,
        "type": type
      ])
    }

    public var country: GraphQLNullable<LookupInput> {
      get { __data["country"] }
      set { __data["country"] = newValue }
    }

    public var number: GraphQLNullable<String> {
      get { __data["number"] }
      set { __data["number"] = newValue }
    }

    public var type: GraphQLNullable<LookupInput> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }
  }

}
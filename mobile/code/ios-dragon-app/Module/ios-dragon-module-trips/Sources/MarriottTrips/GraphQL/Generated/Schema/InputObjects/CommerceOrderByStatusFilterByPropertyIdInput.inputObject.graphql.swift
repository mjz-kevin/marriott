// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Filter orders based on property Ids
  struct CommerceOrderByStatusFilterByPropertyIdInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      propertyIds: [String],
      mode: GraphQLEnum<CommerceOrderByStatusFilterByPropertyIdModeInput>
    ) {
      __data = InputDict([
        "propertyIds": propertyIds,
        "mode": mode
      ])
    }

    public var propertyIds: [String] {
      get { __data["propertyIds"] }
      set { __data["propertyIds"] = newValue }
    }

    public var mode: GraphQLEnum<CommerceOrderByStatusFilterByPropertyIdModeInput> {
      get { __data["mode"] }
      set { __data["mode"] = newValue }
    }
  }

}
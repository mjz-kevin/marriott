// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Promote Options
  struct CommerceOrderAgentInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID,
      type: GraphQLEnum<CommerceOrderAgentType>
    ) {
      __data = InputDict([
        "id": id,
        "type": type
      ])
    }

    /// Agent identification number
    public var id: ID {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// Agent type
    public var type: GraphQLEnum<CommerceOrderAgentType> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }
  }

}
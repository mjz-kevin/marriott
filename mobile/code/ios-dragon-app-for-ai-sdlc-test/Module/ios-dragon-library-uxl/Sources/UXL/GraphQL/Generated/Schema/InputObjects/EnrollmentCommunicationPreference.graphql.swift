// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Input for Enrollment Communication Preference
  nonisolated struct EnrollmentCommunicationPreference: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<LookupInput> = nil,
      optIn: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "type": type,
        "optIn": optIn
      ])
    }

    public var type: GraphQLNullable<LookupInput> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    public var optIn: GraphQLNullable<Bool> {
      get { __data["optIn"] }
      set { __data["optIn"] = newValue }
    }
  }

}
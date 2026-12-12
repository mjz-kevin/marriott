// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Input for Enrollment Rewards Program Input
  nonisolated struct EnrollmentRewardsProgramInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      code: GraphQLNullable<String> = nil,
      preferred: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "code": code,
        "preferred": preferred
      ])
    }

    public var code: GraphQLNullable<String> {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }

    public var preferred: GraphQLNullable<Bool> {
      get { __data["preferred"] }
      set { __data["preferred"] = newValue }
    }
  }

}
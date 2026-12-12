// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Create Customer Auth Pref Input
  nonisolated struct HrtUpdateCustomerAuthPreferenceInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      mfaOptIn: Bool
    ) {
      __data = InputDict([
        "customerId": customerId,
        "mfaOptIn": mfaOptIn
      ])
    }

    /// Customer Id
    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// mfaOptIn value
    public var mfaOptIn: Bool {
      get { __data["mfaOptIn"] }
      set { __data["mfaOptIn"] = newValue }
    }
  }

}
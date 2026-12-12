// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Used by third party as well as direct channels.
  /// These inputs need to be provided by the third party channels for consumer's otp validation which is needed before activation
  /// For direct channels, it is used in the enrollCustomer and enrollCustomerInline mutation
  nonisolated struct OtpValidationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      transactionId: String,
      oneTimePassword: String
    ) {
      __data = InputDict([
        "transactionId": transactionId,
        "oneTimePassword": oneTimePassword
      ])
    }

    /// For third party channels, Transaction ID, which was retrieved from the accountActivationReadiness query.
    /// For direct channels, as applicable in the enroll customer flows
    public var transactionId: String {
      get { __data["transactionId"] }
      set { __data["transactionId"] = newValue }
    }

    /// For third party channels, One-time password wjhich needs to be validated, corresponding to the transactionId"
    /// For direct channels, as applicable in the enroll customer flows
    public var oneTimePassword: String {
      get { __data["oneTimePassword"] }
      set { __data["oneTimePassword"] = newValue }
    }
  }

}
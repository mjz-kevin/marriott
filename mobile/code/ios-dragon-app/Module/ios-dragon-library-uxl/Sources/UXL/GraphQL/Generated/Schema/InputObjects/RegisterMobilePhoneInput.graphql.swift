// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Verifying Mobile OTP Verification input
  nonisolated struct RegisterMobilePhoneInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      phoneNumber: String,
      transactionId: String,
      rewardsNumber: String,
      oneTimePassword: String
    ) {
      __data = InputDict([
        "phoneNumber": phoneNumber,
        "transactionId": transactionId,
        "rewardsNumber": rewardsNumber,
        "oneTimePassword": oneTimePassword
      ])
    }

    /// verifies if the phone number is associated with a specific consumer profile
    public var phoneNumber: String {
      get { __data["phoneNumber"] }
      set { __data["phoneNumber"] = newValue }
    }

    /// Transaction ID
    public var transactionId: String {
      get { __data["transactionId"] }
      set { __data["transactionId"] = newValue }
    }

    /// Bonvoy account number
    public var rewardsNumber: String {
      get { __data["rewardsNumber"] }
      set { __data["rewardsNumber"] = newValue }
    }

    /// One-time password
    public var oneTimePassword: String {
      get { __data["oneTimePassword"] }
      set { __data["oneTimePassword"] = newValue }
    }
  }

}
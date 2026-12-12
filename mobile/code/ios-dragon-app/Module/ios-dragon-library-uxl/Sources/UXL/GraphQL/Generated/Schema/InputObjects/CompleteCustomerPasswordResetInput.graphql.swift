// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct CompleteCustomerPasswordResetInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      token: GraphQLNullable<String> = nil,
      newPassword: String,
      transactionId: GraphQLNullable<String> = nil,
      otp: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "token": token,
        "newPassword": newPassword,
        "transactionId": transactionId,
        "otp": otp
      ])
    }

    /// Token received for reset
    public var token: GraphQLNullable<String> {
      get { __data["token"] }
      set { __data["token"] = newValue }
    }

    /// New password to apply
    public var newPassword: String {
      get { __data["newPassword"] }
      set { __data["newPassword"] = newValue }
    }

    /// Transaction ID if OTP used
    public var transactionId: GraphQLNullable<String> {
      get { __data["transactionId"] }
      set { __data["transactionId"] = newValue }
    }

    /// OTP string if OTP used
    public var otp: GraphQLNullable<String> {
      get { __data["otp"] }
      set { __data["otp"] = newValue }
    }
  }

}
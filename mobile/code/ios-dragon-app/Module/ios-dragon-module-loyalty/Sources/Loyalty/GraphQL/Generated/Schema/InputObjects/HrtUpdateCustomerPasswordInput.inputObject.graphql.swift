// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct HrtUpdateCustomerPasswordInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      username: GraphQLNullable<String> = nil,
      newPassword: String,
      oldPassword: String,
      frontDoorCode: GraphQLNullable<GraphQLEnum<CustomerAccountFrontDoor>> = nil
    ) {
      __data = InputDict([
        "username": username,
        "newPassword": newPassword,
        "oldPassword": oldPassword,
        "frontDoorCode": frontDoorCode
      ])
    }

    /// Email address or Rewards number
    public var username: GraphQLNullable<String> {
      get { __data["username"] }
      set { __data["username"] = newValue }
    }

    /// New password to apply
    public var newPassword: String {
      get { __data["newPassword"] }
      set { __data["newPassword"] = newValue }
    }

    /// Old password for validation
    public var oldPassword: String {
      get { __data["oldPassword"] }
      set { __data["oldPassword"] = newValue }
    }

    /// Declared front door code for the token request
    public var frontDoorCode: GraphQLNullable<GraphQLEnum<CustomerAccountFrontDoor>> {
      get { __data["frontDoorCode"] }
      set { __data["frontDoorCode"] = newValue }
    }
  }

}
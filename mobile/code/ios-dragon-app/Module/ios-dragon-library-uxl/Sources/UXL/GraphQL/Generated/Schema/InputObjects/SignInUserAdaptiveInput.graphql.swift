// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct SignInUserAdaptiveInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      otpValue: String,
      sessionId: String,
      redirectUri: GraphQLNullable<String> = nil,
      responseType: String,
      scope: String,
      state: String,
      grantType: String,
      deviceToken: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "otpValue": otpValue,
        "sessionId": sessionId,
        "redirectUri": redirectUri,
        "responseType": responseType,
        "scope": scope,
        "state": state,
        "grantType": grantType,
        "deviceToken": deviceToken
      ])
    }

    /// One-time password token.
    public var otpValue: String {
      get { __data["otpValue"] }
      set { __data["otpValue"] = newValue }
    }

    /// Session id Identifier from ForgeRock
    public var sessionId: String {
      get { __data["sessionId"] }
      set { __data["sessionId"] = newValue }
    }

    /// Redirect URI for authorization to which the response will be sent, like https://www.marriott.com
    public var redirectUri: GraphQLNullable<String> {
      get { __data["redirectUri"] }
      set { __data["redirectUri"] = newValue }
    }

    /// Response Type - determines the authorization processing flow. The value = code
    public var responseType: String {
      get { __data["responseType"] }
      set { __data["responseType"] = newValue }
    }

    /// Scope of the user like  READ_CONSUMERS INVOKE_GRAPH_QRY_B
    public var scope: String {
      get { __data["scope"] }
      set { __data["scope"] = newValue }
    }

    /// State - value used to maintain state between the request and the callback
    public var state: String {
      get { __data["state"] }
      set { __data["state"] = newValue }
    }

    /// Grant type like authorization_code
    public var grantType: String {
      get { __data["grantType"] }
      set { __data["grantType"] = newValue }
    }

    /// Device identifier encoded as JWT token
    public var deviceToken: GraphQLNullable<String> {
      get { __data["deviceToken"] }
      set { __data["deviceToken"] = newValue }
    }
  }

}
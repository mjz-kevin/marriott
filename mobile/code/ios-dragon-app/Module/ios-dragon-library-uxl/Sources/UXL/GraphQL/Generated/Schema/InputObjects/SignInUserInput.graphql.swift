// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Sign in user input
  nonisolated struct SignInUserInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      userName: ID,
      password: String,
      clientId: GraphQLNullable<String> = nil,
      redirectUri: GraphQLNullable<String> = nil,
      responseType: String,
      scope: String,
      state: String,
      grantType: String,
      deviceInformation: String,
      isMfaRechoice: GraphQLNullable<Bool> = nil,
      deviceToken: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "userName": userName,
        "password": password,
        "clientId": clientId,
        "redirectUri": redirectUri,
        "responseType": responseType,
        "scope": scope,
        "state": state,
        "grantType": grantType,
        "deviceInformation": deviceInformation,
        "isMfaRechoice": isMfaRechoice,
        "deviceToken": deviceToken
      ])
    }

    /// Customer identifier
    public var userName: ID {
      get { __data["userName"] }
      set { __data["userName"] = newValue }
    }

    /// Password
    public var password: String {
      get { __data["password"] }
      set { __data["password"] = newValue }
    }

    /// Client name like marriott_android_client
    public var clientId: GraphQLNullable<String> {
      get { __data["clientId"] }
      set { __data["clientId"] = newValue }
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

    /// Member device information - it is the source information, from where the request is coming. For web, it can be an ip address and for mobile, it can be device id or device name.
    public var deviceInformation: String {
      get { __data["deviceInformation"] }
      set { __data["deviceInformation"] = newValue }
    }

    /// Flag to Identify rechoice scenario. Default value FALSE and for rechoice call, value should be TRUE
    public var isMfaRechoice: GraphQLNullable<Bool> {
      get { __data["isMfaRechoice"] }
      set { __data["isMfaRechoice"] = newValue }
    }

    /// Device identifier encoded as JWT token
    public var deviceToken: GraphQLNullable<String> {
      get { __data["deviceToken"] }
      set { __data["deviceToken"] = newValue }
    }
  }

}
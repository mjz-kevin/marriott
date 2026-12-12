// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Input for refresh access token
  nonisolated struct RefreshAccessTokenInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      grantType: String,
      redirectUri: String,
      refreshToken: String
    ) {
      __data = InputDict([
        "grantType": grantType,
        "redirectUri": redirectUri,
        "refreshToken": refreshToken
      ])
    }

    /// Grant type like refresh_token
    public var grantType: String {
      get { __data["grantType"] }
      set { __data["grantType"] = newValue }
    }

    /// Redirect URI for authorization to which the response will be sent, like https://www.marriott.com
    public var redirectUri: String {
      get { __data["redirectUri"] }
      set { __data["redirectUri"] = newValue }
    }

    /// Refresh Token - it is provided to the server for the sole purpose of getting a fresh access token for the same session.A refresh token typically has a lifetime of 45 days.
    public var refreshToken: String {
      get { __data["refreshToken"] }
      set { __data["refreshToken"] = newValue }
    }
  }

}
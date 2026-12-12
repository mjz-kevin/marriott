// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class RefreshAccessTokenResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.RefreshAccessTokenResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<RefreshAccessTokenResponse>>

  public struct MockFields: Sendable {
    @Field<String>("accessToken") public var accessToken
    @Field<Int>("expiresIn") public var expiresIn
    @Field<String>("idToken") public var idToken
    @Field<String>("scope") public var scope
    @Field<[RefreshAccessTokenStatus?]>("status") public var status
    @Field<String>("tokenType") public var tokenType
  }
}

public extension Mock where O == RefreshAccessTokenResponse {
  convenience init(
    accessToken: String? = nil,
    expiresIn: Int? = nil,
    idToken: String? = nil,
    scope: String? = nil,
    status: [(any AnyMock)?]? = nil,
    tokenType: String? = nil
  ) {
    self.init()
    _setScalar(accessToken, for: \.accessToken)
    _setScalar(expiresIn, for: \.expiresIn)
    _setScalar(idToken, for: \.idToken)
    _setScalar(scope, for: \.scope)
    _setList(status, for: \.status)
    _setScalar(tokenType, for: \.tokenType)
  }
}

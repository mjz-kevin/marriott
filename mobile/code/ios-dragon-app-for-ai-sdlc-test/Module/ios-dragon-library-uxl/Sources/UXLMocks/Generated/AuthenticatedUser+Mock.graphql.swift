// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class AuthenticatedUser: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.AuthenticatedUser
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<AuthenticatedUser>>

  public struct MockFields: Sendable {
    @Field<String>("accessToken") public var accessToken
    @Field<String>("alternateCustomerId") public var alternateCustomerId
    @Field<String>("customerId") public var customerId
    @Field<Int>("expiresIn") public var expiresIn
    @Field<String>("idToken") public var idToken
    @Field<String>("refreshToken") public var refreshToken
    @Field<String>("scope") public var scope
    @Field<[SignInUserStatus?]>("status") public var status
    @Field<String>("tokenType") public var tokenType
  }
}

public extension Mock where O == AuthenticatedUser {
  convenience init(
    accessToken: String? = nil,
    alternateCustomerId: String? = nil,
    customerId: String? = nil,
    expiresIn: Int? = nil,
    idToken: String? = nil,
    refreshToken: String? = nil,
    scope: String? = nil,
    status: [(any AnyMock)?]? = nil,
    tokenType: String? = nil
  ) {
    self.init()
    _setScalar(accessToken, for: \.accessToken)
    _setScalar(alternateCustomerId, for: \.alternateCustomerId)
    _setScalar(customerId, for: \.customerId)
    _setScalar(expiresIn, for: \.expiresIn)
    _setScalar(idToken, for: \.idToken)
    _setScalar(refreshToken, for: \.refreshToken)
    _setScalar(scope, for: \.scope)
    _setList(status, for: \.status)
    _setScalar(tokenType, for: \.tokenType)
  }
}

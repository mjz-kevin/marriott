// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class OneTimePasswordRequiredResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.OneTimePasswordRequiredResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<OneTimePasswordRequiredResponse>>

  public struct MockFields: Sendable {
    @Field<String>("alternateCustomerId") public var alternateCustomerId
    @Field<String>("emailAddress") public var emailAddress
    @Field<[String?]>("mfaOptions") public var mfaOptions
    @Field<[Phone?]>("phones") public var phones
    @Field<String>("sessionId") public var sessionId
  }
}

public extension Mock where O == OneTimePasswordRequiredResponse {
  convenience init(
    alternateCustomerId: String? = nil,
    emailAddress: String? = nil,
    mfaOptions: [String?]? = nil,
    phones: [Mock<Phone>?]? = nil,
    sessionId: String? = nil
  ) {
    self.init()
    _setScalar(alternateCustomerId, for: \.alternateCustomerId)
    _setScalar(emailAddress, for: \.emailAddress)
    _setScalarList(mfaOptions, for: \.mfaOptions)
    _setList(phones, for: \.phones)
    _setScalar(sessionId, for: \.sessionId)
  }
}

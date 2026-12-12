// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class ElevatedTokenRequiredError: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.ElevatedTokenRequiredError
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<ElevatedTokenRequiredError>>

  public struct MockFields: Sendable {
    @Field<String>("emailAddress") public var emailAddress
    @Field<[String?]>("mfaOptions") public var mfaOptions
    @Field<[Phone?]>("phones") public var phones
    @Field<String>("sessionId") public var sessionId
  }
}

public extension Mock where O == ElevatedTokenRequiredError {
  convenience init(
    emailAddress: String? = nil,
    mfaOptions: [String?]? = nil,
    phones: [Mock<Phone>?]? = nil,
    sessionId: String? = nil
  ) {
    self.init()
    _setScalar(emailAddress, for: \.emailAddress)
    _setScalarList(mfaOptions, for: \.mfaOptions)
    _setList(phones, for: \.phones)
    _setScalar(sessionId, for: \.sessionId)
  }
}

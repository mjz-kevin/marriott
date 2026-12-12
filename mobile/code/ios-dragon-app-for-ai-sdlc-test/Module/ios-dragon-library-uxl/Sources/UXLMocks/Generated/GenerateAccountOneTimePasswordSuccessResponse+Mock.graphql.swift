// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class GenerateAccountOneTimePasswordSuccessResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.GenerateAccountOneTimePasswordSuccessResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<GenerateAccountOneTimePasswordSuccessResponse>>

  public struct MockFields: Sendable {
    @Field<String>("emailAddress") public var emailAddress
    @Field<String>("phoneNumber") public var phoneNumber
    @Field<String>("transactionId") public var transactionId
  }
}

public extension Mock where O == GenerateAccountOneTimePasswordSuccessResponse {
  convenience init(
    emailAddress: String? = nil,
    phoneNumber: String? = nil,
    transactionId: String? = nil
  ) {
    self.init()
    _setScalar(emailAddress, for: \.emailAddress)
    _setScalar(phoneNumber, for: \.phoneNumber)
    _setScalar(transactionId, for: \.transactionId)
  }
}

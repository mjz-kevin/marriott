// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class ResetCustomerPasswordResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.ResetCustomerPasswordResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<ResetCustomerPasswordResponse>>

  public struct MockFields: Sendable {
    @Field<String>("email") public var email
    @Field<Bool>("isEmailExists") public var isEmailExists
    @Field<Bool>("isPhoneExists") public var isPhoneExists
    @Field<String>("phone") public var phone
    @Field<[ResetCustomerPasswordStatus?]>("status") public var status
    @Field<String>("token") public var token
    @Field<String>("transactionId") public var transactionId
  }
}

public extension Mock where O == ResetCustomerPasswordResponse {
  convenience init(
    email: String? = nil,
    isEmailExists: Bool? = nil,
    isPhoneExists: Bool? = nil,
    phone: String? = nil,
    status: [(any AnyMock)?]? = nil,
    token: String? = nil,
    transactionId: String? = nil
  ) {
    self.init()
    _setScalar(email, for: \.email)
    _setScalar(isEmailExists, for: \.isEmailExists)
    _setScalar(isPhoneExists, for: \.isPhoneExists)
    _setScalar(phone, for: \.phone)
    _setList(status, for: \.status)
    _setScalar(token, for: \.token)
    _setScalar(transactionId, for: \.transactionId)
  }
}

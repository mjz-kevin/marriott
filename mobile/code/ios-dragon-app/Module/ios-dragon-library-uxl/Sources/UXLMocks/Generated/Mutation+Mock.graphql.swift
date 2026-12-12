// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class Mutation: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.Mutation
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<Mutation>>

  public struct MockFields: Sendable {
    @Field<ActivateCustomerResponse>("activateCustomer") public var activateCustomer
    @Field<UpdateCustomerPasswordResponse>("completeCustomerPasswordReset") public var completeCustomerPasswordReset
    @Field<EnrollCustomerInlineResponse>("enrollCustomerInline") public var enrollCustomerInline
    @Field<HighRiskTransactionMutation>("highRiskTransaction") public var highRiskTransaction
    @Field<RegisterMobilePhoneResponse>("registerMobilePhone") public var registerMobilePhone
    @Field<ResetCustomerPasswordResponse>("resetCustomerPassword") public var resetCustomerPassword
  }
}

public extension Mock where O == Mutation {
  convenience init(
    activateCustomer: Mock<ActivateCustomerResponse>? = nil,
    completeCustomerPasswordReset: Mock<UpdateCustomerPasswordResponse>? = nil,
    enrollCustomerInline: (any AnyMock)? = nil,
    highRiskTransaction: Mock<HighRiskTransactionMutation>? = nil,
    registerMobilePhone: Mock<RegisterMobilePhoneResponse>? = nil,
    resetCustomerPassword: Mock<ResetCustomerPasswordResponse>? = nil
  ) {
    self.init()
    _setEntity(activateCustomer, for: \.activateCustomer)
    _setEntity(completeCustomerPasswordReset, for: \.completeCustomerPasswordReset)
    _setEntity(enrollCustomerInline, for: \.enrollCustomerInline)
    _setEntity(highRiskTransaction, for: \.highRiskTransaction)
    _setEntity(registerMobilePhone, for: \.registerMobilePhone)
    _setEntity(resetCustomerPassword, for: \.resetCustomerPassword)
  }
}

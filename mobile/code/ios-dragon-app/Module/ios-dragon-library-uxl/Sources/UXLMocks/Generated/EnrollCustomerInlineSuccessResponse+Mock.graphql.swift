// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class EnrollCustomerInlineSuccessResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.EnrollCustomerInlineSuccessResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<EnrollCustomerInlineSuccessResponse>>

  public struct MockFields: Sendable {
    @Field<String>("accessToken") public var accessToken
    @Field<AssociateOrderToProfile>("associateOrderToProfile") public var associateOrderToProfile
    @Field<Customer>("customer") public var customer
    @Field<Int>("expiresIn") public var expiresIn
    @Field<String>("idToken") public var idToken
    @Field<[PromotionAssociatedStatus?]>("promotionAssociatedStatus") public var promotionAssociatedStatus
    @Field<String>("refreshToken") public var refreshToken
    @Field<String>("rewardsNumber") public var rewardsNumber
    @Field<String>("scope") public var scope
    @Field<String>("tokenType") public var tokenType
  }
}

public extension Mock where O == EnrollCustomerInlineSuccessResponse {
  convenience init(
    accessToken: String? = nil,
    associateOrderToProfile: Mock<AssociateOrderToProfile>? = nil,
    customer: Mock<Customer>? = nil,
    expiresIn: Int? = nil,
    idToken: String? = nil,
    promotionAssociatedStatus: [(any AnyMock)?]? = nil,
    refreshToken: String? = nil,
    rewardsNumber: String? = nil,
    scope: String? = nil,
    tokenType: String? = nil
  ) {
    self.init()
    _setScalar(accessToken, for: \.accessToken)
    _setEntity(associateOrderToProfile, for: \.associateOrderToProfile)
    _setEntity(customer, for: \.customer)
    _setScalar(expiresIn, for: \.expiresIn)
    _setScalar(idToken, for: \.idToken)
    _setList(promotionAssociatedStatus, for: \.promotionAssociatedStatus)
    _setScalar(refreshToken, for: \.refreshToken)
    _setScalar(rewardsNumber, for: \.rewardsNumber)
    _setScalar(scope, for: \.scope)
    _setScalar(tokenType, for: \.tokenType)
  }
}

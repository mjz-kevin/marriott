// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class AssociateOrderToProfile: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.AssociateOrderToProfile
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<AssociateOrderToProfile>>

  public struct MockFields: Sendable {
    @Field<OrderAssociatedStatus>("orderAssociatedStatus") public var orderAssociatedStatus
  }
}

public extension Mock where O == AssociateOrderToProfile {
  convenience init(
    orderAssociatedStatus: (any AnyMock)? = nil
  ) {
    self.init()
    _setEntity(orderAssociatedStatus, for: \.orderAssociatedStatus)
  }
}

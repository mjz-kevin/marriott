// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerEmailAddress: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerEmailAddress
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerEmailAddress>>

  public struct MockFields: Sendable {
    @Field<String>("address") public var address
    @Field<Bool>("primary") public var primary
  }
}

public extension Mock where O == CustomerEmailAddress {
  convenience init(
    address: String = "",
    primary: Bool? = nil
  ) {
    self.init()
    _setScalar(address, for: \.address)
    _setScalar(primary, for: \.primary)
  }
}

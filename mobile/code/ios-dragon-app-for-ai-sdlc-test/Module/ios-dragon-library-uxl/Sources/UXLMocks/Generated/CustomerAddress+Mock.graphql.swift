// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerAddress: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerAddress
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerAddress>>

  public struct MockFields: Sendable {
    @Field<CustomerAddressDetails>("address") public var address
    @Field<CustomerAddressDetails>("localizedAddress") public var localizedAddress
  }
}

public extension Mock where O == CustomerAddress {
  convenience init(
    address: Mock<CustomerAddressDetails>? = nil,
    localizedAddress: Mock<CustomerAddressDetails>? = nil
  ) {
    self.init()
    _setEntity(address, for: \.address)
    _setEntity(localizedAddress, for: \.localizedAddress)
  }
}

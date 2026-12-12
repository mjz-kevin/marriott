// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerContactInformation: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerContactInformation
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerContactInformation>>

  public struct MockFields: Sendable {
    @Field<[CustomerAddress?]>("addresses") public var addresses
    @Field<[CustomerEmailAddress?]>("emails") public var emails
    @Field<[CustomerPhone?]>("phones") public var phones
  }
}

public extension Mock where O == CustomerContactInformation {
  convenience init(
    addresses: [Mock<CustomerAddress>?]? = nil,
    emails: [Mock<CustomerEmailAddress>?]? = nil,
    phones: [Mock<CustomerPhone>?]? = nil
  ) {
    self.init()
    _setList(addresses, for: \.addresses)
    _setList(emails, for: \.emails)
    _setList(phones, for: \.phones)
  }
}

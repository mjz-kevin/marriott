// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerCommunicationOption: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerCommunicationOption
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerCommunicationOption>>

  public struct MockFields: Sendable {
    @Field<Lookup>("method") public var method
    @Field<Bool>("subscribed") public var subscribed
    @Field<Lookup>("type") public var type
  }
}

public extension Mock where O == CustomerCommunicationOption {
  convenience init(
    method: Mock<Lookup>? = nil,
    subscribed: Bool? = nil,
    type: Mock<Lookup>? = nil
  ) {
    self.init()
    _setEntity(method, for: \.method)
    _setScalar(subscribed, for: \.subscribed)
    _setEntity(type, for: \.type)
  }
}

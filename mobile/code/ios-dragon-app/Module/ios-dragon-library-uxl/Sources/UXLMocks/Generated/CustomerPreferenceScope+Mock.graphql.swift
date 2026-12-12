// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerPreferenceScope: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerPreferenceScope
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerPreferenceScope>>

  public struct MockFields: Sendable {
    @Field<Lookup>("type") public var type
    @Field<String>("value") public var value
  }
}

public extension Mock where O == CustomerPreferenceScope {
  convenience init(
    type: Mock<Lookup>? = nil,
    value: String? = nil
  ) {
    self.init()
    _setEntity(type, for: \.type)
    _setScalar(value, for: \.value)
  }
}

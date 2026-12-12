// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class Lookups: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.Lookups
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<Lookups>>

  public struct MockFields: Sendable {
    @Field<String>("label") public var label
    @Field<[Lookup?]>("lookups") public var lookups
  }
}

public extension Mock where O == Lookups {
  convenience init(
    label: String? = nil,
    lookups: [Mock<Lookup>?]? = nil
  ) {
    self.init()
    _setScalar(label, for: \.label)
    _setList(lookups, for: \.lookups)
  }
}

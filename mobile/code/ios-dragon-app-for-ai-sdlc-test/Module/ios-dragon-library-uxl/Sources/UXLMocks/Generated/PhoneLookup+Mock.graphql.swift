// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class PhoneLookup: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.PhoneLookup
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<PhoneLookup>>

  public struct MockFields: Sendable {
    @Field<String>("code") public var code
  }
}

public extension Mock where O == PhoneLookup {
  convenience init(
    code: String = ""
  ) {
    self.init()
    _setScalar(code, for: \.code)
  }
}

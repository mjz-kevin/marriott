// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class AemContentByQueryNameResponseSuccess: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.AemContentByQueryNameResponseSuccess
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<AemContentByQueryNameResponseSuccess>>

  public struct MockFields: Sendable {
    @Field<UXLGraph.JSON>("content") public var content
  }
}

public extension Mock where O == AemContentByQueryNameResponseSuccess {
  convenience init(
    content: UXLGraph.JSON? = nil
  ) {
    self.init()
    _setScalar(content, for: \.content)
  }
}

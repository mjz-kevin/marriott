// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerPreferences: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerPreferences
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerPreferences>>

  public struct MockFields: Sendable {
    @Field<[CustomerPreference?]>("preferences") public var preferences
    @Field<Lookup>("roomPreferencePriority") public var roomPreferencePriority
  }
}

public extension Mock where O == CustomerPreferences {
  convenience init(
    preferences: [Mock<CustomerPreference>?]? = nil,
    roomPreferencePriority: Mock<Lookup>? = nil
  ) {
    self.init()
    _setList(preferences, for: \.preferences)
    _setEntity(roomPreferencePriority, for: \.roomPreferencePriority)
  }
}

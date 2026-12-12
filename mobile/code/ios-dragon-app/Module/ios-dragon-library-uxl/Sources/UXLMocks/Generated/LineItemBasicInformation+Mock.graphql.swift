// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class LineItemBasicInformation: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.LineItemBasicInformation
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<LineItemBasicInformation>>

  public struct MockFields: Sendable {
    @Field<String>("cancellationNumber") public var cancellationNumber
    @Field<UXLGraph.Date>("endDate") public var endDate
    @Field<UXLGraph.Date>("startDate") public var startDate
    @Field<Lookup>("status") public var status
  }
}

public extension Mock where O == LineItemBasicInformation {
  convenience init(
    cancellationNumber: String? = nil,
    endDate: UXLGraph.Date? = nil,
    startDate: UXLGraph.Date? = nil,
    status: Mock<Lookup>? = nil
  ) {
    self.init()
    _setScalar(cancellationNumber, for: \.cancellationNumber)
    _setScalar(endDate, for: \.endDate)
    _setScalar(startDate, for: \.startDate)
    _setEntity(status, for: \.status)
  }
}

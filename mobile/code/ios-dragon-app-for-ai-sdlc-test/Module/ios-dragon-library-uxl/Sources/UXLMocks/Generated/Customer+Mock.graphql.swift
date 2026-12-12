// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class Customer: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.Customer
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<Customer>>

  public struct MockFields: Sendable {
    @Field<[CustomerCommunicationOption?]>("communicationOptions") public var communicationOptions
    @Field<CustomerContactInformation>("contactInformation") public var contactInformation
    @Field<UXLGraph.ID>("id") public var id
    @Field<Bool>("mfaOptIn") public var mfaOptIn
    @Field<CustomerPreferences>("preferences") public var preferences
    @Field<CustomerProfile>("profile") public var profile
    @Field<AccountQrCode>("qrCode") public var qrCode
    @Field<String>("revisionToken") public var revisionToken
  }
}

public extension Mock where O == Customer {
  convenience init(
    communicationOptions: [Mock<CustomerCommunicationOption>?]? = nil,
    contactInformation: Mock<CustomerContactInformation>? = nil,
    id: UXLGraph.ID? = nil,
    mfaOptIn: Bool? = nil,
    preferences: Mock<CustomerPreferences>? = nil,
    profile: Mock<CustomerProfile>? = nil,
    qrCode: Mock<AccountQrCode>? = nil,
    revisionToken: String? = nil
  ) {
    self.init()
    _setList(communicationOptions, for: \.communicationOptions)
    _setEntity(contactInformation, for: \.contactInformation)
    _setScalar(id, for: \.id)
    _setScalar(mfaOptIn, for: \.mfaOptIn)
    _setEntity(preferences, for: \.preferences)
    _setEntity(profile, for: \.profile)
    _setEntity(qrCode, for: \.qrCode)
    _setScalar(revisionToken, for: \.revisionToken)
  }
}

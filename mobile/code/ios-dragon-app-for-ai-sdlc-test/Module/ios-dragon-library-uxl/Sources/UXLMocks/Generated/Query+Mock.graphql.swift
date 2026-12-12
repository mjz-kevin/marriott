// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class Query: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.Query
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<Query>>

  public struct MockFields: Sendable {
    @Field<ChallengeUserAdaptiveResponse>("challengeUserAdaptive") public var challengeUserAdaptive
    @Field<ContentQuery>("content") public var content
    @Field<Customer>("customer") public var customer
    @Field<CustomerActivationReadinessResponse>("customerActivationReadiness") public var customerActivationReadiness
    @Field<GenerateAccountOneTimePasswordResponse>("generateAccountOneTimePassword") public var generateAccountOneTimePassword
    @Field<LookupCustomerProfilesResponse>("lookupCustomerProfiles") public var lookupCustomerProfiles
    @Field<[Lookups?]>("lookupsByTypes") public var lookupsByTypes
    @Field<RefreshAccessTokenResponse>("refreshAccessToken") public var refreshAccessToken
    @Field<SignInUserResponse>("signInUser") public var signInUser
    @Field<AuthenticatedUser>("signInUserAdaptive") public var signInUserAdaptive
    @Field<TransliterateResponse>("transliterate") public var transliterate
  }
}

public extension Mock where O == Query {
  convenience init(
    challengeUserAdaptive: Mock<ChallengeUserAdaptiveResponse> = Mock<ChallengeUserAdaptiveResponse>(),
    content: Mock<ContentQuery> = Mock<ContentQuery>(),
    customer: Mock<Customer> = Mock<Customer>(),
    customerActivationReadiness: Mock<CustomerActivationReadinessResponse>? = nil,
    generateAccountOneTimePassword: (any AnyMock)? = nil,
    lookupCustomerProfiles: (any AnyMock)? = nil,
    lookupsByTypes: [Mock<Lookups>?] = [],
    refreshAccessToken: Mock<RefreshAccessTokenResponse>? = nil,
    signInUser: (any AnyMock)? = nil,
    signInUserAdaptive: Mock<AuthenticatedUser> = Mock<AuthenticatedUser>(),
    transliterate: Mock<TransliterateResponse>? = nil
  ) {
    self.init()
    _setEntity(challengeUserAdaptive, for: \.challengeUserAdaptive)
    _setEntity(content, for: \.content)
    _setEntity(customer, for: \.customer)
    _setEntity(customerActivationReadiness, for: \.customerActivationReadiness)
    _setEntity(generateAccountOneTimePassword, for: \.generateAccountOneTimePassword)
    _setEntity(lookupCustomerProfiles, for: \.lookupCustomerProfiles)
    _setList(lookupsByTypes, for: \.lookupsByTypes)
    _setEntity(refreshAccessToken, for: \.refreshAccessToken)
    _setEntity(signInUser, for: \.signInUser)
    _setEntity(signInUserAdaptive, for: \.signInUserAdaptive)
    _setEntity(transliterate, for: \.transliterate)
  }
}

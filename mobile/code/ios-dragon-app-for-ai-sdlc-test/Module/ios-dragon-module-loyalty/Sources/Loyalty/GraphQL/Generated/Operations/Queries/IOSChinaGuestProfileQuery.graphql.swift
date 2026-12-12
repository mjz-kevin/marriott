// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaGuestProfileQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGuestProfileQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGuestProfileQuery($customerId: ID!, $startYear: Int, $endYear: Int) { customer(id: $customerId) { __typename mfaOptIn revisionToken loyaltyInformation { __typename nightlyUpgradeAwards { __typename available { __typename details { __typename count expirationDate } } } certificates { __typename edges { __typename node { __typename expirationDate awardType { __typename description } } } } customerId rewards { __typename achieveLevelReasonCode number lifetimePoints currentPointBalance currentPointsBalanceDistribution { __typename marriottVacationsWorldwidePoints } currency { __typename code description } programs { __typename code description } encryptedNumber level { __typename code description } levelType { __typename code description } nextLevel { __typename code description } nextLevelType { __typename code description } totalRevenue otpOverride partners { __typename account code description preferred } enrollmentDate eliteLifetimeLevel { __typename code description } datePointsExpire lastQualifyingActivityDate eliteLifetimeNights eliteNightsToAchieveNext eliteNightsToRenewCurrent fiveStar vistanaPointsExpired isExempt eliteTenure { __typename details { __typename years code description } } ambassadorInfo { __typename email name phone workHours { __typename schedule } } } suiteNightAwards { __typename total used forfeit used available { __typename count details { __typename count issueDate expirationDate } } expired { __typename count details { __typename count issueDate expirationDate } } guaranteed requested } certificates { __typename total edges { __typename node { __typename awardType { __typename code description label } benefitKey certificateKey certificateNumber expirationDate isCancellable issueDate numberOfNights points types { __typename code description label } } } } promotions { __typename edges { __typename node { __typename ... on LoyaltyPromotion { earningDescription hurdleBalance hurdleAchieved id isPropertyPromotion name sourceOfEnrollment autoRegistered earnings { __typename description } offers { __typename id name hurdle { __typename hurdleType { __typename code label description enumCode } maximumHurdle startDate endDate } descriptions { __typename promotionId offerId name descriptions { __typename key value } } } sourceOfEnrollment progressTracked ranking state { __typename code description } } } } total } rewardsSummary { __typename yearly(startYear: $startYear, endYear: $endYear) { __typename nonStayNights nonStayNightsDetails { __typename code description subtotal } paidNights stayNights totalNights totalRevenue redemptionNights year } } programPartners { __typename associations { __typename association { __typename code codeType description } } coBrands { __typename partner { __typename code label description enumCode } } href id links { __typename rel href } relationshipList { __typename ... on ProgramPartnerRelationshipList { relationships { __typename relationshipId relationshipType { __typename code lookup } relatedEntityId attributes { __typename key value } } } } } } profile { __typename name { __typename fullName givenName surname } localizedName { __typename givenName surname } localizedLanguage { __typename ...iOSChinaCodeLookupFragment } birthday gender { __typename code } preferredLanguage { __typename code description } } featuresByGroup { __typename ancillaryFeatures { __typename feature { __typename code } value } privacyConsentFeatures { __typename feature { __typename code } value } } contactInformation { __typename ...iOSChinaUserContactInformationFragment } communicationOptions { __typename type { __typename code } subscribed method { __typename code } } subscriptions { __typename subscribed guestServiceDeviceId } } }"#,
        fragments: [IOSChinaCodeLookupFragment.self, IOSChinaUserContactInformationFragment.self]
      ))

    public var customerId: ID
    public var startYear: GraphQLNullable<Int32>
    public var endYear: GraphQLNullable<Int32>

    public init(
      customerId: ID,
      startYear: GraphQLNullable<Int32>,
      endYear: GraphQLNullable<Int32>
    ) {
      self.customerId = customerId
      self.startYear = startYear
      self.endYear = endYear
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "customerId": customerId,
      "startYear": startYear,
      "endYear": endYear
    ] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaGuestProfileQuery.Data.self
      ] }

      /// Retrieve a single customer's full information by ID or from bearer token
      public var customer: Customer { __data["customer"] }

      /// Customer
      ///
      /// Parent Type: `Customer`
      public struct Customer: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Customer }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("mfaOptIn", Bool?.self),
          .field("revisionToken", String?.self),
          .field("loyaltyInformation", LoyaltyInformation?.self),
          .field("profile", Profile?.self),
          .field("featuresByGroup", FeaturesByGroup?.self),
          .field("contactInformation", ContactInformation?.self),
          .field("communicationOptions", [CommunicationOption?]?.self),
          .field("subscriptions", [Subscription?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGuestProfileQuery.Data.Customer.self
        ] }

        /// MFA Opt-in option indicator
        public var mfaOptIn: Bool? { __data["mfaOptIn"] }
        /// Customer revisionToken for update flows. Currently this is the ETag that is returned by API and is changed with every update of the customer object.
        public var revisionToken: String? { __data["revisionToken"] }
        /// Loyalty information
        public var loyaltyInformation: LoyaltyInformation? { __data["loyaltyInformation"] }
        /// Profile attributes
        public var profile: Profile? { __data["profile"] }
        /// a comma-delimited list of groups. If one or more group(s) are present, only the attributes in these groups will be returned. If there is only one group, and defined incorrectly, an error response will be returned. If a group(s) is not defined correctly, and there is no individual attribute defined, 207 will be returned.
        public var featuresByGroup: FeaturesByGroup? { __data["featuresByGroup"] }
        /// Contact information
        public var contactInformation: ContactInformation? { __data["contactInformation"] }
        /// Communication options
        public var communicationOptions: [CommunicationOption?]? { __data["communicationOptions"] }
        /// Subscriptions
        public var subscriptions: [Subscription?]? { __data["subscriptions"] }

        /// Customer.LoyaltyInformation
        ///
        /// Parent Type: `LoyaltyInformation`
        public struct LoyaltyInformation: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyInformation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("nightlyUpgradeAwards", NightlyUpgradeAwards?.self),
            .field("certificates", Certificates?.self),
            .field("customerId", LoyaltyUXLGraph.ID.self),
            .field("rewards", Rewards?.self),
            .field("suiteNightAwards", SuiteNightAwards?.self),
            .field("promotions", Promotions?.self),
            .field("rewardsSummary", RewardsSummary?.self),
            .field("programPartners", ProgramPartners?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.self
          ] }

          /// Provides upgrade awards summary and details on NUAs
          public var nightlyUpgradeAwards: NightlyUpgradeAwards? { __data["nightlyUpgradeAwards"] }
          /// Certificate details
          public var certificates: Certificates? { __data["certificates"] }
          /// Needed for reference to customer object (parent)
          public var customerId: LoyaltyUXLGraph.ID { __data["customerId"] }
          /// Rewards details
          public var rewards: Rewards? { __data["rewards"] }
          /// Suite night awards details
          @available(*, deprecated, message: "use nightlyUpgradedAwards instead")
          public var suiteNightAwards: SuiteNightAwards? { __data["suiteNightAwards"] }
          /// Promotions details
          public var promotions: Promotions? { __data["promotions"] }
          /// Rewards Summary details
          public var rewardsSummary: RewardsSummary? { __data["rewardsSummary"] }
          /// Program partners
          public var programPartners: ProgramPartners? { __data["programPartners"] }

          /// Customer.LoyaltyInformation.NightlyUpgradeAwards
          ///
          /// Parent Type: `NightlyUpgradeAwards`
          public struct NightlyUpgradeAwards: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.NightlyUpgradeAwards }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("available", Available?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.NightlyUpgradeAwards.self
            ] }

            /// available suite night award
            public var available: Available? { __data["available"] }

            /// Customer.LoyaltyInformation.NightlyUpgradeAwards.Available
            ///
            /// Parent Type: `NightlyUpgradeAward`
            public struct Available: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.NightlyUpgradeAward }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("details", [Detail?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.NightlyUpgradeAwards.Available.self
              ] }

              /// Details
              public var details: [Detail?]? { __data["details"] }

              /// Customer.LoyaltyInformation.NightlyUpgradeAwards.Available.Detail
              ///
              /// Parent Type: `NightlyUpgradeAwardDetail`
              public struct Detail: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.NightlyUpgradeAwardDetail }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("count", Int?.self),
                  .field("expirationDate", LoyaltyUXLGraph.Date?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.NightlyUpgradeAwards.Available.Detail.self
                ] }

                /// total number
                public var count: Int? { __data["count"] }
                /// date of expiry
                public var expirationDate: LoyaltyUXLGraph.Date? { __data["expirationDate"] }
              }
            }
          }

          /// Customer.LoyaltyInformation.Certificates
          ///
          /// Parent Type: `LoyaltyCertificateConnection`
          public struct Certificates: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyCertificateConnection }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("edges", [Edge?].self),
              .field("total", Int?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Certificates.self
            ] }

            public var edges: [Edge?] { __data["edges"] }
            public var total: Int? { __data["total"] }

            /// Customer.LoyaltyInformation.Certificates.Edge
            ///
            /// Parent Type: `LoyaltyCertificateEdge`
            public struct Edge: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyCertificateEdge }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("node", Node?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Certificates.Edge.self
              ] }

              public var node: Node? { __data["node"] }

              /// Customer.LoyaltyInformation.Certificates.Edge.Node
              ///
              /// Parent Type: `LoyaltyCertificate`
              public struct Node: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyCertificate }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("expirationDate", LoyaltyUXLGraph.Date?.self),
                  .field("awardType", AwardType?.self),
                  .field("benefitKey", String?.self),
                  .field("certificateKey", String?.self),
                  .field("certificateNumber", String?.self),
                  .field("isCancellable", Bool?.self),
                  .field("issueDate", LoyaltyUXLGraph.Date?.self),
                  .field("numberOfNights", Int?.self),
                  .field("points", Int?.self),
                  .field("types", [Type_SelectionSet?]?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Certificates.Edge.Node.self
                ] }

                /// expiration date of the certificate
                public var expirationDate: LoyaltyUXLGraph.Date? { __data["expirationDate"] }
                /// award type of the certificate
                public var awardType: AwardType? { __data["awardType"] }
                /// benefit key
                public var benefitKey: String? { __data["benefitKey"] }
                /// certificate key
                public var certificateKey: String? { __data["certificateKey"] }
                /// certificate number
                public var certificateNumber: String? { __data["certificateNumber"] }
                /// is the certificate cancellable
                public var isCancellable: Bool? { __data["isCancellable"] }
                /// certificate issue date
                public var issueDate: LoyaltyUXLGraph.Date? { __data["issueDate"] }
                /// number of nights
                public var numberOfNights: Int? { __data["numberOfNights"] }
                /// points
                public var points: Int? { __data["points"] }
                /// types of certificate
                public var types: [Type_SelectionSet?]? { __data["types"] }

                /// Customer.LoyaltyInformation.Certificates.Edge.Node.AwardType
                ///
                /// Parent Type: `Lookup`
                public struct AwardType: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("description", String?.self),
                    .field("code", String.self),
                    .field("label", String?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Certificates.Edge.Node.AwardType.self
                  ] }

                  /// In-language description
                  public var description: String? { __data["description"] }
                  /// Unique language-independent identifier
                  public var code: String { __data["code"] }
                  /// In-language  label
                  public var label: String? { __data["label"] }
                }

                /// Customer.LoyaltyInformation.Certificates.Edge.Node.Type_SelectionSet
                ///
                /// Parent Type: `Lookup`
                public struct Type_SelectionSet: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("code", String.self),
                    .field("description", String?.self),
                    .field("label", String?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Certificates.Edge.Node.Type_SelectionSet.self
                  ] }

                  /// Unique language-independent identifier
                  public var code: String { __data["code"] }
                  /// In-language description
                  public var description: String? { __data["description"] }
                  /// In-language  label
                  public var label: String? { __data["label"] }
                }
              }
            }
          }

          /// Customer.LoyaltyInformation.Rewards
          ///
          /// Parent Type: `Rewards`
          public struct Rewards: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Rewards }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("achieveLevelReasonCode", String?.self),
              .field("number", String?.self),
              .field("lifetimePoints", String?.self),
              .field("currentPointBalance", Int?.self),
              .field("currentPointsBalanceDistribution", CurrentPointsBalanceDistribution?.self),
              .field("currency", Currency?.self),
              .field("programs", [Program?]?.self),
              .field("encryptedNumber", String?.self),
              .field("level", Level?.self),
              .field("levelType", LevelType?.self),
              .field("nextLevel", NextLevel?.self),
              .field("nextLevelType", NextLevelType?.self),
              .field("totalRevenue", Int?.self),
              .field("otpOverride", Bool?.self),
              .field("partners", [Partner?]?.self),
              .field("enrollmentDate", LoyaltyUXLGraph.Date?.self),
              .field("eliteLifetimeLevel", EliteLifetimeLevel?.self),
              .field("datePointsExpire", LoyaltyUXLGraph.Date?.self),
              .field("lastQualifyingActivityDate", LoyaltyUXLGraph.Date?.self),
              .field("eliteLifetimeNights", Int?.self),
              .field("eliteNightsToAchieveNext", Int?.self),
              .field("eliteNightsToRenewCurrent", Int?.self),
              .field("fiveStar", Bool?.self),
              .field("vistanaPointsExpired", Bool?.self),
              .field("isExempt", Bool?.self),
              .field("eliteTenure", EliteTenure?.self),
              .field("ambassadorInfo", AmbassadorInfo?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.self
            ] }

            /// Code which identifies how the member achieved their status
            public var achieveLevelReasonCode: String? { __data["achieveLevelReasonCode"] }
            public var number: String? { __data["number"] }
            /// points for lifetime
            public var lifetimePoints: String? { __data["lifetimePoints"] }
            /// current balance points
            public var currentPointBalance: Int? { __data["currentPointBalance"] }
            /// points distribution in terms of rewards points, vistana points, marriottVacationsWorldwidePoints
            public var currentPointsBalanceDistribution: CurrentPointsBalanceDistribution? { __data["currentPointsBalanceDistribution"] }
            /// rewards-currency-types
            public var currency: Currency? { __data["currency"] }
            /// reward program types eg: The Ritz-Carlton Rewards
            public var programs: [Program?]? { __data["programs"] }
            public var encryptedNumber: String? { __data["encryptedNumber"] }
            /// rewards-level-types
            public var level: Level? { __data["level"] }
            /// rewards-level-type-types
            public var levelType: LevelType? { __data["levelType"] }
            /// rewards-level-types
            public var nextLevel: NextLevel? { __data["nextLevel"] }
            /// rewards-level-type-types
            public var nextLevelType: NextLevelType? { __data["nextLevelType"] }
            /// total revenue
            public var totalRevenue: Int? { __data["totalRevenue"] }
            /// allow otp overrride
            public var otpOverride: Bool? { __data["otpOverride"] }
            /// reward partner types eg: United Airlines Mileage Plus
            public var partners: [Partner?]? { __data["partners"] }
            /// date of enrollment
            public var enrollmentDate: LoyaltyUXLGraph.Date? { __data["enrollmentDate"] }
            /// rewards-level-type-types eg: Lifetime Platinum Elite
            public var eliteLifetimeLevel: EliteLifetimeLevel? { __data["eliteLifetimeLevel"] }
            /// Date Points Expire. This will always reflect EST time zone regardless of where the user is based
            public var datePointsExpire: LoyaltyUXLGraph.Date? { __data["datePointsExpire"] }
            /// last qualifying activity date
            public var lastQualifyingActivityDate: LoyaltyUXLGraph.Date? { __data["lastQualifyingActivityDate"] }
            /// number of elite life time nights
            public var eliteLifetimeNights: Int? { __data["eliteLifetimeNights"] }
            /// points to be achieved for next
            public var eliteNightsToAchieveNext: Int? { __data["eliteNightsToAchieveNext"] }
            /// points to renew current
            public var eliteNightsToRenewCurrent: Int? { __data["eliteNightsToRenewCurrent"] }
            /// is it five star
            public var fiveStar: Bool? { __data["fiveStar"] }
            /// date on which vistana points expire
            public var vistanaPointsExpired: Bool? { __data["vistanaPointsExpired"] }
            /// is it exempted
            public var isExempt: Bool? { __data["isExempt"] }
            /// details of elite tenure - eg: elite-gold-tenure, elite-silver-tenure
            public var eliteTenure: EliteTenure? { __data["eliteTenure"] }
            /// Ambassador Info
            public var ambassadorInfo: AmbassadorInfo? { __data["ambassadorInfo"] }

            /// Customer.LoyaltyInformation.Rewards.CurrentPointsBalanceDistribution
            ///
            /// Parent Type: `RewardPointsBalanceDistribution`
            public struct CurrentPointsBalanceDistribution: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardPointsBalanceDistribution }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("marriottVacationsWorldwidePoints", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.CurrentPointsBalanceDistribution.self
              ] }

              public var marriottVacationsWorldwidePoints: String? { __data["marriottVacationsWorldwidePoints"] }
            }

            /// Customer.LoyaltyInformation.Rewards.Currency
            ///
            /// Parent Type: `Lookup`
            public struct Currency: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.Currency.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
            }

            /// Customer.LoyaltyInformation.Rewards.Program
            ///
            /// Parent Type: `RewardProgramType`
            public struct Program: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardProgramType }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String?.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.Program.self
              ] }

              public var code: String? { __data["code"] }
              public var description: String? { __data["description"] }
            }

            /// Customer.LoyaltyInformation.Rewards.Level
            ///
            /// Parent Type: `Lookup`
            public struct Level: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.Level.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
            }

            /// Customer.LoyaltyInformation.Rewards.LevelType
            ///
            /// Parent Type: `Lookup`
            public struct LevelType: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.LevelType.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
            }

            /// Customer.LoyaltyInformation.Rewards.NextLevel
            ///
            /// Parent Type: `Lookup`
            public struct NextLevel: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.NextLevel.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
            }

            /// Customer.LoyaltyInformation.Rewards.NextLevelType
            ///
            /// Parent Type: `Lookup`
            public struct NextLevelType: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.NextLevelType.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
            }

            /// Customer.LoyaltyInformation.Rewards.Partner
            ///
            /// Parent Type: `RewardPartner`
            public struct Partner: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardPartner }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("account", String?.self),
                .field("code", String?.self),
                .field("description", String?.self),
                .field("preferred", Bool?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.Partner.self
              ] }

              public var account: String? { __data["account"] }
              public var code: String? { __data["code"] }
              public var description: String? { __data["description"] }
              public var preferred: Bool? { __data["preferred"] }
            }

            /// Customer.LoyaltyInformation.Rewards.EliteLifetimeLevel
            ///
            /// Parent Type: `Lookup`
            public struct EliteLifetimeLevel: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.EliteLifetimeLevel.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
            }

            /// Customer.LoyaltyInformation.Rewards.EliteTenure
            ///
            /// Parent Type: `RewardEliteTenure`
            public struct EliteTenure: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardEliteTenure }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("details", [Detail?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.EliteTenure.self
              ] }

              public var details: [Detail?]? { __data["details"] }

              /// Customer.LoyaltyInformation.Rewards.EliteTenure.Detail
              ///
              /// Parent Type: `RewardEliteLevelTenureType`
              public struct Detail: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardEliteLevelTenureType }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("years", Int?.self),
                  .field("code", String?.self),
                  .field("description", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.EliteTenure.Detail.self
                ] }

                public var years: Int? { __data["years"] }
                public var code: String? { __data["code"] }
                public var description: String? { __data["description"] }
              }
            }

            /// Customer.LoyaltyInformation.Rewards.AmbassadorInfo
            ///
            /// Parent Type: `AmbassadorInfo`
            public struct AmbassadorInfo: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.AmbassadorInfo }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("email", String?.self),
                .field("name", String?.self),
                .field("phone", String?.self),
                .field("workHours", [WorkHour?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.AmbassadorInfo.self
              ] }

              /// Ambassador email
              public var email: String? { __data["email"] }
              /// Ambassador name
              public var name: String? { __data["name"] }
              /// Ambassador phone number
              public var phone: String? { __data["phone"] }
              /// Ambassador work schedule
              public var workHours: [WorkHour?]? { __data["workHours"] }

              /// Customer.LoyaltyInformation.Rewards.AmbassadorInfo.WorkHour
              ///
              /// Parent Type: `AmbassadorWorkingHours`
              public struct WorkHour: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.AmbassadorWorkingHours }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("schedule", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Rewards.AmbassadorInfo.WorkHour.self
                ] }

                public var schedule: String? { __data["schedule"] }
              }
            }
          }

          /// Customer.LoyaltyInformation.SuiteNightAwards
          ///
          /// Parent Type: `SuiteNightAwards`
          public struct SuiteNightAwards: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.SuiteNightAwards }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("total", Int?.self),
              .field("used", Int?.self),
              .field("forfeit", Int?.self),
              .field("available", Available?.self),
              .field("expired", Expired?.self),
              .field("guaranteed", Int?.self),
              .field("requested", Int?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.SuiteNightAwards.self
            ] }

            /// total suite night award
            public var total: Int? { __data["total"] }
            /// used suite night award
            public var used: Int? { __data["used"] }
            /// forfeit charged - if any
            public var forfeit: Int? { __data["forfeit"] }
            /// available suite night award
            public var available: Available? { __data["available"] }
            /// expired suite night award
            public var expired: Expired? { __data["expired"] }
            /// guaranteed suite night award
            public var guaranteed: Int? { __data["guaranteed"] }
            /// requested suite night award
            public var requested: Int? { __data["requested"] }

            /// Customer.LoyaltyInformation.SuiteNightAwards.Available
            ///
            /// Parent Type: `SuiteNightAward`
            public struct Available: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.SuiteNightAward }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("count", Int?.self),
                .field("details", [Detail?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.SuiteNightAwards.Available.self
              ] }

              public var count: Int? { __data["count"] }
              public var details: [Detail?]? { __data["details"] }

              /// Customer.LoyaltyInformation.SuiteNightAwards.Available.Detail
              ///
              /// Parent Type: `SuiteNightAwardDetail`
              public struct Detail: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.SuiteNightAwardDetail }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("count", Int?.self),
                  .field("issueDate", LoyaltyUXLGraph.Date?.self),
                  .field("expirationDate", LoyaltyUXLGraph.Date?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.SuiteNightAwards.Available.Detail.self
                ] }

                /// total number
                public var count: Int? { __data["count"] }
                /// issue date 
                public var issueDate: LoyaltyUXLGraph.Date? { __data["issueDate"] }
                /// date of expiry
                public var expirationDate: LoyaltyUXLGraph.Date? { __data["expirationDate"] }
              }
            }

            /// Customer.LoyaltyInformation.SuiteNightAwards.Expired
            ///
            /// Parent Type: `SuiteNightAward`
            public struct Expired: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.SuiteNightAward }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("count", Int?.self),
                .field("details", [Detail?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.SuiteNightAwards.Expired.self
              ] }

              public var count: Int? { __data["count"] }
              public var details: [Detail?]? { __data["details"] }

              /// Customer.LoyaltyInformation.SuiteNightAwards.Expired.Detail
              ///
              /// Parent Type: `SuiteNightAwardDetail`
              public struct Detail: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.SuiteNightAwardDetail }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("count", Int?.self),
                  .field("issueDate", LoyaltyUXLGraph.Date?.self),
                  .field("expirationDate", LoyaltyUXLGraph.Date?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.SuiteNightAwards.Expired.Detail.self
                ] }

                /// total number
                public var count: Int? { __data["count"] }
                /// issue date 
                public var issueDate: LoyaltyUXLGraph.Date? { __data["issueDate"] }
                /// date of expiry
                public var expirationDate: LoyaltyUXLGraph.Date? { __data["expirationDate"] }
              }
            }
          }

          /// Customer.LoyaltyInformation.Promotions
          ///
          /// Parent Type: `LoyaltyPromotionConnection`
          public struct Promotions: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyPromotionConnection }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("edges", [Edge?].self),
              .field("total", Int?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.self
            ] }

            public var edges: [Edge?] { __data["edges"] }
            public var total: Int? { __data["total"] }

            /// Customer.LoyaltyInformation.Promotions.Edge
            ///
            /// Parent Type: `LoyaltyPromotionEdge`
            public struct Edge: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyPromotionEdge }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("node", Node?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.self
              ] }

              public var node: Node? { __data["node"] }

              /// Customer.LoyaltyInformation.Promotions.Edge.Node
              ///
              /// Parent Type: `LoyaltyPromotionInterface`
              public struct Node: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.LoyaltyPromotionInterface }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .inlineFragment(AsLoyaltyPromotion.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.self
                ] }

                public var asLoyaltyPromotion: AsLoyaltyPromotion? { _asInlineFragment() }

                /// Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion
                ///
                /// Parent Type: `LoyaltyPromotion`
                public struct AsLoyaltyPromotion: LoyaltyUXLGraph.InlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyPromotion }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("earningDescription", String?.self),
                    .field("hurdleBalance", Int?.self),
                    .field("hurdleAchieved", Int?.self),
                    .field("id", String?.self),
                    .field("isPropertyPromotion", Bool?.self),
                    .field("name", String?.self),
                    .field("sourceOfEnrollment", String?.self),
                    .field("autoRegistered", Bool?.self),
                    .field("earnings", [Earning?]?.self),
                    .field("offers", [Offer?]?.self),
                    .field("progressTracked", Bool?.self),
                    .field("ranking", Int?.self),
                    .field("state", State?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.self,
                    IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.self
                  ] }

                  /// description abiut the earning
                  public var earningDescription: String? { __data["earningDescription"] }
                  /// hurdle balance
                  public var hurdleBalance: Int? { __data["hurdleBalance"] }
                  /// hurdle achieved
                  public var hurdleAchieved: Int? { __data["hurdleAchieved"] }
                  /// promotion id
                  public var id: String? { __data["id"] }
                  /// is the property has promotions
                  public var isPropertyPromotion: Bool? { __data["isPropertyPromotion"] }
                  /// promotion name
                  public var name: String? { __data["name"] }
                  /// source of the promotion enrollment
                  public var sourceOfEnrollment: String? { __data["sourceOfEnrollment"] }
                  /// is it auto registered
                  public var autoRegistered: Bool? { __data["autoRegistered"] }
                  /// promotion earning details
                  public var earnings: [Earning?]? { __data["earnings"] }
                  /// promotion offers
                  public var offers: [Offer?]? { __data["offers"] }
                  /// is progress tracked
                  public var progressTracked: Bool? { __data["progressTracked"] }
                  /// ranking of the promotion
                  public var ranking: Int? { __data["ranking"] }
                  /// promotion-state-types
                  public var state: State? { __data["state"] }

                  /// Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Earning
                  ///
                  /// Parent Type: `LoyaltyPromotionEarning`
                  public struct Earning: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyPromotionEarning }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("description", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Earning.self
                    ] }

                    public var description: String? { __data["description"] }
                  }

                  /// Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer
                  ///
                  /// Parent Type: `LoyaltyPromotionOffer`
                  public struct Offer: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyPromotionOffer }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("id", String?.self),
                      .field("name", String?.self),
                      .field("hurdle", Hurdle?.self),
                      .field("descriptions", Descriptions?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer.self
                    ] }

                    /// promotion id
                    public var id: String? { __data["id"] }
                    /// prmotion name
                    public var name: String? { __data["name"] }
                    /// promotion hurdle
                    public var hurdle: Hurdle? { __data["hurdle"] }
                    /// promotion description
                    public var descriptions: Descriptions? { __data["descriptions"] }

                    /// Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer.Hurdle
                    ///
                    /// Parent Type: `LoyaltyPromotionHurdle`
                    public struct Hurdle: LoyaltyUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyPromotionHurdle }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("hurdleType", HurdleType?.self),
                        .field("maximumHurdle", Int?.self),
                        .field("startDate", LoyaltyUXLGraph.Date?.self),
                        .field("endDate", LoyaltyUXLGraph.Date?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer.Hurdle.self
                      ] }

                      /// promotion-hurdle-types
                      public var hurdleType: HurdleType? { __data["hurdleType"] }
                      /// maximum hurdle
                      public var maximumHurdle: Int? { __data["maximumHurdle"] }
                      /// start date of the promotion hurdle
                      public var startDate: LoyaltyUXLGraph.Date? { __data["startDate"] }
                      /// end date of the promotion hurdle
                      public var endDate: LoyaltyUXLGraph.Date? { __data["endDate"] }

                      /// Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer.Hurdle.HurdleType
                      ///
                      /// Parent Type: `Lookup`
                      public struct HurdleType: LoyaltyUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("code", String.self),
                          .field("label", String?.self),
                          .field("description", String?.self),
                          .field("enumCode", String?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer.Hurdle.HurdleType.self
                        ] }

                        /// Unique language-independent identifier
                        public var code: String { __data["code"] }
                        /// In-language  label
                        public var label: String? { __data["label"] }
                        /// In-language description
                        public var description: String? { __data["description"] }
                        /// The enumeration code for this lookup value
                        public var enumCode: String? { __data["enumCode"] }
                      }
                    }

                    /// Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer.Descriptions
                    ///
                    /// Parent Type: `PromotionOfferDescriptions`
                    public struct Descriptions: LoyaltyUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PromotionOfferDescriptions }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("promotionId", LoyaltyUXLGraph.ID.self),
                        .field("offerId", LoyaltyUXLGraph.ID.self),
                        .field("name", String?.self),
                        .field("descriptions", [Description?]?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer.Descriptions.self
                      ] }

                      /// Promotion Id
                      public var promotionId: LoyaltyUXLGraph.ID { __data["promotionId"] }
                      /// Offer Id
                      public var offerId: LoyaltyUXLGraph.ID { __data["offerId"] }
                      public var name: String? { __data["name"] }
                      /// List of description in key/value pair
                      public var descriptions: [Description?]? { __data["descriptions"] }

                      /// Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer.Descriptions.Description
                      ///
                      /// Parent Type: `PromotionDescription`
                      public struct Description: LoyaltyUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PromotionDescription }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("key", String?.self),
                          .field("value", String?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer.Descriptions.Description.self
                        ] }

                        /// Terms
                        public var key: String? { __data["key"] }
                        /// Details of key
                        public var value: String? { __data["value"] }
                      }
                    }
                  }

                  /// Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.State
                  ///
                  /// Parent Type: `Lookup`
                  public struct State: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("code", String.self),
                      .field("description", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.State.self
                    ] }

                    /// Unique language-independent identifier
                    public var code: String { __data["code"] }
                    /// In-language description
                    public var description: String? { __data["description"] }
                  }
                }
              }
            }
          }

          /// Customer.LoyaltyInformation.RewardsSummary
          ///
          /// Parent Type: `RewardsSummary`
          public struct RewardsSummary: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardsSummary }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("yearly", [Yearly?]?.self, arguments: [
                "startYear": .variable("startYear"),
                "endYear": .variable("endYear")
              ]),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.RewardsSummary.self
            ] }

            /// yearly summary eg: totalNights, stayNights, paidNights
            public var yearly: [Yearly?]? { __data["yearly"] }

            /// Customer.LoyaltyInformation.RewardsSummary.Yearly
            ///
            /// Parent Type: `RewardYearlySummary`
            public struct Yearly: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardYearlySummary }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("nonStayNights", Int?.self),
                .field("nonStayNightsDetails", [NonStayNightsDetail?]?.self),
                .field("paidNights", Int?.self),
                .field("stayNights", Int?.self),
                .field("totalNights", Int?.self),
                .field("totalRevenue", Int?.self),
                .field("redemptionNights", Int?.self),
                .field("year", Int.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.RewardsSummary.Yearly.self
              ] }

              /// number of non stay nights
              public var nonStayNights: Int? { __data["nonStayNights"] }
              /// details of the non stay nights
              public var nonStayNightsDetails: [NonStayNightsDetail?]? { __data["nonStayNightsDetails"] }
              /// number of paid nights
              public var paidNights: Int? { __data["paidNights"] }
              /// number of stay nights
              public var stayNights: Int? { __data["stayNights"] }
              /// total number of nights
              public var totalNights: Int? { __data["totalNights"] }
              /// total revenue of the year
              public var totalRevenue: Int? { __data["totalRevenue"] }
              /// number of redemption nights
              public var redemptionNights: Int? { __data["redemptionNights"] }
              /// year
              public var year: Int { __data["year"] }

              /// Customer.LoyaltyInformation.RewardsSummary.Yearly.NonStayNightsDetail
              ///
              /// Parent Type: `RewardYearlyNonStayNightDetail`
              public struct NonStayNightsDetail: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardYearlyNonStayNightDetail }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("code", String?.self),
                  .field("description", String?.self),
                  .field("subtotal", Int?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.RewardsSummary.Yearly.NonStayNightsDetail.self
                ] }

                public var code: String? { __data["code"] }
                public var description: String? { __data["description"] }
                public var subtotal: Int? { __data["subtotal"] }
              }
            }
          }

          /// Customer.LoyaltyInformation.ProgramPartners
          ///
          /// Parent Type: `ProgramPartners`
          public struct ProgramPartners: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProgramPartners }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("associations", [Association?]?.self),
              .field("coBrands", [CoBrand?]?.self),
              .field("href", String?.self),
              .field("id", String?.self),
              .field("links", [Link?]?.self),
              .field("relationshipList", RelationshipList?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.self
            ] }

            /// associations
            public var associations: [Association?]? { __data["associations"] }
            /// co brands
            public var coBrands: [CoBrand?]? { __data["coBrands"] }
            /// href
            public var href: String? { __data["href"] }
            /// id
            public var id: String? { __data["id"] }
            /// links
            public var links: [Link?]? { __data["links"] }
            /// relationshipList
            public var relationshipList: RelationshipList? { __data["relationshipList"] }

            /// Customer.LoyaltyInformation.ProgramPartners.Association
            ///
            /// Parent Type: `ProgramPartnerAssociation`
            public struct Association: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProgramPartnerAssociation }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("association", Association?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.Association.self
              ] }

              /// association
              public var association: Association? { __data["association"] }

              /// Customer.LoyaltyInformation.ProgramPartners.Association.Association
              ///
              /// Parent Type: `Association`
              public struct Association: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Association }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("code", String?.self),
                  .field("codeType", String?.self),
                  .field("description", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.Association.Association.self
                ] }

                /// code
                public var code: String? { __data["code"] }
                /// codeType
                public var codeType: String? { __data["codeType"] }
                /// description
                public var description: String? { __data["description"] }
              }
            }

            /// Customer.LoyaltyInformation.ProgramPartners.CoBrand
            ///
            /// Parent Type: `ProgramPartnerCoBrand`
            public struct CoBrand: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProgramPartnerCoBrand }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("partner", Partner?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.CoBrand.self
              ] }

              /// partner
              public var partner: Partner? { __data["partner"] }

              /// Customer.LoyaltyInformation.ProgramPartners.CoBrand.Partner
              ///
              /// Parent Type: `Lookup`
              public struct Partner: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("code", String.self),
                  .field("label", String?.self),
                  .field("description", String?.self),
                  .field("enumCode", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.CoBrand.Partner.self
                ] }

                /// Unique language-independent identifier
                public var code: String { __data["code"] }
                /// In-language  label
                public var label: String? { __data["label"] }
                /// In-language description
                public var description: String? { __data["description"] }
                /// The enumeration code for this lookup value
                public var enumCode: String? { __data["enumCode"] }
              }
            }

            /// Customer.LoyaltyInformation.ProgramPartners.Link
            ///
            /// Parent Type: `ProgramPartnerLink`
            public struct Link: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProgramPartnerLink }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("rel", String?.self),
                .field("href", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.Link.self
              ] }

              /// rel
              public var rel: String? { __data["rel"] }
              /// href
              public var href: String? { __data["href"] }
            }

            /// Customer.LoyaltyInformation.ProgramPartners.RelationshipList
            ///
            /// Parent Type: `ProgramPartnerRelationshipResponse`
            public struct RelationshipList: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.ProgramPartnerRelationshipResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsProgramPartnerRelationshipList.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.RelationshipList.self
              ] }

              public var asProgramPartnerRelationshipList: AsProgramPartnerRelationshipList? { _asInlineFragment() }

              /// Customer.LoyaltyInformation.ProgramPartners.RelationshipList.AsProgramPartnerRelationshipList
              ///
              /// Parent Type: `ProgramPartnerRelationshipList`
              public struct AsProgramPartnerRelationshipList: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.RelationshipList
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProgramPartnerRelationshipList }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("relationships", [Relationship].self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.RelationshipList.self,
                  IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.RelationshipList.AsProgramPartnerRelationshipList.self
                ] }

                public var relationships: [Relationship] { __data["relationships"] }

                /// Customer.LoyaltyInformation.ProgramPartners.RelationshipList.AsProgramPartnerRelationshipList.Relationship
                ///
                /// Parent Type: `ProgramPartnerRelationship`
                public struct Relationship: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProgramPartnerRelationship }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("relationshipId", String?.self),
                    .field("relationshipType", RelationshipType?.self),
                    .field("relatedEntityId", String?.self),
                    .field("attributes", [Attribute?]?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.RelationshipList.AsProgramPartnerRelationshipList.Relationship.self
                  ] }

                  /// The Relationship Id maintained within marriott landscape
                  public var relationshipId: String? { __data["relationshipId"] }
                  /// The type or the establishment to which the consumer has relation with
                  public var relationshipType: RelationshipType? { __data["relationshipType"] }
                  /// Marriott speciic entity Id for specific relationship type
                  public var relatedEntityId: String? { __data["relatedEntityId"] }
                  /// The attributes and the values
                  public var attributes: [Attribute?]? { __data["attributes"] }

                  /// Customer.LoyaltyInformation.ProgramPartners.RelationshipList.AsProgramPartnerRelationshipList.Relationship.RelationshipType
                  ///
                  /// Parent Type: `ProgramPartnerRelationshipType`
                  public struct RelationshipType: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProgramPartnerRelationshipType }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("code", String?.self),
                      .field("lookup", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.RelationshipList.AsProgramPartnerRelationshipList.Relationship.RelationshipType.self
                    ] }

                    public var code: String? { __data["code"] }
                    public var lookup: String? { __data["lookup"] }
                  }

                  /// Customer.LoyaltyInformation.ProgramPartners.RelationshipList.AsProgramPartnerRelationshipList.Relationship.Attribute
                  ///
                  /// Parent Type: `ProgramPartnerRelationshipAttribute`
                  public struct Attribute: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProgramPartnerRelationshipAttribute }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("key", String?.self),
                      .field("value", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.ProgramPartners.RelationshipList.AsProgramPartnerRelationshipList.Relationship.Attribute.self
                    ] }

                    /// Attribute identifier
                    public var key: String? { __data["key"] }
                    /// The value of the attribute
                    public var value: String? { __data["value"] }
                  }
                }
              }
            }
          }
        }

        /// Customer.Profile
        ///
        /// Parent Type: `CustomerProfile`
        public struct Profile: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerProfile }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("name", Name?.self),
            .field("localizedName", LocalizedName?.self),
            .field("localizedLanguage", LocalizedLanguage?.self),
            .field("birthday", String?.self),
            .field("gender", Gender?.self),
            .field("preferredLanguage", PreferredLanguage?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestProfileQuery.Data.Customer.Profile.self
          ] }

          /// Name
          public var name: Name? { __data["name"] }
          /// Localized name
          public var localizedName: LocalizedName? { __data["localizedName"] }
          /// Local language
          public var localizedLanguage: LocalizedLanguage? { __data["localizedLanguage"] }
          /// Date of birth MM-DD
          public var birthday: String? { __data["birthday"] }
          /// Gender
          public var gender: Gender? { __data["gender"] }
          /// Preferred language
          public var preferredLanguage: PreferredLanguage? { __data["preferredLanguage"] }

          /// Customer.Profile.Name
          ///
          /// Parent Type: `CustomerName`
          public struct Name: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerName }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("fullName", String?.self),
              .field("givenName", String.self),
              .field("surname", String.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.Profile.Name.self
            ] }

            /// givenName + surname of a customer based on locale context
            public var fullName: String? { __data["fullName"] }
            /// Given name or first name
            public var givenName: String { __data["givenName"] }
            /// Surname or last name
            public var surname: String { __data["surname"] }
          }

          /// Customer.Profile.LocalizedName
          ///
          /// Parent Type: `CustomerName`
          public struct LocalizedName: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerName }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("givenName", String.self),
              .field("surname", String.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.Profile.LocalizedName.self
            ] }

            /// Given name or first name
            public var givenName: String { __data["givenName"] }
            /// Surname or last name
            public var surname: String { __data["surname"] }
          }

          /// Customer.Profile.LocalizedLanguage
          ///
          /// Parent Type: `Lookup`
          public struct LocalizedLanguage: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaCodeLookupFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.Profile.LocalizedLanguage.self,
              IOSChinaCodeLookupFragment.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }
            /// The enumeration code for this lookup value
            public var enumCode: String? { __data["enumCode"] }
            /// In-language  label
            public var label: String? { __data["label"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaCodeLookupFragment: IOSChinaCodeLookupFragment { _toFragment() }
            }
          }

          /// Customer.Profile.Gender
          ///
          /// Parent Type: `Lookup`
          public struct Gender: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.Profile.Gender.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
          }

          /// Customer.Profile.PreferredLanguage
          ///
          /// Parent Type: `Lookup`
          public struct PreferredLanguage: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
              .field("description", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.Profile.PreferredLanguage.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }
          }
        }

        /// Customer.FeaturesByGroup
        ///
        /// Parent Type: `CustomerFeatures`
        public struct FeaturesByGroup: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeatures }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("ancillaryFeatures", [AncillaryFeature?]?.self),
            .field("privacyConsentFeatures", [PrivacyConsentFeature?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestProfileQuery.Data.Customer.FeaturesByGroup.self
          ] }

          /// ancillary group features
          public var ancillaryFeatures: [AncillaryFeature?]? { __data["ancillaryFeatures"] }
          /// privacy-consent group features
          public var privacyConsentFeatures: [PrivacyConsentFeature?]? { __data["privacyConsentFeatures"] }

          /// Customer.FeaturesByGroup.AncillaryFeature
          ///
          /// Parent Type: `CustomerFeature`
          public struct AncillaryFeature: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeature }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("feature", Feature?.self),
              .field("value", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.FeaturesByGroup.AncillaryFeature.self
            ] }

            /// feature details
            public var feature: Feature? { __data["feature"] }
            /// value
            public var value: String? { __data["value"] }

            /// Customer.FeaturesByGroup.AncillaryFeature.Feature
            ///
            /// Parent Type: `CustomerFeatureLookup`
            public struct Feature: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeatureLookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.FeaturesByGroup.AncillaryFeature.Feature.self
              ] }

              /// Unique feature identifier code
              public var code: String? { __data["code"] }
            }
          }

          /// Customer.FeaturesByGroup.PrivacyConsentFeature
          ///
          /// Parent Type: `CustomerFeature`
          public struct PrivacyConsentFeature: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeature }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("feature", Feature?.self),
              .field("value", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.FeaturesByGroup.PrivacyConsentFeature.self
            ] }

            /// feature details
            public var feature: Feature? { __data["feature"] }
            /// value
            public var value: String? { __data["value"] }

            /// Customer.FeaturesByGroup.PrivacyConsentFeature.Feature
            ///
            /// Parent Type: `CustomerFeatureLookup`
            public struct Feature: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeatureLookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestProfileQuery.Data.Customer.FeaturesByGroup.PrivacyConsentFeature.Feature.self
              ] }

              /// Unique feature identifier code
              public var code: String? { __data["code"] }
            }
          }
        }

        /// Customer.ContactInformation
        ///
        /// Parent Type: `CustomerContactInformation`
        public struct ContactInformation: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerContactInformation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaUserContactInformationFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestProfileQuery.Data.Customer.ContactInformation.self,
            IOSChinaUserContactInformationFragment.self
          ] }

          /// Phone numbers
          public var phones: [Phone?]? { __data["phones"] }
          /// Email addresses
          public var emails: [Email?]? { __data["emails"] }
          /// Physical addresses
          public var addresses: [Address?]? { __data["addresses"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaUserContactInformationFragment: IOSChinaUserContactInformationFragment { _toFragment() }
          }

          public typealias Phone = IOSChinaUserContactInformationFragment.Phone

          public typealias Email = IOSChinaUserContactInformationFragment.Email

          public typealias Address = IOSChinaUserContactInformationFragment.Address
        }

        /// Customer.CommunicationOption
        ///
        /// Parent Type: `CustomerCommunicationOption`
        public struct CommunicationOption: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerCommunicationOption }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("type", Type_SelectionSet?.self),
            .field("subscribed", Bool?.self),
            .field("method", Method?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestProfileQuery.Data.Customer.CommunicationOption.self
          ] }

          public var type: Type_SelectionSet? { __data["type"] }
          public var subscribed: Bool? { __data["subscribed"] }
          public var method: Method? { __data["method"] }

          /// Customer.CommunicationOption.Type_SelectionSet
          ///
          /// Parent Type: `Lookup`
          public struct Type_SelectionSet: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.CommunicationOption.Type_SelectionSet.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
          }

          /// Customer.CommunicationOption.Method
          ///
          /// Parent Type: `Lookup`
          public struct Method: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestProfileQuery.Data.Customer.CommunicationOption.Method.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
          }
        }

        /// Customer.Subscription
        ///
        /// Parent Type: `CustomerSubscription`
        public struct Subscription: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerSubscription }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("subscribed", Bool?.self),
            .field("guestServiceDeviceId", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestProfileQuery.Data.Customer.Subscription.self
          ] }

          public var subscribed: Bool? { __data["subscribed"] }
          public var guestServiceDeviceId: String? { __data["guestServiceDeviceId"] }
        }
      }
    }
  }

}
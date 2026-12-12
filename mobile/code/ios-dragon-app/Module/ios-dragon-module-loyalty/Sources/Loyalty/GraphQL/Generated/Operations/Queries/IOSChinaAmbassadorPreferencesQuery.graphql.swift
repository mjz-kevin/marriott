// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaAmbassadorPreferencesQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaAmbassadorPreferencesQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaAmbassadorPreferencesQuery($customerId: ID!) { customer(id: $customerId) { __typename id featuresByGroup { __typename ambassadorPreferences { __typename bestContactTimes { __typename contactTimes { __typename code value } } contactMethod { __typename code value } favoriteBusinessBrands { __typename businessBrands { __typename code value } } favoriteLeisureBrands { __typename leisureBrands { __typename code value } } } experience { __typename liveEvents { __typename sports { __typename value code } music { __typename value code } otherEvents { __typename value code } } } personalInfo { __typename children { __typename value { __typename age name } } preferredName { __typename value } partner { __typename value } pets { __typename value { __typename petName petType { __typename code value } travelsWithPet { __typename code value } } } industryOccupation { __typename code value } } } } }"#
      ))

    public var customerId: ID

    public init(customerId: ID) {
      self.customerId = customerId
    }

    @_spi(Unsafe) public var __variables: Variables? { ["customerId": customerId] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaAmbassadorPreferencesQuery.Data.self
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
          .field("id", LoyaltyUXLGraph.ID?.self),
          .field("featuresByGroup", FeaturesByGroup?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaAmbassadorPreferencesQuery.Data.Customer.self
        ] }

        /// Alternate customer id
        public var id: LoyaltyUXLGraph.ID? { __data["id"] }
        /// a comma-delimited list of groups. If one or more group(s) are present, only the attributes in these groups will be returned. If there is only one group, and defined incorrectly, an error response will be returned. If a group(s) is not defined correctly, and there is no individual attribute defined, 207 will be returned.
        public var featuresByGroup: FeaturesByGroup? { __data["featuresByGroup"] }

        /// Customer.FeaturesByGroup
        ///
        /// Parent Type: `CustomerFeatures`
        public struct FeaturesByGroup: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeatures }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("ambassadorPreferences", AmbassadorPreferences?.self),
            .field("experience", Experience?.self),
            .field("personalInfo", PersonalInfo?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.self
          ] }

          /// ambassador preferences group features
          public var ambassadorPreferences: AmbassadorPreferences? { __data["ambassadorPreferences"] }
          /// experience preferences group features
          public var experience: Experience? { __data["experience"] }
          /// personalInfo preferences group features
          public var personalInfo: PersonalInfo? { __data["personalInfo"] }

          /// Customer.FeaturesByGroup.AmbassadorPreferences
          ///
          /// Parent Type: `CustomerPreferenceAmbassador`
          public struct AmbassadorPreferences: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceAmbassador }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("bestContactTimes", BestContactTimes?.self),
              .field("contactMethod", ContactMethod?.self),
              .field("favoriteBusinessBrands", FavoriteBusinessBrands?.self),
              .field("favoriteLeisureBrands", FavoriteLeisureBrands?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.AmbassadorPreferences.self
            ] }

            public var bestContactTimes: BestContactTimes? { __data["bestContactTimes"] }
            public var contactMethod: ContactMethod? { __data["contactMethod"] }
            public var favoriteBusinessBrands: FavoriteBusinessBrands? { __data["favoriteBusinessBrands"] }
            public var favoriteLeisureBrands: FavoriteLeisureBrands? { __data["favoriteLeisureBrands"] }

            /// Customer.FeaturesByGroup.AmbassadorPreferences.BestContactTimes
            ///
            /// Parent Type: `CustomerPreferenceAmbassadorContactTime`
            public struct BestContactTimes: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceAmbassadorContactTime }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("contactTimes", [ContactTime?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.AmbassadorPreferences.BestContactTimes.self
              ] }

              /// value
              public var contactTimes: [ContactTime?]? { __data["contactTimes"] }

              /// Customer.FeaturesByGroup.AmbassadorPreferences.BestContactTimes.ContactTime
              ///
              /// Parent Type: `ContactTimePreferences`
              public struct ContactTime: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ContactTimePreferences }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("code", String?.self),
                  .field("value", GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceAmbassadorContactTimeOptions>?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.AmbassadorPreferences.BestContactTimes.ContactTime.self
                ] }

                /// code
                public var code: String? { __data["code"] }
                /// value
                public var value: GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceAmbassadorContactTimeOptions>? { __data["value"] }
              }
            }

            /// Customer.FeaturesByGroup.AmbassadorPreferences.ContactMethod
            ///
            /// Parent Type: `CustomerPreferenceAmbassadorContactMethod`
            public struct ContactMethod: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceAmbassadorContactMethod }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String?.self),
                .field("value", GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceAmbassadorContactMethodOptions>?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.AmbassadorPreferences.ContactMethod.self
              ] }

              /// code
              public var code: String? { __data["code"] }
              /// value
              public var value: GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceAmbassadorContactMethodOptions>? { __data["value"] }
            }

            /// Customer.FeaturesByGroup.AmbassadorPreferences.FavoriteBusinessBrands
            ///
            /// Parent Type: `CustomerPreferenceAmbassadorFavoriteBusinessBrands`
            public struct FavoriteBusinessBrands: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceAmbassadorFavoriteBusinessBrands }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("businessBrands", [BusinessBrand?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.AmbassadorPreferences.FavoriteBusinessBrands.self
              ] }

              /// value
              public var businessBrands: [BusinessBrand?]? { __data["businessBrands"] }

              /// Customer.FeaturesByGroup.AmbassadorPreferences.FavoriteBusinessBrands.BusinessBrand
              ///
              /// Parent Type: `FavoriteBrandPreferences`
              public struct BusinessBrand: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.FavoriteBrandPreferences }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("code", GraphQLEnum<LoyaltyUXLGraph.BrandCodes>?.self),
                  .field("value", GraphQLEnum<LoyaltyUXLGraph.Brands>?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.AmbassadorPreferences.FavoriteBusinessBrands.BusinessBrand.self
                ] }

                /// code
                public var code: GraphQLEnum<LoyaltyUXLGraph.BrandCodes>? { __data["code"] }
                /// value
                public var value: GraphQLEnum<LoyaltyUXLGraph.Brands>? { __data["value"] }
              }
            }

            /// Customer.FeaturesByGroup.AmbassadorPreferences.FavoriteLeisureBrands
            ///
            /// Parent Type: `CustomerPreferenceAmbassadorFavoriteLeisureBrands`
            public struct FavoriteLeisureBrands: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceAmbassadorFavoriteLeisureBrands }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("leisureBrands", [LeisureBrand?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.AmbassadorPreferences.FavoriteLeisureBrands.self
              ] }

              /// value
              public var leisureBrands: [LeisureBrand?]? { __data["leisureBrands"] }

              /// Customer.FeaturesByGroup.AmbassadorPreferences.FavoriteLeisureBrands.LeisureBrand
              ///
              /// Parent Type: `FavoriteBrandPreferences`
              public struct LeisureBrand: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.FavoriteBrandPreferences }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("code", GraphQLEnum<LoyaltyUXLGraph.BrandCodes>?.self),
                  .field("value", GraphQLEnum<LoyaltyUXLGraph.Brands>?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.AmbassadorPreferences.FavoriteLeisureBrands.LeisureBrand.self
                ] }

                /// code
                public var code: GraphQLEnum<LoyaltyUXLGraph.BrandCodes>? { __data["code"] }
                /// value
                public var value: GraphQLEnum<LoyaltyUXLGraph.Brands>? { __data["value"] }
              }
            }
          }

          /// Customer.FeaturesByGroup.Experience
          ///
          /// Parent Type: `CustomerPreferenceExperience`
          public struct Experience: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceExperience }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("liveEvents", LiveEvents?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.Experience.self
            ] }

            /// value
            public var liveEvents: LiveEvents? { __data["liveEvents"] }

            /// Customer.FeaturesByGroup.Experience.LiveEvents
            ///
            /// Parent Type: `CustomerPreferenceExperienceLiveEvents`
            public struct LiveEvents: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceExperienceLiveEvents }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("sports", [Sport?]?.self),
                .field("music", [Music?]?.self),
                .field("otherEvents", [OtherEvent?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.Experience.LiveEvents.self
              ] }

              /// Experience Sports Preferences for customer
              public var sports: [Sport?]? { __data["sports"] }
              /// Experience Music Preferences for customer
              public var music: [Music?]? { __data["music"] }
              /// Experience Other Events Preferences for customer
              public var otherEvents: [OtherEvent?]? { __data["otherEvents"] }

              /// Customer.FeaturesByGroup.Experience.LiveEvents.Sport
              ///
              /// Parent Type: `CustomerPreferenceExperienceSports`
              public struct Sport: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceExperienceSports }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("value", GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceExperienceSportsOptions>?.self),
                  .field("code", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.Experience.LiveEvents.Sport.self
                ] }

                /// value
                public var value: GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceExperienceSportsOptions>? { __data["value"] }
                /// code
                public var code: String? { __data["code"] }
              }

              /// Customer.FeaturesByGroup.Experience.LiveEvents.Music
              ///
              /// Parent Type: `CustomerPreferenceExperienceMusic`
              public struct Music: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceExperienceMusic }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("value", GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceExperienceMusicOptions>?.self),
                  .field("code", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.Experience.LiveEvents.Music.self
                ] }

                /// value
                public var value: GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceExperienceMusicOptions>? { __data["value"] }
                /// code
                public var code: String? { __data["code"] }
              }

              /// Customer.FeaturesByGroup.Experience.LiveEvents.OtherEvent
              ///
              /// Parent Type: `CustomerPreferenceExperienceOtherEvents`
              public struct OtherEvent: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceExperienceOtherEvents }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("value", GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceExperienceOtherEventsOptions>?.self),
                  .field("code", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.Experience.LiveEvents.OtherEvent.self
                ] }

                /// value
                public var value: GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceExperienceOtherEventsOptions>? { __data["value"] }
                /// code
                public var code: String? { __data["code"] }
              }
            }
          }

          /// Customer.FeaturesByGroup.PersonalInfo
          ///
          /// Parent Type: `CustomerPreferencePersonalInfo`
          public struct PersonalInfo: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferencePersonalInfo }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("children", Children?.self),
              .field("preferredName", PreferredName?.self),
              .field("partner", Partner?.self),
              .field("pets", Pets?.self),
              .field("industryOccupation", IndustryOccupation?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.PersonalInfo.self
            ] }

            /// Children info for customer
            public var children: Children? { __data["children"] }
            /// preferred name info for customer
            public var preferredName: PreferredName? { __data["preferredName"] }
            /// partner info for customer
            public var partner: Partner? { __data["partner"] }
            /// pets info for customer
            public var pets: Pets? { __data["pets"] }
            /// industry occupation info for customer
            public var industryOccupation: IndustryOccupation? { __data["industryOccupation"] }

            /// Customer.FeaturesByGroup.PersonalInfo.Children
            ///
            /// Parent Type: `CustomerPreferencePersonalInfoChildren`
            public struct Children: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferencePersonalInfoChildren }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("value", [Value?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.PersonalInfo.Children.self
              ] }

              /// value
              public var value: [Value?]? { __data["value"] }

              /// Customer.FeaturesByGroup.PersonalInfo.Children.Value
              ///
              /// Parent Type: `PersonalInfoFeatureChildrenDetail`
              public struct Value: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PersonalInfoFeatureChildrenDetail }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("age", Int?.self),
                  .field("name", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.PersonalInfo.Children.Value.self
                ] }

                /// age
                public var age: Int? { __data["age"] }
                /// name
                public var name: String? { __data["name"] }
              }
            }

            /// Customer.FeaturesByGroup.PersonalInfo.PreferredName
            ///
            /// Parent Type: `CustomerPreferencePersonalInfoPreferredName`
            public struct PreferredName: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferencePersonalInfoPreferredName }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("value", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.PersonalInfo.PreferredName.self
              ] }

              /// value
              public var value: String? { __data["value"] }
            }

            /// Customer.FeaturesByGroup.PersonalInfo.Partner
            ///
            /// Parent Type: `CustomerPreferencePersonalInfoPartner`
            public struct Partner: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferencePersonalInfoPartner }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("value", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.PersonalInfo.Partner.self
              ] }

              /// value
              public var value: String? { __data["value"] }
            }

            /// Customer.FeaturesByGroup.PersonalInfo.Pets
            ///
            /// Parent Type: `CustomerPreferencePersonalInfoPets`
            public struct Pets: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferencePersonalInfoPets }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("value", [Value?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.PersonalInfo.Pets.self
              ] }

              /// value
              public var value: [Value?]? { __data["value"] }

              /// Customer.FeaturesByGroup.PersonalInfo.Pets.Value
              ///
              /// Parent Type: `CustomerPreferencePersonalInfoPetDetail`
              public struct Value: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferencePersonalInfoPetDetail }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("petName", String?.self),
                  .field("petType", PetType?.self),
                  .field("travelsWithPet", TravelsWithPet?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.PersonalInfo.Pets.Value.self
                ] }

                public var petName: String? { __data["petName"] }
                public var petType: PetType? { __data["petType"] }
                public var travelsWithPet: TravelsWithPet? { __data["travelsWithPet"] }

                /// Customer.FeaturesByGroup.PersonalInfo.Pets.Value.PetType
                ///
                /// Parent Type: `CustomerPreferencePersonalInfoPetType`
                public struct PetType: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferencePersonalInfoPetType }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("code", String?.self),
                    .field("value", GraphQLEnum<LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetTypeOptions>?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.PersonalInfo.Pets.Value.PetType.self
                  ] }

                  public var code: String? { __data["code"] }
                  public var value: GraphQLEnum<LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetTypeOptions>? { __data["value"] }
                }

                /// Customer.FeaturesByGroup.PersonalInfo.Pets.Value.TravelsWithPet
                ///
                /// Parent Type: `CustomerPreferencePersonalInfoTravelsWithPet`
                public struct TravelsWithPet: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferencePersonalInfoTravelsWithPet }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("code", String?.self),
                    .field("value", GraphQLEnum<LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetTravelOptions>?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.PersonalInfo.Pets.Value.TravelsWithPet.self
                  ] }

                  public var code: String? { __data["code"] }
                  public var value: GraphQLEnum<LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetTravelOptions>? { __data["value"] }
                }
              }
            }

            /// Customer.FeaturesByGroup.PersonalInfo.IndustryOccupation
            ///
            /// Parent Type: `CustomerPreferencePersonalInfoIndustryOccupationDetail`
            public struct IndustryOccupation: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferencePersonalInfoIndustryOccupationDetail }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String?.self),
                .field("value", GraphQLEnum<LoyaltyUXLGraph.CustomerPreferencePersonalInfoIndustryOccupationOptions>?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaAmbassadorPreferencesQuery.Data.Customer.FeaturesByGroup.PersonalInfo.IndustryOccupation.self
              ] }

              /// code
              public var code: String? { __data["code"] }
              /// value
              public var value: GraphQLEnum<LoyaltyUXLGraph.CustomerPreferencePersonalInfoIndustryOccupationOptions>? { __data["value"] }
            }
          }
        }
      }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaGuestCommunicationPreferencesQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGuestCommunicationPreferencesQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGuestCommunicationPreferencesQuery($customerId: ID!) { customer(id: $customerId) { __typename id revisionToken profile { __typename preferredLanguage { __typename code label } } communicationOptions { __typename type { __typename label code } subscribed method { __typename label code } } subscriptions { __typename subscribed guestServiceDeviceId } featuresByGroup { __typename preferencesFeatures { __typename value feature { __typename code enumCode } } privacyConsentFeatures { __typename feature { __typename code } value } } } }"#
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
        IOSChinaGuestCommunicationPreferencesQuery.Data.self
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
          .field("revisionToken", String?.self),
          .field("profile", Profile?.self),
          .field("communicationOptions", [CommunicationOption?]?.self),
          .field("subscriptions", [Subscription?]?.self),
          .field("featuresByGroup", FeaturesByGroup?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.self
        ] }

        /// Alternate customer id
        public var id: LoyaltyUXLGraph.ID? { __data["id"] }
        /// Customer revisionToken for update flows. Currently this is the ETag that is returned by API and is changed with every update of the customer object.
        public var revisionToken: String? { __data["revisionToken"] }
        /// Profile attributes
        public var profile: Profile? { __data["profile"] }
        /// Communication options
        public var communicationOptions: [CommunicationOption?]? { __data["communicationOptions"] }
        /// Subscriptions
        public var subscriptions: [Subscription?]? { __data["subscriptions"] }
        /// a comma-delimited list of groups. If one or more group(s) are present, only the attributes in these groups will be returned. If there is only one group, and defined incorrectly, an error response will be returned. If a group(s) is not defined correctly, and there is no individual attribute defined, 207 will be returned.
        public var featuresByGroup: FeaturesByGroup? { __data["featuresByGroup"] }

        /// Customer.Profile
        ///
        /// Parent Type: `CustomerProfile`
        public struct Profile: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerProfile }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("preferredLanguage", PreferredLanguage?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.Profile.self
          ] }

          /// Preferred language
          public var preferredLanguage: PreferredLanguage? { __data["preferredLanguage"] }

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
              .field("label", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.Profile.PreferredLanguage.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language  label
            public var label: String? { __data["label"] }
          }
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
            IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.CommunicationOption.self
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
              .field("label", String?.self),
              .field("code", String.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.CommunicationOption.Type_SelectionSet.self
            ] }

            /// In-language  label
            public var label: String? { __data["label"] }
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
              .field("label", String?.self),
              .field("code", String.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.CommunicationOption.Method.self
            ] }

            /// In-language  label
            public var label: String? { __data["label"] }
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
            IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.Subscription.self
          ] }

          public var subscribed: Bool? { __data["subscribed"] }
          public var guestServiceDeviceId: String? { __data["guestServiceDeviceId"] }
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
            .field("preferencesFeatures", [PreferencesFeature?]?.self),
            .field("privacyConsentFeatures", [PrivacyConsentFeature?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.FeaturesByGroup.self
          ] }

          /// preferences group features
          public var preferencesFeatures: [PreferencesFeature?]? { __data["preferencesFeatures"] }
          /// privacy-consent group features
          public var privacyConsentFeatures: [PrivacyConsentFeature?]? { __data["privacyConsentFeatures"] }

          /// Customer.FeaturesByGroup.PreferencesFeature
          ///
          /// Parent Type: `CustomerFeature`
          public struct PreferencesFeature: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeature }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("value", String?.self),
              .field("feature", Feature?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.FeaturesByGroup.PreferencesFeature.self
            ] }

            /// value
            public var value: String? { __data["value"] }
            /// feature details
            public var feature: Feature? { __data["feature"] }

            /// Customer.FeaturesByGroup.PreferencesFeature.Feature
            ///
            /// Parent Type: `CustomerFeatureLookup`
            public struct Feature: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeatureLookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String?.self),
                .field("enumCode", GraphQLEnum<LoyaltyUXLGraph.ConsumerFeatureTypes>?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.FeaturesByGroup.PreferencesFeature.Feature.self
              ] }

              /// Unique feature identifier code
              public var code: String? { __data["code"] }
              /// The enum which is tied to the feature code
              public var enumCode: GraphQLEnum<LoyaltyUXLGraph.ConsumerFeatureTypes>? { __data["enumCode"] }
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
              IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.FeaturesByGroup.PrivacyConsentFeature.self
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
                IOSChinaGuestCommunicationPreferencesQuery.Data.Customer.FeaturesByGroup.PrivacyConsentFeature.Feature.self
              ] }

              /// Unique feature identifier code
              public var code: String? { __data["code"] }
            }
          }
        }
      }
    }
  }

}
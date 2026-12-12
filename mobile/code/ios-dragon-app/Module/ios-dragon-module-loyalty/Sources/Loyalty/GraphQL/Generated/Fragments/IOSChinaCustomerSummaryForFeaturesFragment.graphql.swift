// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaCustomerSummaryForFeaturesFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCustomerSummaryForFeaturesFragment on Customer { __typename id featuresByGroup { __typename ancillaryFeatures { __typename feature { __typename description code enumCode } value } preferencesFeatures { __typename feature { __typename description code enumCode } value } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Customer }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", LoyaltyUXLGraph.ID?.self),
      .field("featuresByGroup", FeaturesByGroup?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCustomerSummaryForFeaturesFragment.self
    ] }

    /// Alternate customer id
    public var id: LoyaltyUXLGraph.ID? { __data["id"] }
    /// a comma-delimited list of groups. If one or more group(s) are present, only the attributes in these groups will be returned. If there is only one group, and defined incorrectly, an error response will be returned. If a group(s) is not defined correctly, and there is no individual attribute defined, 207 will be returned.
    public var featuresByGroup: FeaturesByGroup? { __data["featuresByGroup"] }

    /// FeaturesByGroup
    ///
    /// Parent Type: `CustomerFeatures`
    public struct FeaturesByGroup: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeatures }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("ancillaryFeatures", [AncillaryFeature?]?.self),
        .field("preferencesFeatures", [PreferencesFeature?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCustomerSummaryForFeaturesFragment.FeaturesByGroup.self
      ] }

      /// ancillary group features
      public var ancillaryFeatures: [AncillaryFeature?]? { __data["ancillaryFeatures"] }
      /// preferences group features
      public var preferencesFeatures: [PreferencesFeature?]? { __data["preferencesFeatures"] }

      /// FeaturesByGroup.AncillaryFeature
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
          IOSChinaCustomerSummaryForFeaturesFragment.FeaturesByGroup.AncillaryFeature.self
        ] }

        /// feature details
        public var feature: Feature? { __data["feature"] }
        /// value
        public var value: String? { __data["value"] }

        /// FeaturesByGroup.AncillaryFeature.Feature
        ///
        /// Parent Type: `CustomerFeatureLookup`
        public struct Feature: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeatureLookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("description", String?.self),
            .field("code", String?.self),
            .field("enumCode", GraphQLEnum<LoyaltyUXLGraph.ConsumerFeatureTypes>?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCustomerSummaryForFeaturesFragment.FeaturesByGroup.AncillaryFeature.Feature.self
          ] }

          /// Feature description
          public var description: String? { __data["description"] }
          /// Unique feature identifier code
          public var code: String? { __data["code"] }
          /// The enum which is tied to the feature code
          public var enumCode: GraphQLEnum<LoyaltyUXLGraph.ConsumerFeatureTypes>? { __data["enumCode"] }
        }
      }

      /// FeaturesByGroup.PreferencesFeature
      ///
      /// Parent Type: `CustomerFeature`
      public struct PreferencesFeature: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeature }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("feature", Feature?.self),
          .field("value", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCustomerSummaryForFeaturesFragment.FeaturesByGroup.PreferencesFeature.self
        ] }

        /// feature details
        public var feature: Feature? { __data["feature"] }
        /// value
        public var value: String? { __data["value"] }

        /// FeaturesByGroup.PreferencesFeature.Feature
        ///
        /// Parent Type: `CustomerFeatureLookup`
        public struct Feature: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeatureLookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("description", String?.self),
            .field("code", String?.self),
            .field("enumCode", GraphQLEnum<LoyaltyUXLGraph.ConsumerFeatureTypes>?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCustomerSummaryForFeaturesFragment.FeaturesByGroup.PreferencesFeature.Feature.self
          ] }

          /// Feature description
          public var description: String? { __data["description"] }
          /// Unique feature identifier code
          public var code: String? { __data["code"] }
          /// The enum which is tied to the feature code
          public var enumCode: GraphQLEnum<LoyaltyUXLGraph.ConsumerFeatureTypes>? { __data["enumCode"] }
        }
      }
    }
  }

}
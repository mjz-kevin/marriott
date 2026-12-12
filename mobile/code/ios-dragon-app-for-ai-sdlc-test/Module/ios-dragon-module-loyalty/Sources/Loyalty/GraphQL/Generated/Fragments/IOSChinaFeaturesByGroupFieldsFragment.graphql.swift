// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaFeaturesByGroupFieldsFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaFeaturesByGroupFieldsFragment on CustomerFeatures { __typename ancillaryFeatures { __typename ...iOSChinaCustomerFeatureDetailsFragment } privacyConsentFeatures { __typename ...iOSChinaCustomerFeatureDetailsFragment } preferencesFeatures { __typename ...iOSChinaCustomerFeatureDetailsFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeatures }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("ancillaryFeatures", [AncillaryFeature?]?.self),
      .field("privacyConsentFeatures", [PrivacyConsentFeature?]?.self),
      .field("preferencesFeatures", [PreferencesFeature?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaFeaturesByGroupFieldsFragment.self
    ] }

    /// ancillary group features
    public var ancillaryFeatures: [AncillaryFeature?]? { __data["ancillaryFeatures"] }
    /// privacy-consent group features
    public var privacyConsentFeatures: [PrivacyConsentFeature?]? { __data["privacyConsentFeatures"] }
    /// preferences group features
    public var preferencesFeatures: [PreferencesFeature?]? { __data["preferencesFeatures"] }

    /// AncillaryFeature
    ///
    /// Parent Type: `CustomerFeature`
    public struct AncillaryFeature: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeature }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCustomerFeatureDetailsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaFeaturesByGroupFieldsFragment.AncillaryFeature.self,
        IOSChinaCustomerFeatureDetailsFragment.self
      ] }

      /// feature details
      public var feature: Feature? { __data["feature"] }
      /// value
      public var value: String? { __data["value"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCustomerFeatureDetailsFragment: IOSChinaCustomerFeatureDetailsFragment { _toFragment() }
      }

      public typealias Feature = IOSChinaCustomerFeatureDetailsFragment.Feature
    }

    /// PrivacyConsentFeature
    ///
    /// Parent Type: `CustomerFeature`
    public struct PrivacyConsentFeature: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeature }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCustomerFeatureDetailsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaFeaturesByGroupFieldsFragment.PrivacyConsentFeature.self,
        IOSChinaCustomerFeatureDetailsFragment.self
      ] }

      /// feature details
      public var feature: Feature? { __data["feature"] }
      /// value
      public var value: String? { __data["value"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCustomerFeatureDetailsFragment: IOSChinaCustomerFeatureDetailsFragment { _toFragment() }
      }

      public typealias Feature = IOSChinaCustomerFeatureDetailsFragment.Feature
    }

    /// PreferencesFeature
    ///
    /// Parent Type: `CustomerFeature`
    public struct PreferencesFeature: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeature }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCustomerFeatureDetailsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaFeaturesByGroupFieldsFragment.PreferencesFeature.self,
        IOSChinaCustomerFeatureDetailsFragment.self
      ] }

      /// feature details
      public var feature: Feature? { __data["feature"] }
      /// value
      public var value: String? { __data["value"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCustomerFeatureDetailsFragment: IOSChinaCustomerFeatureDetailsFragment { _toFragment() }
      }

      public typealias Feature = IOSChinaCustomerFeatureDetailsFragment.Feature
    }
  }

}
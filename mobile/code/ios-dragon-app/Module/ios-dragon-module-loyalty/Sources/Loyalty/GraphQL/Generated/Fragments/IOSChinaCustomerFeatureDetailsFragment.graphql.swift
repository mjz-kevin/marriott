// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaCustomerFeatureDetailsFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCustomerFeatureDetailsFragment on CustomerFeature { __typename feature { __typename code enumCode description } value }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerFeature }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("feature", Feature?.self),
      .field("value", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCustomerFeatureDetailsFragment.self
    ] }

    /// feature details
    public var feature: Feature? { __data["feature"] }
    /// value
    public var value: String? { __data["value"] }

    /// Feature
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
        .field("description", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCustomerFeatureDetailsFragment.Feature.self
      ] }

      /// Unique feature identifier code
      public var code: String? { __data["code"] }
      /// The enum which is tied to the feature code
      public var enumCode: GraphQLEnum<LoyaltyUXLGraph.ConsumerFeatureTypes>? { __data["enumCode"] }
      /// Feature description
      public var description: String? { __data["description"] }
    }
  }

}
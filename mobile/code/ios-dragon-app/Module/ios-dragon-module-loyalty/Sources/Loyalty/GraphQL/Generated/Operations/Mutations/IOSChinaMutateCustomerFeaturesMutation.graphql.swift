// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMutateCustomerFeaturesMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutateCustomerFeaturesMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutateCustomerFeaturesMutation($input: AddCustomerFeaturesInput!) { addCustomerFeatures(input: $input) { __typename customer { __typename ...iOSChinaCustomerSummaryForFeaturesFragment } status { __typename ...iOSChinaStatusFragment } } }"#,
        fragments: [IOSChinaCustomerSummaryForFeaturesFragment.self, IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: AddCustomerFeaturesInput

    public init(input: AddCustomerFeaturesInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("addCustomerFeatures", AddCustomerFeatures?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutateCustomerFeaturesMutation.Data.self
      ] }

      /// Save a consumer's features data, based on the values available at GET /lookups/consumer-feature-types lookup.
      public var addCustomerFeatures: AddCustomerFeatures? { __data["addCustomerFeatures"] }

      /// AddCustomerFeatures
      ///
      /// Parent Type: `AddCustomerFeaturesResponse`
      public struct AddCustomerFeatures: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.AddCustomerFeaturesResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("customer", Customer?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutateCustomerFeaturesMutation.Data.AddCustomerFeatures.self
        ] }

        /// customer object pulling all relevant customer-specific data together , we can check here feature data which is added
        public var customer: Customer? { __data["customer"] }
        /// custom status - success or error
        public var status: [Status?]? { __data["status"] }

        /// AddCustomerFeatures.Customer
        ///
        /// Parent Type: `Customer`
        public struct Customer: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Customer }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaCustomerSummaryForFeaturesFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateCustomerFeaturesMutation.Data.AddCustomerFeatures.Customer.self,
            IOSChinaCustomerSummaryForFeaturesFragment.self
          ] }

          /// Alternate customer id
          public var id: LoyaltyUXLGraph.ID? { __data["id"] }
          /// a comma-delimited list of groups. If one or more group(s) are present, only the attributes in these groups will be returned. If there is only one group, and defined incorrectly, an error response will be returned. If a group(s) is not defined correctly, and there is no individual attribute defined, 207 will be returned.
          public var featuresByGroup: FeaturesByGroup? { __data["featuresByGroup"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaCustomerSummaryForFeaturesFragment: IOSChinaCustomerSummaryForFeaturesFragment { _toFragment() }
          }

          public typealias FeaturesByGroup = IOSChinaCustomerSummaryForFeaturesFragment.FeaturesByGroup
        }

        /// AddCustomerFeatures.Status
        ///
        /// Parent Type: `AddCustomerFeaturesResponseStatus`
        public struct Status: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.AddCustomerFeaturesResponseStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateCustomerFeaturesMutation.Data.AddCustomerFeatures.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          /// AddCustomerFeatures.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateCustomerFeaturesMutation.Data.AddCustomerFeatures.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateCustomerFeaturesMutation.Data.AddCustomerFeatures.Status.self,
              IOSChinaMutateCustomerFeaturesMutation.Data.AddCustomerFeatures.Status.AsResponseStatus.self,
              IOSChinaStatusFragment.self
            ] }

            /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
            public var code: String { __data["code"] }
            /// httpStatus code like 422
            public var httpStatus: Int? { __data["httpStatus"] }
            /// Response message from API response
            public var messages: [Message] { __data["messages"] }
            /// Errors from MGP domain services
            public var errors: [Error_SelectionSet]? { __data["errors"] }
            /// DTT warnings
            public var warnings: [Warning]? { __data["warnings"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaStatusFragment: IOSChinaStatusFragment { _toFragment() }
            }

            public typealias Message = IOSChinaStatusFragment.Message

            public typealias Error_SelectionSet = IOSChinaStatusFragment.Error_SelectionSet

            public typealias Warning = IOSChinaStatusFragment.Warning
          }
        }
      }
    }
  }

}
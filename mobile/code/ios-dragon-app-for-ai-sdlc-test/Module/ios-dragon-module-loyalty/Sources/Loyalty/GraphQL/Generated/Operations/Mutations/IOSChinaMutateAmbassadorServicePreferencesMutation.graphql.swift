// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMutateAmbassadorServicePreferencesMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutateAmbassadorServicePreferencesMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutateAmbassadorServicePreferencesMutation($input: SaveCustomerPreferenceAmbassadorInput!) { saveAmbassadorPreferences(input: $input) { __typename status { __typename ...iOSChinaLoyaltyResponseStatusFragment } } }"#,
        fragments: [IOSChinaLoyaltyResponseStatusFragment.self]
      ))

    public var input: SaveCustomerPreferenceAmbassadorInput

    public init(input: SaveCustomerPreferenceAmbassadorInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("saveAmbassadorPreferences", SaveAmbassadorPreferences?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutateAmbassadorServicePreferencesMutation.Data.self
      ] }

      /// Save Ambassador Elite Preference
      public var saveAmbassadorPreferences: SaveAmbassadorPreferences? { __data["saveAmbassadorPreferences"] }

      /// SaveAmbassadorPreferences
      ///
      /// Parent Type: `SaveAmbassadorPreferencesResponse`
      public struct SaveAmbassadorPreferences: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.SaveAmbassadorPreferencesResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutateAmbassadorServicePreferencesMutation.Data.SaveAmbassadorPreferences.self
        ] }

        /// custom status - success or error
        public var status: [Status?]? { __data["status"] }

        /// SaveAmbassadorPreferences.Status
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
            IOSChinaMutateAmbassadorServicePreferencesMutation.Data.SaveAmbassadorPreferences.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          /// SaveAmbassadorPreferences.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateAmbassadorServicePreferencesMutation.Data.SaveAmbassadorPreferences.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaLoyaltyResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateAmbassadorServicePreferencesMutation.Data.SaveAmbassadorPreferences.Status.self,
              IOSChinaMutateAmbassadorServicePreferencesMutation.Data.SaveAmbassadorPreferences.Status.AsResponseStatus.self,
              IOSChinaLoyaltyResponseStatusFragment.self
            ] }

            /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
            public var code: String { __data["code"] }
            /// httpStatus code like 422
            public var httpStatus: Int? { __data["httpStatus"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaLoyaltyResponseStatusFragment: IOSChinaLoyaltyResponseStatusFragment { _toFragment() }
            }
          }
        }
      }
    }
  }

}
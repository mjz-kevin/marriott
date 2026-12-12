// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMutateAmbassadorPersonalInfoPreferencesMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutateAmbassadorPersonalInfoPreferencesMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutateAmbassadorPersonalInfoPreferencesMutation($input: SaveCustomerPreferencePersonalInfoInput!) { saveCustomerPersonalInfoPreferences(input: $input) { __typename status { __typename ...iOSChinaLoyaltyResponseStatusFragment } } }"#,
        fragments: [IOSChinaLoyaltyResponseStatusFragment.self]
      ))

    public var input: SaveCustomerPreferencePersonalInfoInput

    public init(input: SaveCustomerPreferencePersonalInfoInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("saveCustomerPersonalInfoPreferences", SaveCustomerPersonalInfoPreferences?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutateAmbassadorPersonalInfoPreferencesMutation.Data.self
      ] }

      /// Save Customer personal info preferences like prefered name, partner, pets, occupation, children
      public var saveCustomerPersonalInfoPreferences: SaveCustomerPersonalInfoPreferences? { __data["saveCustomerPersonalInfoPreferences"] }

      /// SaveCustomerPersonalInfoPreferences
      ///
      /// Parent Type: `SaveCustomerPersonalInfoPreferencesResponse`
      public struct SaveCustomerPersonalInfoPreferences: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.SaveCustomerPersonalInfoPreferencesResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutateAmbassadorPersonalInfoPreferencesMutation.Data.SaveCustomerPersonalInfoPreferences.self
        ] }

        /// custom status - success or error
        public var status: [Status?]? { __data["status"] }

        /// SaveCustomerPersonalInfoPreferences.Status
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
            IOSChinaMutateAmbassadorPersonalInfoPreferencesMutation.Data.SaveCustomerPersonalInfoPreferences.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          /// SaveCustomerPersonalInfoPreferences.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateAmbassadorPersonalInfoPreferencesMutation.Data.SaveCustomerPersonalInfoPreferences.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaLoyaltyResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateAmbassadorPersonalInfoPreferencesMutation.Data.SaveCustomerPersonalInfoPreferences.Status.self,
              IOSChinaMutateAmbassadorPersonalInfoPreferencesMutation.Data.SaveCustomerPersonalInfoPreferences.Status.AsResponseStatus.self,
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
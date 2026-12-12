// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMutateRoomPreferencesMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutateRoomPreferencesMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutateRoomPreferencesMutation($input: UpdateCustomerPreferencesInput!) { updateCustomerPreferences(input: $input) { __typename revisionToken status { __typename ...iOSChinaStatusFragment } } }"#,
        fragments: [IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: UpdateCustomerPreferencesInput

    public init(input: UpdateCustomerPreferencesInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("updateCustomerPreferences", UpdateCustomerPreferences?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutateRoomPreferencesMutation.Data.self
      ] }

      /// Update preferences
      public var updateCustomerPreferences: UpdateCustomerPreferences? { __data["updateCustomerPreferences"] }

      /// UpdateCustomerPreferences
      ///
      /// Parent Type: `UpdateCustomerPreferencesResponse`
      public struct UpdateCustomerPreferences: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.UpdateCustomerPreferencesResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("revisionToken", String?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutateRoomPreferencesMutation.Data.UpdateCustomerPreferences.self
        ] }

        /// revisionToken of Customer for update
        public var revisionToken: String? { __data["revisionToken"] }
        /// Error or success status
        public var status: [Status?]? { __data["status"] }

        /// UpdateCustomerPreferences.Status
        ///
        /// Parent Type: `CustomerPreferencesStatus`
        public struct Status: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.CustomerPreferencesStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateRoomPreferencesMutation.Data.UpdateCustomerPreferences.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          /// UpdateCustomerPreferences.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateRoomPreferencesMutation.Data.UpdateCustomerPreferences.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateRoomPreferencesMutation.Data.UpdateCustomerPreferences.Status.self,
              IOSChinaMutateRoomPreferencesMutation.Data.UpdateCustomerPreferences.Status.AsResponseStatus.self,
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
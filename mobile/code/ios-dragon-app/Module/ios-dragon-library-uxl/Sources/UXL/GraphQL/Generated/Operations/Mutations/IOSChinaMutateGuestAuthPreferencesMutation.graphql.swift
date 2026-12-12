// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaMutateGuestAuthPreferencesMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutateGuestAuthPreferencesMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutateGuestAuthPreferencesMutation($input: HrtUpdateCustomerAuthPreferenceInput!) { highRiskTransaction { __typename updateCustomerAuthPreference(input: $input) { __typename ... on HrtUpdateCustomerAuthPreferenceSuccessResponse { mfaOptIn } ...iOSChinaUXLResponseStatusFragment ...iOSChinaUXLElevatedTokenRequiredErrorFragment } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLElevatedTokenRequiredErrorFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: HrtUpdateCustomerAuthPreferenceInput

    public init(input: HrtUpdateCustomerAuthPreferenceInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("highRiskTransaction", HighRiskTransaction?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutateGuestAuthPreferencesMutation.Data.self
      ] }

      /// High Risk Transaction
      public var highRiskTransaction: HighRiskTransaction? { __data["highRiskTransaction"] }

      public init(
        highRiskTransaction: HighRiskTransaction? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Mutation.typename,
          "highRiskTransaction": highRiskTransaction._fieldData,
        ])
      }

      /// HighRiskTransaction
      ///
      /// Parent Type: `HighRiskTransactionMutation`
      nonisolated public struct HighRiskTransaction: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.HighRiskTransactionMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("updateCustomerAuthPreference", UpdateCustomerAuthPreference?.self, arguments: ["input": .variable("input")]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.self
        ] }

        /// Update Customer Auth Preference for HRT
        public var updateCustomerAuthPreference: UpdateCustomerAuthPreference? { __data["updateCustomerAuthPreference"] }

        public init(
          updateCustomerAuthPreference: UpdateCustomerAuthPreference? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.HighRiskTransactionMutation.typename,
            "updateCustomerAuthPreference": updateCustomerAuthPreference._fieldData,
          ])
        }

        /// HighRiskTransaction.UpdateCustomerAuthPreference
        ///
        /// Parent Type: `HrtUpdateCustomerAuthPreferenceResponse`
        nonisolated public struct UpdateCustomerAuthPreference: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.HrtUpdateCustomerAuthPreferenceResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsHrtUpdateCustomerAuthPreferenceSuccessResponse.self),
            .inlineFragment(AsResponseStatus.self),
            .inlineFragment(AsElevatedTokenRequiredError.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.self
          ] }

          public var asHrtUpdateCustomerAuthPreferenceSuccessResponse: AsHrtUpdateCustomerAuthPreferenceSuccessResponse? { _asInlineFragment() }
          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }
          public var asElevatedTokenRequiredError: AsElevatedTokenRequiredError? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// HighRiskTransaction.UpdateCustomerAuthPreference.AsHrtUpdateCustomerAuthPreferenceSuccessResponse
          ///
          /// Parent Type: `HrtUpdateCustomerAuthPreferenceSuccessResponse`
          nonisolated public struct AsHrtUpdateCustomerAuthPreferenceSuccessResponse: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.HrtUpdateCustomerAuthPreferenceSuccessResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("mfaOptIn", Bool?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.self,
              IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.AsHrtUpdateCustomerAuthPreferenceSuccessResponse.self
            ] }

            /// mfaOptIn value
            public var mfaOptIn: Bool? { __data["mfaOptIn"] }

            public init(
              mfaOptIn: Bool? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.HrtUpdateCustomerAuthPreferenceSuccessResponse.typename,
                "mfaOptIn": mfaOptIn,
              ])
            }
          }

          /// HighRiskTransaction.UpdateCustomerAuthPreference.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaUXLResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.self,
              IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.AsResponseStatus.self,
              IOSChinaUXLResponseStatusFragment.self
            ] }

            /// Name of the status - Not found, Unprocessable entity
            public var code: String { __data["code"] }
            /// httpStatus code like 422, 412
            public var httpStatus: Int? { __data["httpStatus"] }
            /// Response message from API response
            public var messages: [Message] { __data["messages"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaUXLResponseStatusFragment: IOSChinaUXLResponseStatusFragment { _toFragment() }
            }

            public init(
              __typename: String,
              code: String,
              httpStatus: Int? = nil,
              messages: [Message]
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
                "code": code,
                "httpStatus": httpStatus,
                "messages": messages._fieldData,
              ])
            }

            public typealias Message = IOSChinaUXLResponseStatusFragment.Message
          }

          /// HighRiskTransaction.UpdateCustomerAuthPreference.AsElevatedTokenRequiredError
          ///
          /// Parent Type: `ElevatedTokenRequiredError`
          nonisolated public struct AsElevatedTokenRequiredError: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.ElevatedTokenRequiredError }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaUXLElevatedTokenRequiredErrorFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.self,
              IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.AsElevatedTokenRequiredError.self,
              IOSChinaUXLElevatedTokenRequiredErrorFragment.self
            ] }

            /// Customer mailAddress
            public var emailAddress: String? { __data["emailAddress"] }
            /// Type of credentials for authentication
            public var mfaOptions: [String?]? { __data["mfaOptions"] }
            /// Customer Phone Numbers
            public var phones: [Phone?]? { __data["phones"] }
            /// Session id
            public var sessionId: String? { __data["sessionId"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaUXLElevatedTokenRequiredErrorFragment: IOSChinaUXLElevatedTokenRequiredErrorFragment { _toFragment() }
            }

            public init(
              emailAddress: String? = nil,
              mfaOptions: [String?]? = nil,
              phones: [Phone?]? = nil,
              sessionId: String? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.ElevatedTokenRequiredError.typename,
                "emailAddress": emailAddress,
                "mfaOptions": mfaOptions,
                "phones": phones._fieldData,
                "sessionId": sessionId,
              ])
            }

            public typealias Phone = IOSChinaUXLElevatedTokenRequiredErrorFragment.Phone
          }
        }
      }
    }
  }

}
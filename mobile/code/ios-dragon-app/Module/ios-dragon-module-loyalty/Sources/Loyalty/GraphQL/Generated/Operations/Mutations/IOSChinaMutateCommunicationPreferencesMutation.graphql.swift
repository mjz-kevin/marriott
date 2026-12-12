// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMutateCommunicationPreferencesMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutateCommunicationPreferencesMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutateCommunicationPreferencesMutation($input: UpdateCustomerCommunicationOptionsInput!) { updateCustomerCommunicationOptions(input: $input) { __typename revisionToken options { __typename type { __typename code label description } method { __typename code label description } subscribed } status { __typename ... on ResponseStatus { code httpStatus messages { __typename dev { __typename id field message } user { __typename id field message } } } } } }"#
      ))

    public var input: UpdateCustomerCommunicationOptionsInput

    public init(input: UpdateCustomerCommunicationOptionsInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("updateCustomerCommunicationOptions", UpdateCustomerCommunicationOptions?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutateCommunicationPreferencesMutation.Data.self
      ] }

      /// Update communication options
      public var updateCustomerCommunicationOptions: UpdateCustomerCommunicationOptions? { __data["updateCustomerCommunicationOptions"] }

      /// UpdateCustomerCommunicationOptions
      ///
      /// Parent Type: `UpdateCustomerCommunicationOptionsResponse`
      public struct UpdateCustomerCommunicationOptions: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.UpdateCustomerCommunicationOptionsResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("revisionToken", String?.self),
          .field("options", [Option?]?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutateCommunicationPreferencesMutation.Data.UpdateCustomerCommunicationOptions.self
        ] }

        /// revisionToken of Customer for update
        public var revisionToken: String? { __data["revisionToken"] }
        public var options: [Option?]? { __data["options"] }
        /// Error or success status
        public var status: [Status?]? { __data["status"] }

        /// UpdateCustomerCommunicationOptions.Option
        ///
        /// Parent Type: `CustomerCommunicationOption`
        public struct Option: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerCommunicationOption }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("type", Type_SelectionSet?.self),
            .field("method", Method?.self),
            .field("subscribed", Bool?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateCommunicationPreferencesMutation.Data.UpdateCustomerCommunicationOptions.Option.self
          ] }

          public var type: Type_SelectionSet? { __data["type"] }
          public var method: Method? { __data["method"] }
          public var subscribed: Bool? { __data["subscribed"] }

          /// UpdateCustomerCommunicationOptions.Option.Type_SelectionSet
          ///
          /// Parent Type: `Lookup`
          public struct Type_SelectionSet: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
              .field("label", String?.self),
              .field("description", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateCommunicationPreferencesMutation.Data.UpdateCustomerCommunicationOptions.Option.Type_SelectionSet.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language  label
            public var label: String? { __data["label"] }
            /// In-language description
            public var description: String? { __data["description"] }
          }

          /// UpdateCustomerCommunicationOptions.Option.Method
          ///
          /// Parent Type: `Lookup`
          public struct Method: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
              .field("label", String?.self),
              .field("description", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateCommunicationPreferencesMutation.Data.UpdateCustomerCommunicationOptions.Option.Method.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language  label
            public var label: String? { __data["label"] }
            /// In-language description
            public var description: String? { __data["description"] }
          }
        }

        /// UpdateCustomerCommunicationOptions.Status
        ///
        /// Parent Type: `ResponseStatus`
        public struct Status: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("httpStatus", Int?.self),
            .field("messages", [Message].self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateCommunicationPreferencesMutation.Data.UpdateCustomerCommunicationOptions.Status.self
          ] }

          /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
          public var code: String { __data["code"] }
          /// httpStatus code like 422
          public var httpStatus: Int? { __data["httpStatus"] }
          /// Response message from API response
          public var messages: [Message] { __data["messages"] }

          /// UpdateCustomerCommunicationOptions.Status.Message
          ///
          /// Parent Type: `ResponseMessageContainer`
          public struct Message: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseMessageContainer }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("dev", Dev?.self),
              .field("user", User?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateCommunicationPreferencesMutation.Data.UpdateCustomerCommunicationOptions.Status.Message.self
            ] }

            /// Dev response message
            public var dev: Dev? { __data["dev"] }
            /// User response message
            public var user: User? { __data["user"] }

            /// UpdateCustomerCommunicationOptions.Status.Message.Dev
            ///
            /// Parent Type: `ResponseMessage`
            public struct Dev: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseMessage }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("id", String?.self),
                .field("field", String?.self),
                .field("message", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMutateCommunicationPreferencesMutation.Data.UpdateCustomerCommunicationOptions.Status.Message.Dev.self
              ] }

              /// Response message id
              public var id: String? { __data["id"] }
              /// Field name for which response message is passed
              public var field: String? { __data["field"] }
              /// Response message for the field
              public var message: String? { __data["message"] }
            }

            /// UpdateCustomerCommunicationOptions.Status.Message.User
            ///
            /// Parent Type: `ResponseMessage`
            public struct User: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseMessage }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("id", String?.self),
                .field("field", String?.self),
                .field("message", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMutateCommunicationPreferencesMutation.Data.UpdateCustomerCommunicationOptions.Status.Message.User.self
              ] }

              /// Response message id
              public var id: String? { __data["id"] }
              /// Field name for which response message is passed
              public var field: String? { __data["field"] }
              /// Response message for the field
              public var message: String? { __data["message"] }
            }
          }
        }
      }
    }
  }

}
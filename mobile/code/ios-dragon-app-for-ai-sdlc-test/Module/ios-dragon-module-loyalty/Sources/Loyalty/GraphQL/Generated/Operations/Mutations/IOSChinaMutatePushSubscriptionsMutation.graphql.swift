// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMutatePushSubscriptionsMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutatePushSubscriptionsMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutatePushSubscriptionsMutation($input: UpdateCustomerSubscriptionsInput!) { updateCustomerSubscriptions(input: $input) { __typename status { __typename ... on ResponseStatus { code httpStatus messages { __typename dev { __typename id field message } user { __typename id field message } } } } } }"#
      ))

    public var input: UpdateCustomerSubscriptionsInput

    public init(input: UpdateCustomerSubscriptionsInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("updateCustomerSubscriptions", UpdateCustomerSubscriptions?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutatePushSubscriptionsMutation.Data.self
      ] }

      /// Update subscriptions
      public var updateCustomerSubscriptions: UpdateCustomerSubscriptions? { __data["updateCustomerSubscriptions"] }

      /// UpdateCustomerSubscriptions
      ///
      /// Parent Type: `UpdateCustomerSubscriptionsResponse`
      public struct UpdateCustomerSubscriptions: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.UpdateCustomerSubscriptionsResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutatePushSubscriptionsMutation.Data.UpdateCustomerSubscriptions.self
        ] }

        /// Error or success status
        public var status: [Status?]? { __data["status"] }

        /// UpdateCustomerSubscriptions.Status
        ///
        /// Parent Type: `CustomerSubscriptionsStatus`
        public struct Status: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.CustomerSubscriptionsStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutatePushSubscriptionsMutation.Data.UpdateCustomerSubscriptions.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          /// UpdateCustomerSubscriptions.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutatePushSubscriptionsMutation.Data.UpdateCustomerSubscriptions.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("code", String.self),
              .field("httpStatus", Int?.self),
              .field("messages", [Message].self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutatePushSubscriptionsMutation.Data.UpdateCustomerSubscriptions.Status.self,
              IOSChinaMutatePushSubscriptionsMutation.Data.UpdateCustomerSubscriptions.Status.AsResponseStatus.self
            ] }

            /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
            public var code: String { __data["code"] }
            /// httpStatus code like 422
            public var httpStatus: Int? { __data["httpStatus"] }
            /// Response message from API response
            public var messages: [Message] { __data["messages"] }

            /// UpdateCustomerSubscriptions.Status.AsResponseStatus.Message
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
                IOSChinaMutatePushSubscriptionsMutation.Data.UpdateCustomerSubscriptions.Status.AsResponseStatus.Message.self
              ] }

              /// Dev response message
              public var dev: Dev? { __data["dev"] }
              /// User response message
              public var user: User? { __data["user"] }

              /// UpdateCustomerSubscriptions.Status.AsResponseStatus.Message.Dev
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
                  IOSChinaMutatePushSubscriptionsMutation.Data.UpdateCustomerSubscriptions.Status.AsResponseStatus.Message.Dev.self
                ] }

                /// Response message id
                public var id: String? { __data["id"] }
                /// Field name for which response message is passed
                public var field: String? { __data["field"] }
                /// Response message for the field
                public var message: String? { __data["message"] }
              }

              /// UpdateCustomerSubscriptions.Status.AsResponseStatus.Message.User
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
                  IOSChinaMutatePushSubscriptionsMutation.Data.UpdateCustomerSubscriptions.Status.AsResponseStatus.Message.User.self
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

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaEnrollGuestMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaEnrollGuestMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaEnrollGuestMutation($input: EnrollCustomerInlineInput!) { enrollCustomerInline(input: $input) { __typename ... on EnrollCustomerInlineSuccessResponse { accessToken customer { __typename id } rewardsNumber expiresIn idToken refreshToken rewardsNumber scope tokenType promotionAssociatedStatus { __typename ...iOSChinaUXLResponseStatusFragment } associateOrderToProfile { __typename orderAssociatedStatus { __typename ...iOSChinaUXLResponseStatusFragment } } } ...iOSChinaUXLResponseStatusFragment } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: EnrollCustomerInlineInput

    public init(input: EnrollCustomerInlineInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("enrollCustomerInline", EnrollCustomerInline?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaEnrollGuestMutation.Data.self
      ] }

      /// Enroll Customer Inline Orchestration includes: Enrolling a customer, link an existing Order, perform sign-in and link promotions to new customer
      public var enrollCustomerInline: EnrollCustomerInline? { __data["enrollCustomerInline"] }

      public init(
        enrollCustomerInline: EnrollCustomerInline? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Mutation.typename,
          "enrollCustomerInline": enrollCustomerInline._fieldData,
        ])
      }

      /// EnrollCustomerInline
      ///
      /// Parent Type: `EnrollCustomerInlineResponse`
      nonisolated public struct EnrollCustomerInline: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.EnrollCustomerInlineResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsEnrollCustomerInlineSuccessResponse.self),
          .inlineFragment(AsResponseStatus.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.self
        ] }

        public var asEnrollCustomerInlineSuccessResponse: AsEnrollCustomerInlineSuccessResponse? { _asInlineFragment() }
        public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

        public init(
          __typename: String
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
          ])
        }

        /// EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse
        ///
        /// Parent Type: `EnrollCustomerInlineSuccessResponse`
        nonisolated public struct AsEnrollCustomerInlineSuccessResponse: UXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.EnrollCustomerInlineSuccessResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("accessToken", String?.self),
            .field("customer", Customer?.self),
            .field("rewardsNumber", String?.self),
            .field("expiresIn", Int?.self),
            .field("idToken", String?.self),
            .field("refreshToken", String?.self),
            .field("scope", String?.self),
            .field("tokenType", String?.self),
            .field("promotionAssociatedStatus", [PromotionAssociatedStatus?]?.self),
            .field("associateOrderToProfile", AssociateOrderToProfile?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.self,
            IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.self
          ] }

          /// Access Token - provided to the server with each request to show that this user is logged in. It typically has a short lifetime, such as 30 minutes, and refreshed using a refresh token.
          public var accessToken: String? { __data["accessToken"] }
          /// Customer object pulling all relevant customer-specific data together
          public var customer: Customer? { __data["customer"] }
          /// Rewards number/ID
          public var rewardsNumber: String? { __data["rewardsNumber"] }
          /// Expires In
          public var expiresIn: Int? { __data["expiresIn"] }
          /// Id Token
          public var idToken: String? { __data["idToken"] }
          /// Refresh Token
          public var refreshToken: String? { __data["refreshToken"] }
          /// Scope
          public var scope: String? { __data["scope"] }
          /// Token Type
          public var tokenType: String? { __data["tokenType"] }
          /// Error or success status while associating promotion ids to a customer
          public var promotionAssociatedStatus: [PromotionAssociatedStatus?]? { __data["promotionAssociatedStatus"] }
          /// Order data being extend to commerce domain to be used as input for associating Order
          public var associateOrderToProfile: AssociateOrderToProfile? { __data["associateOrderToProfile"] }

          public init(
            accessToken: String? = nil,
            customer: Customer? = nil,
            rewardsNumber: String? = nil,
            expiresIn: Int? = nil,
            idToken: String? = nil,
            refreshToken: String? = nil,
            scope: String? = nil,
            tokenType: String? = nil,
            promotionAssociatedStatus: [PromotionAssociatedStatus?]? = nil,
            associateOrderToProfile: AssociateOrderToProfile? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.EnrollCustomerInlineSuccessResponse.typename,
              "accessToken": accessToken,
              "customer": customer._fieldData,
              "rewardsNumber": rewardsNumber,
              "expiresIn": expiresIn,
              "idToken": idToken,
              "refreshToken": refreshToken,
              "scope": scope,
              "tokenType": tokenType,
              "promotionAssociatedStatus": promotionAssociatedStatus._fieldData,
              "associateOrderToProfile": associateOrderToProfile._fieldData,
            ])
          }

          /// EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.Customer
          ///
          /// Parent Type: `Customer`
          nonisolated public struct Customer: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Customer }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("id", UXLGraph.ID?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.Customer.self
            ] }

            /// Alternate customer id
            public var id: UXLGraph.ID? { __data["id"] }

            public init(
              id: UXLGraph.ID? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.Customer.typename,
                "id": id,
              ])
            }
          }

          /// EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.PromotionAssociatedStatus
          ///
          /// Parent Type: `PromotionAssociatedStatus`
          nonisolated public struct PromotionAssociatedStatus: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.PromotionAssociatedStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.PromotionAssociatedStatus.self
            ] }

            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.PromotionAssociatedStatus.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.PromotionAssociatedStatus
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaUXLResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.PromotionAssociatedStatus.self,
                IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.PromotionAssociatedStatus.AsResponseStatus.self,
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
          }

          /// EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.AssociateOrderToProfile
          ///
          /// Parent Type: `AssociateOrderToProfile`
          nonisolated public struct AssociateOrderToProfile: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.AssociateOrderToProfile }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("orderAssociatedStatus", OrderAssociatedStatus?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.AssociateOrderToProfile.self
            ] }

            /// Error or success status while associating an Order to a customer
            public var orderAssociatedStatus: OrderAssociatedStatus? { __data["orderAssociatedStatus"] }

            public init(
              orderAssociatedStatus: OrderAssociatedStatus? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.AssociateOrderToProfile.typename,
                "orderAssociatedStatus": orderAssociatedStatus._fieldData,
              ])
            }

            /// EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.AssociateOrderToProfile.OrderAssociatedStatus
            ///
            /// Parent Type: `OrderAssociatedStatus`
            nonisolated public struct OrderAssociatedStatus: UXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.OrderAssociatedStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsResponseStatus.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.AssociateOrderToProfile.OrderAssociatedStatus.self
              ] }

              public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

              public init(
                __typename: String
              ) {
                self.init(unsafelyWithData: [
                  "__typename": __typename,
                ])
              }

              /// EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.AssociateOrderToProfile.OrderAssociatedStatus.AsResponseStatus
              ///
              /// Parent Type: `ResponseStatus`
              nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.AssociateOrderToProfile.OrderAssociatedStatus
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaUXLResponseStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.AssociateOrderToProfile.OrderAssociatedStatus.self,
                  IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsEnrollCustomerInlineSuccessResponse.AssociateOrderToProfile.OrderAssociatedStatus.AsResponseStatus.self,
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
            }
          }
        }

        /// EnrollCustomerInline.AsResponseStatus
        ///
        /// Parent Type: `ResponseStatus`
        nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaUXLResponseStatusFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.self,
            IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsResponseStatus.self,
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
      }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaUserRelationshipInformationQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaUserRelationshipInformation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaUserRelationshipInformation($customerId: ID!) { customer(id: $customerId) { __typename partnerRelationshipConnection { __typename ...iOSChinaUserRelationshipFieldsFragment } qualifiedRateValidation { __typename ... on QualifiedRateValidation { explore { __typename friendOrFamily @contentError { __typename ... on QrvExploreFriendOrFamily { exploreDiscountGroup { __typename eligibleRateCodes { __typename description } } } ...iOSChinaStatusFragment } participant @contentError { __typename ... on QrvExploreParticipant { exploreDiscountGroup { __typename canAddFriendsAndFamily eligibleRateCodes { __typename description } groupCode { __typename code description } } } ...iOSChinaStatusFragment } } } } } }"#,
        fragments: [IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaUserRelationshipFieldsFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var customerId: ID

    public init(customerId: ID) {
      self.customerId = customerId
    }

    @_spi(Unsafe) public var __variables: Variables? { ["customerId": customerId] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUserRelationshipInformationQuery.Data.self
      ] }

      /// Retrieve a single customer's full information by ID or from bearer token
      public var customer: Customer { __data["customer"] }

      /// Customer
      ///
      /// Parent Type: `Customer`
      public struct Customer: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Customer }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("partnerRelationshipConnection", PartnerRelationshipConnection?.self),
          .field("qualifiedRateValidation", QualifiedRateValidation?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUserRelationshipInformationQuery.Data.Customer.self
        ] }

        /// Different types of partner relationships for a customer
        public var partnerRelationshipConnection: PartnerRelationshipConnection? { __data["partnerRelationshipConnection"] }
        /// qrv properties of customer
        public var qualifiedRateValidation: QualifiedRateValidation? { __data["qualifiedRateValidation"] }

        /// Customer.PartnerRelationshipConnection
        ///
        /// Parent Type: `PartnerRelationshipConnection`
        public struct PartnerRelationshipConnection: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PartnerRelationshipConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaUserRelationshipFieldsFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaUserRelationshipInformationQuery.Data.Customer.PartnerRelationshipConnection.self,
            IOSChinaUserRelationshipFieldsFragment.self
          ] }

          /// Non-Cobrand Associations
          public var associations: Associations? { __data["associations"] }
          /// Residence owner
          public var residence: Residence? { __data["residence"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaUserRelationshipFieldsFragment: IOSChinaUserRelationshipFieldsFragment { _toFragment() }
          }

          public typealias Associations = IOSChinaUserRelationshipFieldsFragment.Associations

          public typealias Residence = IOSChinaUserRelationshipFieldsFragment.Residence
        }

        /// Customer.QualifiedRateValidation
        ///
        /// Parent Type: `QualifiedRateValidation`
        public struct QualifiedRateValidation: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QualifiedRateValidation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("explore", Explore.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.self
          ] }

          public var explore: Explore { __data["explore"] }

          /// Customer.QualifiedRateValidation.Explore
          ///
          /// Parent Type: `QrvExplore`
          public struct Explore: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QrvExplore }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("friendOrFamily", FriendOrFamily?.self),
              .field("participant", Participant?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.self
            ] }

            public var friendOrFamily: FriendOrFamily? { __data["friendOrFamily"] }
            public var participant: Participant? { __data["participant"] }

            /// Customer.QualifiedRateValidation.Explore.FriendOrFamily
            ///
            /// Parent Type: `QrvExploreFriendOrFamilyResponse`
            public struct FriendOrFamily: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.QrvExploreFriendOrFamilyResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsQrvExploreFriendOrFamily.self),
                .inlineFragment(AsResponseStatus.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.FriendOrFamily.self
              ] }

              public var asQrvExploreFriendOrFamily: AsQrvExploreFriendOrFamily? { _asInlineFragment() }
              public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

              /// Customer.QualifiedRateValidation.Explore.FriendOrFamily.AsQrvExploreFriendOrFamily
              ///
              /// Parent Type: `QrvExploreFriendOrFamily`
              public struct AsQrvExploreFriendOrFamily: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.FriendOrFamily
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QrvExploreFriendOrFamily }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("exploreDiscountGroup", ExploreDiscountGroup.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.FriendOrFamily.self,
                  IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.FriendOrFamily.AsQrvExploreFriendOrFamily.self
                ] }

                public var exploreDiscountGroup: ExploreDiscountGroup { __data["exploreDiscountGroup"] }

                /// Customer.QualifiedRateValidation.Explore.FriendOrFamily.AsQrvExploreFriendOrFamily.ExploreDiscountGroup
                ///
                /// Parent Type: `QrvExploreDiscountGroupRule`
                public struct ExploreDiscountGroup: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QrvExploreDiscountGroupRule }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("eligibleRateCodes", [EligibleRateCode].self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.FriendOrFamily.AsQrvExploreFriendOrFamily.ExploreDiscountGroup.self
                  ] }

                  public var eligibleRateCodes: [EligibleRateCode] { __data["eligibleRateCodes"] }

                  /// Customer.QualifiedRateValidation.Explore.FriendOrFamily.AsQrvExploreFriendOrFamily.ExploreDiscountGroup.EligibleRateCode
                  ///
                  /// Parent Type: `QrvExploreRateCode`
                  public struct EligibleRateCode: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QrvExploreRateCode }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("description", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.FriendOrFamily.AsQrvExploreFriendOrFamily.ExploreDiscountGroup.EligibleRateCode.self
                    ] }

                    public var description: String? { __data["description"] }
                  }
                }
              }

              /// Customer.QualifiedRateValidation.Explore.FriendOrFamily.AsResponseStatus
              ///
              /// Parent Type: `ResponseStatus`
              public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.FriendOrFamily
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.FriendOrFamily.self,
                  IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.FriendOrFamily.AsResponseStatus.self,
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

            /// Customer.QualifiedRateValidation.Explore.Participant
            ///
            /// Parent Type: `QrvExploreParticipantResponse`
            public struct Participant: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.QrvExploreParticipantResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsQrvExploreParticipant.self),
                .inlineFragment(AsResponseStatus.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant.self
              ] }

              public var asQrvExploreParticipant: AsQrvExploreParticipant? { _asInlineFragment() }
              public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

              /// Customer.QualifiedRateValidation.Explore.Participant.AsQrvExploreParticipant
              ///
              /// Parent Type: `QrvExploreParticipant`
              public struct AsQrvExploreParticipant: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QrvExploreParticipant }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("exploreDiscountGroup", ExploreDiscountGroup.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant.self,
                  IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant.AsQrvExploreParticipant.self
                ] }

                /// Information about the group code of this user
                public var exploreDiscountGroup: ExploreDiscountGroup { __data["exploreDiscountGroup"] }

                /// Customer.QualifiedRateValidation.Explore.Participant.AsQrvExploreParticipant.ExploreDiscountGroup
                ///
                /// Parent Type: `QrvExploreDiscountGroupRule`
                public struct ExploreDiscountGroup: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QrvExploreDiscountGroupRule }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("canAddFriendsAndFamily", Bool.self),
                    .field("eligibleRateCodes", [EligibleRateCode].self),
                    .field("groupCode", GroupCode.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant.AsQrvExploreParticipant.ExploreDiscountGroup.self
                  ] }

                  public var canAddFriendsAndFamily: Bool { __data["canAddFriendsAndFamily"] }
                  public var eligibleRateCodes: [EligibleRateCode] { __data["eligibleRateCodes"] }
                  public var groupCode: GroupCode { __data["groupCode"] }

                  /// Customer.QualifiedRateValidation.Explore.Participant.AsQrvExploreParticipant.ExploreDiscountGroup.EligibleRateCode
                  ///
                  /// Parent Type: `QrvExploreRateCode`
                  public struct EligibleRateCode: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QrvExploreRateCode }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("description", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant.AsQrvExploreParticipant.ExploreDiscountGroup.EligibleRateCode.self
                    ] }

                    public var description: String? { __data["description"] }
                  }

                  /// Customer.QualifiedRateValidation.Explore.Participant.AsQrvExploreParticipant.ExploreDiscountGroup.GroupCode
                  ///
                  /// Parent Type: `QrvExploreGroupCode`
                  public struct GroupCode: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QrvExploreGroupCode }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("code", String.self),
                      .field("description", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant.AsQrvExploreParticipant.ExploreDiscountGroup.GroupCode.self
                    ] }

                    public var code: String { __data["code"] }
                    public var description: String? { __data["description"] }
                  }
                }
              }

              /// Customer.QualifiedRateValidation.Explore.Participant.AsResponseStatus
              ///
              /// Parent Type: `ResponseStatus`
              public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant.self,
                  IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant.AsResponseStatus.self,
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
  }

}
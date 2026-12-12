// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCancelAwardRequestMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaTripsCancelAwardRequestMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaTripsCancelAwardRequestMutation($commerceInput: CommerceCancelOrderLineItemAwardRequestInput!) { commerce { __typename order { __typename cancelOrderLineItemAwardRequest(input: $commerceInput) { __typename ... on ResponseStatus { ...iOSChinaTripsResponseStatusFragment } } } } }"#,
        fragments: [IOSChinaTripsResponseStatusErrorFragment.self, IOSChinaTripsResponseStatusFragment.self, IOSChinaTripsResponseStatusWarningFragment.self]
      ))

    public var commerceInput: CommerceCancelOrderLineItemAwardRequestInput

    public init(commerceInput: CommerceCancelOrderLineItemAwardRequestInput) {
      self.commerceInput = commerceInput
    }

    @_spi(Unsafe) public var __variables: Variables? { ["commerceInput": commerceInput] }

    public struct Data: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCancelAwardRequestMutation.Data.self
      ] }

      /// Commerce related mutations
      public var commerce: Commerce { __data["commerce"] }

      /// Commerce
      ///
      /// Parent Type: `CommerceMutation`
      public struct Commerce: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("order", Order.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCancelAwardRequestMutation.Data.Commerce.self
        ] }

        /// Commerce cart related mutations
        public var order: Order { __data["order"] }

        /// Commerce.Order
        ///
        /// Parent Type: `CommerceOrderMutation`
        public struct Order: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("cancelOrderLineItemAwardRequest", CancelOrderLineItemAwardRequest?.self, arguments: ["input": .variable("commerceInput")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCancelAwardRequestMutation.Data.Commerce.Order.self
          ] }

          /// Cancel NUA request for an order line item
          public var cancelOrderLineItemAwardRequest: CancelOrderLineItemAwardRequest? { __data["cancelOrderLineItemAwardRequest"] }

          /// Commerce.Order.CancelOrderLineItemAwardRequest
          ///
          /// Parent Type: `CommerceCancelOrderLineItemAwardRequestResponse`
          public struct CancelOrderLineItemAwardRequest: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceCancelOrderLineItemAwardRequestResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCancelAwardRequestMutation.Data.Commerce.Order.CancelOrderLineItemAwardRequest.self
            ] }

            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            /// Commerce.Order.CancelOrderLineItemAwardRequest.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCancelAwardRequestMutation.Data.Commerce.Order.CancelOrderLineItemAwardRequest
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCancelAwardRequestMutation.Data.Commerce.Order.CancelOrderLineItemAwardRequest.self,
                IOSChinaTripsCancelAwardRequestMutation.Data.Commerce.Order.CancelOrderLineItemAwardRequest.AsResponseStatus.self,
                IOSChinaTripsResponseStatusFragment.self
              ] }

              /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
              public var code: String { __data["code"] }
              /// Errors from MGP domain services
              public var errors: [Error_SelectionSet]? { __data["errors"] }
              /// httpStatus code like 422
              public var httpStatus: Int? { __data["httpStatus"] }
              /// DTT warnings
              public var warnings: [Warning]? { __data["warnings"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsResponseStatusFragment: IOSChinaTripsResponseStatusFragment { _toFragment() }
              }

              public typealias Error_SelectionSet = IOSChinaTripsResponseStatusFragment.Error_SelectionSet

              public typealias Warning = IOSChinaTripsResponseStatusFragment.Warning
            }
          }
        }
      }
    }
  }

}
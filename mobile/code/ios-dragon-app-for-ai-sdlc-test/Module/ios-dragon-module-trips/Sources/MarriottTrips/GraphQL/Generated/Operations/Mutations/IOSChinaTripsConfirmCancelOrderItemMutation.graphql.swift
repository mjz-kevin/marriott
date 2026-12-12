// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsConfirmCancelOrderItemMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaTripsConfirmCancelOrderItemMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaTripsConfirmCancelOrderItemMutation($commerceInput: CommerceCancelOrderItemInput!) { commerce { __typename order { __typename confirmCancelOrderLineItem(input: $commerceInput) { __typename ... on CommerceCancelOrderItemSuccessResponse { ...iOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment } ... on ResponseStatus { ...iOSChinaTripsResponseStatusFragment } } } } }"#,
        fragments: [IOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment.self, IOSChinaTripsResponseStatusErrorFragment.self, IOSChinaTripsResponseStatusFragment.self, IOSChinaTripsResponseStatusWarningFragment.self]
      ))

    public var commerceInput: CommerceCancelOrderItemInput

    public init(commerceInput: CommerceCancelOrderItemInput) {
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
        IOSChinaTripsConfirmCancelOrderItemMutation.Data.self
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
          IOSChinaTripsConfirmCancelOrderItemMutation.Data.Commerce.self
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
            .field("confirmCancelOrderLineItem", ConfirmCancelOrderLineItem.self, arguments: ["input": .variable("commerceInput")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsConfirmCancelOrderItemMutation.Data.Commerce.Order.self
          ] }

          /// Cancel the order line item or the individual confirmation number even if there is a cancel fee or other notifications
          public var confirmCancelOrderLineItem: ConfirmCancelOrderLineItem { __data["confirmCancelOrderLineItem"] }

          /// Commerce.Order.ConfirmCancelOrderLineItem
          ///
          /// Parent Type: `ConfirmCommerceCancelOrderItemResponse`
          public struct ConfirmCancelOrderLineItem: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.ConfirmCommerceCancelOrderItemResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsCommerceCancelOrderItemSuccessResponse.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsConfirmCancelOrderItemMutation.Data.Commerce.Order.ConfirmCancelOrderLineItem.self
            ] }

            public var asCommerceCancelOrderItemSuccessResponse: AsCommerceCancelOrderItemSuccessResponse? { _asInlineFragment() }
            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            /// Commerce.Order.ConfirmCancelOrderLineItem.AsCommerceCancelOrderItemSuccessResponse
            ///
            /// Parent Type: `CommerceCancelOrderItemSuccessResponse`
            public struct AsCommerceCancelOrderItemSuccessResponse: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsConfirmCancelOrderItemMutation.Data.Commerce.Order.ConfirmCancelOrderLineItem
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceCancelOrderItemSuccessResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsConfirmCancelOrderItemMutation.Data.Commerce.Order.ConfirmCancelOrderLineItem.self,
                IOSChinaTripsConfirmCancelOrderItemMutation.Data.Commerce.Order.ConfirmCancelOrderLineItem.AsCommerceCancelOrderItemSuccessResponse.self,
                IOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment.self
              ] }

              /// Order ID
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Line item being canceled
              public var item: Item? { __data["item"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment: IOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment { _toFragment() }
              }

              public typealias Item = IOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment.Item
            }

            /// Commerce.Order.ConfirmCancelOrderLineItem.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsConfirmCancelOrderItemMutation.Data.Commerce.Order.ConfirmCancelOrderLineItem
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsConfirmCancelOrderItemMutation.Data.Commerce.Order.ConfirmCancelOrderLineItem.self,
                IOSChinaTripsConfirmCancelOrderItemMutation.Data.Commerce.Order.ConfirmCancelOrderLineItem.AsResponseStatus.self,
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
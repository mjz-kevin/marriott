// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCancelOrderItemMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaTripsCancelOrderItemMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaTripsCancelOrderItemMutation($commerceInput: CommerceCancelOrderItemInput!) { commerce { __typename order { __typename cancelOrderLineItem(input: $commerceInput) { __typename ... on CommerceCancelOrderItemConfirmationRequiredResponse { ...iOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment } ... on CommerceCancelOrderItemSuccessResponse { ...iOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment } ... on ResponseStatus { ...iOSChinaTripsResponseStatusFragment } } } } }"#,
        fragments: [IOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment.self, IOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment.self, IOSChinaTripsMonetaryAmountFragment.self, IOSChinaTripsResponseStatusErrorFragment.self, IOSChinaTripsResponseStatusFragment.self, IOSChinaTripsResponseStatusWarningFragment.self]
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
        IOSChinaTripsCancelOrderItemMutation.Data.self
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
          IOSChinaTripsCancelOrderItemMutation.Data.Commerce.self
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
            .field("cancelOrderLineItem", CancelOrderLineItem.self, arguments: ["input": .variable("commerceInput")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.self
          ] }

          /// Cancel order line items or the individual confirmation numbers
          public var cancelOrderLineItem: CancelOrderLineItem { __data["cancelOrderLineItem"] }

          /// Commerce.Order.CancelOrderLineItem
          ///
          /// Parent Type: `CommerceCancelOrderItemResponse`
          public struct CancelOrderLineItem: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceCancelOrderItemResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsCommerceCancelOrderItemConfirmationRequiredResponse.self),
              .inlineFragment(AsCommerceCancelOrderItemSuccessResponse.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.CancelOrderLineItem.self
            ] }

            public var asCommerceCancelOrderItemConfirmationRequiredResponse: AsCommerceCancelOrderItemConfirmationRequiredResponse? { _asInlineFragment() }
            public var asCommerceCancelOrderItemSuccessResponse: AsCommerceCancelOrderItemSuccessResponse? { _asInlineFragment() }
            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            /// Commerce.Order.CancelOrderLineItem.AsCommerceCancelOrderItemConfirmationRequiredResponse
            ///
            /// Parent Type: `CommerceCancelOrderItemConfirmationRequiredResponse`
            public struct AsCommerceCancelOrderItemConfirmationRequiredResponse: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.CancelOrderLineItem
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceCancelOrderItemConfirmationRequiredResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.CancelOrderLineItem.self,
                IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.CancelOrderLineItem.AsCommerceCancelOrderItemConfirmationRequiredResponse.self,
                IOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment.self
              ] }

              /// Order Id
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Cancellation fee for line item in the order
              public var item: Item? { __data["item"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment: IOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment { _toFragment() }
              }

              public typealias Item = IOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment.Item
            }

            /// Commerce.Order.CancelOrderLineItem.AsCommerceCancelOrderItemSuccessResponse
            ///
            /// Parent Type: `CommerceCancelOrderItemSuccessResponse`
            public struct AsCommerceCancelOrderItemSuccessResponse: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.CancelOrderLineItem
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceCancelOrderItemSuccessResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.CancelOrderLineItem.self,
                IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.CancelOrderLineItem.AsCommerceCancelOrderItemSuccessResponse.self,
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

            /// Commerce.Order.CancelOrderLineItem.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.CancelOrderLineItem
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.CancelOrderLineItem.self,
                IOSChinaTripsCancelOrderItemMutation.Data.Commerce.Order.CancelOrderLineItem.AsResponseStatus.self,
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
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsUpdateAwardRequestMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaTripsUpdateAwardRequestMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaTripsUpdateAwardRequestMutation($input: CommerceUpdateOrderLineItemAwardRequestInput!) { commerce { __typename order { __typename updateOrderLineItemAwardRequest(input: $input) { __typename ... on ResponseStatus { ...iOSChinaTripsResponseStatusFragment } } } } }"#,
        fragments: [IOSChinaTripsResponseStatusErrorFragment.self, IOSChinaTripsResponseStatusFragment.self, IOSChinaTripsResponseStatusWarningFragment.self]
      ))

    public var input: CommerceUpdateOrderLineItemAwardRequestInput

    public init(input: CommerceUpdateOrderLineItemAwardRequestInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsUpdateAwardRequestMutation.Data.self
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
          IOSChinaTripsUpdateAwardRequestMutation.Data.Commerce.self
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
            .field("updateOrderLineItemAwardRequest", UpdateOrderLineItemAwardRequest?.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsUpdateAwardRequestMutation.Data.Commerce.Order.self
          ] }

          /// Update NUA request for an order line item
          public var updateOrderLineItemAwardRequest: UpdateOrderLineItemAwardRequest? { __data["updateOrderLineItemAwardRequest"] }

          /// Commerce.Order.UpdateOrderLineItemAwardRequest
          ///
          /// Parent Type: `CommerceUpdateOrderLineItemAwardRequestResponse`
          public struct UpdateOrderLineItemAwardRequest: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceUpdateOrderLineItemAwardRequestResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsUpdateAwardRequestMutation.Data.Commerce.Order.UpdateOrderLineItemAwardRequest.self
            ] }

            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            /// Commerce.Order.UpdateOrderLineItemAwardRequest.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsUpdateAwardRequestMutation.Data.Commerce.Order.UpdateOrderLineItemAwardRequest
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsUpdateAwardRequestMutation.Data.Commerce.Order.UpdateOrderLineItemAwardRequest.self,
                IOSChinaTripsUpdateAwardRequestMutation.Data.Commerce.Order.UpdateOrderLineItemAwardRequest.AsResponseStatus.self,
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
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceCreateGuestListMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaCommerceCreateGuestListMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaCommerceCreateGuestListMutation($input: CommerceCreateGuestListInput!) { commerce { __typename guestList { __typename createGuestList(input: $input) { __typename ...iOSChinaCommerceCreateGuestListSuccessResponseFragment ...iOSChinaDttResponseStatusFragment } } } }"#,
        fragments: [IOSChinaCommerceCreateGuestInfoFragment.self, IOSChinaCommerceCreateGuestListSuccessResponseFragment.self, IOSChinaDttResponseStatusFragment.self]
      ))

    public var input: CommerceCreateGuestListInput

    public init(input: CommerceCreateGuestListInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCreateGuestListMutation.Data.self
      ] }

      /// Commerce related mutations
      public var commerce: Commerce { __data["commerce"] }

      public init(
        commerce: Commerce
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Mutation.typename,
          "commerce": commerce._fieldData,
        ])
      }

      /// Commerce
      ///
      /// Parent Type: `CommerceMutation`
      public struct Commerce: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("guestList", GuestList.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCreateGuestListMutation.Data.Commerce.self
        ] }

        /// Commerce guest related mutations
        public var guestList: GuestList { __data["guestList"] }

        public init(
          guestList: GuestList
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceMutation.typename,
            "guestList": guestList._fieldData,
          ])
        }

        /// Commerce.GuestList
        ///
        /// Parent Type: `CommerceGuestMutation`
        public struct GuestList: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceGuestMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("createGuestList", CreateGuestList.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCreateGuestListMutation.Data.Commerce.GuestList.self
          ] }

          /// Prepare a guest record for a reservation, and returns the record identifier on successful completion
          public var createGuestList: CreateGuestList { __data["createGuestList"] }

          public init(
            createGuestList: CreateGuestList
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceGuestMutation.typename,
              "createGuestList": createGuestList._fieldData,
            ])
          }

          /// Commerce.GuestList.CreateGuestList
          ///
          /// Parent Type: `CommerceCreateGuestListResponse`
          public struct CreateGuestList: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceCreateGuestListResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsCommerceCreateGuestListSuccessResponse.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCommerceCreateGuestListMutation.Data.Commerce.GuestList.CreateGuestList.self
            ] }

            public var asCommerceCreateGuestListSuccessResponse: AsCommerceCreateGuestListSuccessResponse? { _asInlineFragment() }
            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Commerce.GuestList.CreateGuestList.AsCommerceCreateGuestListSuccessResponse
            ///
            /// Parent Type: `CommerceCreateGuestListSuccessResponse`
            public struct AsCommerceCreateGuestListSuccessResponse: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaCommerceCreateGuestListMutation.Data.Commerce.GuestList.CreateGuestList
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCreateGuestListSuccessResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaCommerceCreateGuestListSuccessResponseFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaCommerceCreateGuestListMutation.Data.Commerce.GuestList.CreateGuestList.self,
                IOSChinaCommerceCreateGuestListMutation.Data.Commerce.GuestList.CreateGuestList.AsCommerceCreateGuestListSuccessResponse.self,
                IOSChinaCommerceCreateGuestListSuccessResponseFragment.self
              ] }

              public var guests: [Guest] { __data["guests"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaCommerceCreateGuestListSuccessResponseFragment: IOSChinaCommerceCreateGuestListSuccessResponseFragment { _toFragment() }
              }

              public init(
                guests: [Guest]
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.CommerceCreateGuestListSuccessResponse.typename,
                  "guests": guests._fieldData,
                ])
              }

              public typealias Guest = IOSChinaCommerceCreateGuestListSuccessResponseFragment.Guest
            }

            /// Commerce.GuestList.CreateGuestList.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaCommerceCreateGuestListMutation.Data.Commerce.GuestList.CreateGuestList
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaDttResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaCommerceCreateGuestListMutation.Data.Commerce.GuestList.CreateGuestList.self,
                IOSChinaCommerceCreateGuestListMutation.Data.Commerce.GuestList.CreateGuestList.AsResponseStatus.self,
                IOSChinaDttResponseStatusFragment.self
              ] }

              /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
              public var code: String { __data["code"] }
              /// httpStatus code like 422
              public var httpStatus: Int? { __data["httpStatus"] }
              /// Errors from MGP domain services
              public var errors: [Error_SelectionSet]? { __data["errors"] }
              /// DTT warnings
              public var warnings: [Warning]? { __data["warnings"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaDttResponseStatusFragment: IOSChinaDttResponseStatusFragment { _toFragment() }
              }

              public init(
                __typename: String,
                code: String,
                httpStatus: Int? = nil,
                errors: [Error_SelectionSet]? = nil,
                warnings: [Warning]? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": __typename,
                  "code": code,
                  "httpStatus": httpStatus,
                  "errors": errors._fieldData,
                  "warnings": warnings._fieldData,
                ])
              }

              public typealias Error_SelectionSet = IOSChinaDttResponseStatusFragment.Error_SelectionSet

              public typealias Warning = IOSChinaDttResponseStatusFragment.Warning
            }
          }
        }
      }
    }
  }

}
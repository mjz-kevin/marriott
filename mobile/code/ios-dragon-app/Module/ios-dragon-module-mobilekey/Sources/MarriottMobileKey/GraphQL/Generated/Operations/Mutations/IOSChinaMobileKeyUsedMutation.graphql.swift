// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  struct IOSChinaMobileKeyUsedMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMobileKeyUsedMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMobileKeyUsedMutation($input: HotelOpsUpdateDigitalKeyUsedInput!) { hotelOperations { __typename guestServices { __typename updateDigitalKeyUsed(input: $input) { __typename ...iOSChinaMobileKeyResponseStatusFragment ... on HotelOpsUpdateDigitalKeyUsedErrors { responseErrors: errors { __typename ...iOSChinaMobileKeyResponseStatusFragment } } } } } }"#,
        fragments: [IOSChinaMobileKeyResponseStatusFragment.self]
      ))

    public var input: HotelOpsUpdateDigitalKeyUsedInput

    public init(input: HotelOpsUpdateDigitalKeyUsedInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: MobileKeyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("hotelOperations", HotelOperations.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMobileKeyUsedMutation.Data.self
      ] }

      /// Namespace for the hotel operations department queries
      public var hotelOperations: HotelOperations { __data["hotelOperations"] }

      public init(
        hotelOperations: HotelOperations
      ) {
        self.init(unsafelyWithData: [
          "__typename": MobileKeyUXLGraph.Objects.Mutation.typename,
          "hotelOperations": hotelOperations._fieldData,
        ])
      }

      /// HotelOperations
      ///
      /// Parent Type: `HotelOperationsMutation`
      public struct HotelOperations: MobileKeyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOperationsMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("guestServices", GuestServices.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMobileKeyUsedMutation.Data.HotelOperations.self
        ] }

        /// Namespace for the guest services queries
        public var guestServices: GuestServices { __data["guestServices"] }

        public init(
          guestServices: GuestServices
        ) {
          self.init(unsafelyWithData: [
            "__typename": MobileKeyUXLGraph.Objects.HotelOperationsMutation.typename,
            "guestServices": guestServices._fieldData,
          ])
        }

        /// HotelOperations.GuestServices
        ///
        /// Parent Type: `GuestServicesMutation`
        public struct GuestServices: MobileKeyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.GuestServicesMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("updateDigitalKeyUsed", UpdateDigitalKeyUsed.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMobileKeyUsedMutation.Data.HotelOperations.GuestServices.self
          ] }

          /// This mutation initiates updates for a digital key used during a guest stay.
          public var updateDigitalKeyUsed: UpdateDigitalKeyUsed { __data["updateDigitalKeyUsed"] }

          public init(
            updateDigitalKeyUsed: UpdateDigitalKeyUsed
          ) {
            self.init(unsafelyWithData: [
              "__typename": MobileKeyUXLGraph.Objects.GuestServicesMutation.typename,
              "updateDigitalKeyUsed": updateDigitalKeyUsed._fieldData,
            ])
          }

          /// HotelOperations.GuestServices.UpdateDigitalKeyUsed
          ///
          /// Parent Type: `HotelOpsUpdateDigitalKeyUsedResponse`
          public struct UpdateDigitalKeyUsed: MobileKeyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Unions.HotelOpsUpdateDigitalKeyUsedResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsResponseStatus.self),
              .inlineFragment(AsHotelOpsUpdateDigitalKeyUsedErrors.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMobileKeyUsedMutation.Data.HotelOperations.GuestServices.UpdateDigitalKeyUsed.self
            ] }

            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }
            public var asHotelOpsUpdateDigitalKeyUsedErrors: AsHotelOpsUpdateDigitalKeyUsedErrors? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// HotelOperations.GuestServices.UpdateDigitalKeyUsed.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: MobileKeyUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaMobileKeyUsedMutation.Data.HotelOperations.GuestServices.UpdateDigitalKeyUsed
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaMobileKeyResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMobileKeyUsedMutation.Data.HotelOperations.GuestServices.UpdateDigitalKeyUsed.self,
                IOSChinaMobileKeyUsedMutation.Data.HotelOperations.GuestServices.UpdateDigitalKeyUsed.AsResponseStatus.self,
                IOSChinaMobileKeyResponseStatusFragment.self
              ] }

              /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
              public var code: String { __data["code"] }
              /// httpStatus code like 422
              public var httpStatus: Int? { __data["httpStatus"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaMobileKeyResponseStatusFragment: IOSChinaMobileKeyResponseStatusFragment { _toFragment() }
              }

              public init(
                __typename: String,
                code: String,
                httpStatus: Int? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": __typename,
                  "code": code,
                  "httpStatus": httpStatus,
                ])
              }
            }

            /// HotelOperations.GuestServices.UpdateDigitalKeyUsed.AsHotelOpsUpdateDigitalKeyUsedErrors
            ///
            /// Parent Type: `HotelOpsUpdateDigitalKeyUsedErrors`
            public struct AsHotelOpsUpdateDigitalKeyUsedErrors: MobileKeyUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaMobileKeyUsedMutation.Data.HotelOperations.GuestServices.UpdateDigitalKeyUsed
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOpsUpdateDigitalKeyUsedErrors }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("errors", alias: "responseErrors", [ResponseError].self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMobileKeyUsedMutation.Data.HotelOperations.GuestServices.UpdateDigitalKeyUsed.self,
                IOSChinaMobileKeyUsedMutation.Data.HotelOperations.GuestServices.UpdateDigitalKeyUsed.AsHotelOpsUpdateDigitalKeyUsedErrors.self
              ] }

              public var responseErrors: [ResponseError] { __data["responseErrors"] }

              public init(
                responseErrors: [ResponseError]
              ) {
                self.init(unsafelyWithData: [
                  "__typename": MobileKeyUXLGraph.Objects.HotelOpsUpdateDigitalKeyUsedErrors.typename,
                  "responseErrors": responseErrors._fieldData,
                ])
              }

              /// HotelOperations.GuestServices.UpdateDigitalKeyUsed.AsHotelOpsUpdateDigitalKeyUsedErrors.ResponseError
              ///
              /// Parent Type: `ResponseError`
              public struct ResponseError: MobileKeyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.ResponseError }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .fragment(IOSChinaMobileKeyResponseStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaMobileKeyUsedMutation.Data.HotelOperations.GuestServices.UpdateDigitalKeyUsed.AsHotelOpsUpdateDigitalKeyUsedErrors.ResponseError.self,
                  IOSChinaMobileKeyResponseStatusFragment.self
                ] }

                /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
                public var code: String { __data["code"] }
                /// httpStatus code like 422
                public var httpStatus: Int? { __data["httpStatus"] }

                public struct Fragments: FragmentContainer {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public var iOSChinaMobileKeyResponseStatusFragment: IOSChinaMobileKeyResponseStatusFragment { _toFragment() }
                }

                public init(
                  code: String,
                  httpStatus: Int? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": MobileKeyUXLGraph.Objects.ResponseError.typename,
                    "code": code,
                    "httpStatus": httpStatus,
                  ])
                }
              }
            }
          }
        }
      }
    }
  }

}
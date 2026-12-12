// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension HarnessAppGraph {
  struct HarnessAppCheckInMutation: GraphQLMutation {
    public static let operationName: String = "harnessAppCheckIn"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation harnessAppCheckIn($input: HotelOpsCreateDigitalCheckInInput!) { hotelOperations { __typename guestServices { __typename createDigitalCheckIn(input: $input) { __typename ...DigitalCheckInFragment ...CheckInErrorsFragment } } } }"#,
        fragments: [CheckInErrorsFragment.self, DigitalCheckInFragment.self, StayFragment.self]
      ))

    public var input: HotelOpsCreateDigitalCheckInInput

    public init(input: HotelOpsCreateDigitalCheckInInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: HarnessAppGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("hotelOperations", HotelOperations.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        HarnessAppCheckInMutation.Data.self
      ] }

      /// Namespace for the hotel operations department queries
      public var hotelOperations: HotelOperations { __data["hotelOperations"] }

      public init(
        hotelOperations: HotelOperations
      ) {
        self.init(unsafelyWithData: [
          "__typename": HarnessAppGraph.Objects.Mutation.typename,
          "hotelOperations": hotelOperations._fieldData,
        ])
      }

      /// HotelOperations
      ///
      /// Parent Type: `HotelOperationsMutation`
      public struct HotelOperations: HarnessAppGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOperationsMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("guestServices", GuestServices.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          HarnessAppCheckInMutation.Data.HotelOperations.self
        ] }

        /// Namespace for the guest services queries
        public var guestServices: GuestServices { __data["guestServices"] }

        public init(
          guestServices: GuestServices
        ) {
          self.init(unsafelyWithData: [
            "__typename": HarnessAppGraph.Objects.HotelOperationsMutation.typename,
            "guestServices": guestServices._fieldData,
          ])
        }

        /// HotelOperations.GuestServices
        ///
        /// Parent Type: `GuestServicesMutation`
        public struct GuestServices: HarnessAppGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.GuestServicesMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("createDigitalCheckIn", CreateDigitalCheckIn.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            HarnessAppCheckInMutation.Data.HotelOperations.GuestServices.self
          ] }

          /// Mutation operation to request digital check-in
          public var createDigitalCheckIn: CreateDigitalCheckIn { __data["createDigitalCheckIn"] }

          public init(
            createDigitalCheckIn: CreateDigitalCheckIn
          ) {
            self.init(unsafelyWithData: [
              "__typename": HarnessAppGraph.Objects.GuestServicesMutation.typename,
              "createDigitalCheckIn": createDigitalCheckIn._fieldData,
            ])
          }

          /// HotelOperations.GuestServices.CreateDigitalCheckIn
          ///
          /// Parent Type: `HotelOpsCreateDigitalCheckInResponse`
          public struct CreateDigitalCheckIn: HarnessAppGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Unions.HotelOpsCreateDigitalCheckInResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsHotelOpsCreateDigitalCheckIn.self),
              .inlineFragment(AsHotelOpsCreateDigitalCheckInResponseErrors.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              HarnessAppCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.self
            ] }

            public var asHotelOpsCreateDigitalCheckIn: AsHotelOpsCreateDigitalCheckIn? { _asInlineFragment() }
            public var asHotelOpsCreateDigitalCheckInResponseErrors: AsHotelOpsCreateDigitalCheckInResponseErrors? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckIn
            ///
            /// Parent Type: `HotelOpsCreateDigitalCheckIn`
            public struct AsHotelOpsCreateDigitalCheckIn: HarnessAppGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = HarnessAppCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckIn }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(DigitalCheckInFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                HarnessAppCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.self,
                HarnessAppCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckIn.self,
                DigitalCheckInFragment.self
              ] }

              /// Composite key for the hotel stay
              public var key: Key { __data["key"] }
              /// Stay (trips) associated with the order
              public var stay: Stay { __data["stay"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var digitalCheckInFragment: DigitalCheckInFragment { _toFragment() }
              }

              public init(
                key: Key,
                stay: Stay
              ) {
                self.init(unsafelyWithData: [
                  "__typename": HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckIn.typename,
                  "key": key._fieldData,
                  "stay": stay._fieldData,
                ])
              }

              public typealias Key = DigitalCheckInFragment.Key

              public typealias Stay = DigitalCheckInFragment.Stay
            }

            /// HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors
            ///
            /// Parent Type: `HotelOpsCreateDigitalCheckInResponseErrors`
            public struct AsHotelOpsCreateDigitalCheckInResponseErrors: HarnessAppGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = HarnessAppCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckInResponseErrors }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(CheckInErrorsFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                HarnessAppCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.self,
                HarnessAppCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors.self,
                CheckInErrorsFragment.self
              ] }

              public var errors: [Error_SelectionSet] { __data["errors"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var checkInErrorsFragment: CheckInErrorsFragment { _toFragment() }
              }

              public init(
                errors: [Error_SelectionSet]
              ) {
                self.init(unsafelyWithData: [
                  "__typename": HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckInResponseErrors.typename,
                  "errors": errors._fieldData,
                ])
              }

              public typealias Error_SelectionSet = CheckInErrorsFragment.Error_SelectionSet
            }
          }
        }
      }
    }
  }

}
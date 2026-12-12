// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceCreateGuestListSuccessResponseFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceCreateGuestListSuccessResponseFragment on CommerceCreateGuestListSuccessResponse { __typename guests { __typename ...iOSChinaCommerceCreateGuestInfoFragment ...iOSChinaDttResponseStatusFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCreateGuestListSuccessResponse }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("guests", [Guest].self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommerceCreateGuestListSuccessResponseFragment.self
    ] }

    public var guests: [Guest] { __data["guests"] }

    public init(
      guests: [Guest]
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.CommerceCreateGuestListSuccessResponse.typename,
        "guests": guests._fieldData,
      ])
    }

    /// Guest
    ///
    /// Parent Type: `CommerceCreateGuestResponse`
    public struct Guest: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceCreateGuestResponse }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCommerceCreateGuestInfo.self),
        .inlineFragment(AsResponseStatus.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCreateGuestListSuccessResponseFragment.Guest.self
      ] }

      public var asCommerceCreateGuestInfo: AsCommerceCreateGuestInfo? { _asInlineFragment() }
      public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Guest.AsCommerceCreateGuestInfo
      ///
      /// Parent Type: `CommerceCreateGuestInfo`
      public struct AsCommerceCreateGuestInfo: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaCommerceCreateGuestListSuccessResponseFragment.Guest
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCreateGuestInfo }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaCommerceCreateGuestInfoFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCreateGuestListSuccessResponseFragment.Guest.self,
          IOSChinaCommerceCreateGuestListSuccessResponseFragment.Guest.AsCommerceCreateGuestInfo.self,
          IOSChinaCommerceCreateGuestInfoFragment.self
        ] }

        /// Information about a guest
        public var guest: Guest? { __data["guest"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaCommerceCreateGuestInfoFragment: IOSChinaCommerceCreateGuestInfoFragment { _toFragment() }
        }

        public init(
          guest: Guest? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceCreateGuestInfo.typename,
            "guest": guest._fieldData,
          ])
        }

        public typealias Guest = IOSChinaCommerceCreateGuestInfoFragment.Guest
      }

      /// Guest.AsResponseStatus
      ///
      /// Parent Type: `ResponseStatus`
      public struct AsResponseStatus: BookingUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaCommerceCreateGuestListSuccessResponseFragment.Guest
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaDttResponseStatusFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCreateGuestListSuccessResponseFragment.Guest.self,
          IOSChinaCommerceCreateGuestListSuccessResponseFragment.Guest.AsResponseStatus.self,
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
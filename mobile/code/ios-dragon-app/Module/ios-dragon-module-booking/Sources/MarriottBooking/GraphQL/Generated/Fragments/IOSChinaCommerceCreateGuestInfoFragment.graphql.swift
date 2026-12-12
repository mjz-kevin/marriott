// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceCreateGuestInfoFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceCreateGuestInfoFragment on CommerceCreateGuestInfo { __typename guest { __typename id } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCreateGuestInfo }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("guest", Guest?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommerceCreateGuestInfoFragment.self
    ] }

    /// Information about a guest
    public var guest: Guest? { __data["guest"] }

    public init(
      guest: Guest? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.CommerceCreateGuestInfo.typename,
        "guest": guest._fieldData,
      ])
    }

    /// Guest
    ///
    /// Parent Type: `CommerceGuestInfo`
    public struct Guest: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceGuestInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", BookingUXLGraph.ID.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCreateGuestInfoFragment.Guest.self
      ] }

      /// Identifier for this guest object
      public var id: BookingUXLGraph.ID { __data["id"] }

      public init(
        id: BookingUXLGraph.ID
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceGuestInfo.typename,
          "id": id,
        ])
      }
    }
  }

}
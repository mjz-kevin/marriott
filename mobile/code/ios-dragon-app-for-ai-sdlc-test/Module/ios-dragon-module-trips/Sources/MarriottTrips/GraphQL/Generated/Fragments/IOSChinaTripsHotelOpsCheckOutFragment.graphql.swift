// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsCheckOutFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsCheckOutFragment on HotelOpsCheckOut { __typename departureTime email { __typename address isTermsAndConditionsAccepted } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCheckOut }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("departureTime", TripsUXLGraph.Time?.self),
      .field("email", Email?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsCheckOutFragment.self
    ] }

    /// Departure time requested by guest in the format of HH:MM:SS (example: 12:01:30)
    public var departureTime: TripsUXLGraph.Time? { __data["departureTime"] }
    /// Email provided by guest during checkout
    public var email: Email? { __data["email"] }

    /// Email
    ///
    /// Parent Type: `HotelOpsStayEmail`
    public struct Email: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStayEmail }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("address", String?.self),
        .field("isTermsAndConditionsAccepted", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsCheckOutFragment.Email.self
      ] }

      /// Guest Email address
      public var address: String? { __data["address"] }
      /// Indicator if the user has accepted the terms and conditions for sharing email address
      public var isTermsAndConditionsAccepted: Bool? { __data["isTermsAndConditionsAccepted"] }
    }
  }

}
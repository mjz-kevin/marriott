// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment on HotelRoomTermsAndConditionsPolicyDescription { __typename locale { __typename countryCode languageCode } text type }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsPolicyDescription }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("locale", Locale?.self),
      .field("text", [String].self),
      .field("type", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.self
    ] }

    /// Country code and language of the description
    public var locale: Locale? { __data["locale"] }
    /// Multi-line description text
    public var text: [String] { __data["text"] }
    /// Type of description (for example: Overview)
    public var type: String? { __data["type"] }

    /// Locale
    ///
    /// Parent Type: `Locale`
    public struct Locale: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Locale }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("countryCode", String?.self),
        .field("languageCode", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.Locale.self
      ] }

      /// Country code. 2 chars. For e.g. US
      public var countryCode: String? { __data["countryCode"] }
      /// Language code. 2 chars. For e.g. en
      public var languageCode: String? { __data["languageCode"] }
    }
  }

}
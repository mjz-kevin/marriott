// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment on HotelRoomTermsAndConditionsPolicyDescription { __typename locale { __typename ...iOSChinaLocaleFragment } text type }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsPolicyDescription }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("locale", Locale?.self),
      .field("text", [String].self),
      .field("type", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment.self
    ] }

    /// Country code and language of the description
    public var locale: Locale? { __data["locale"] }
    /// Multi-line description text
    public var text: [String] { __data["text"] }
    /// Type of description (for example: Overview)
    public var type: String? { __data["type"] }

    public init(
      locale: Locale? = nil,
      text: [String],
      type: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsPolicyDescription.typename,
        "locale": locale._fieldData,
        "text": text,
        "type": type,
      ])
    }

    /// Locale
    ///
    /// Parent Type: `Locale`
    public struct Locale: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Locale }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaLocaleFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment.Locale.self,
        IOSChinaLocaleFragment.self
      ] }

      /// Country code. 2 chars. For e.g. US
      public var countryCode: String? { __data["countryCode"] }
      /// Language code. 2 chars. For e.g. en
      public var languageCode: String? { __data["languageCode"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaLocaleFragment: IOSChinaLocaleFragment { _toFragment() }
      }

      public init(
        countryCode: String? = nil,
        languageCode: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Locale.typename,
          "countryCode": countryCode,
          "languageCode": languageCode,
        ])
      }
    }
  }

}
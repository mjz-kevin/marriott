// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaLocaleFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaLocaleFragment on Locale { __typename countryCode languageCode }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Locale }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("countryCode", String?.self),
      .field("languageCode", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaLocaleFragment.self
    ] }

    /// Country code. 2 chars. For e.g. US
    public var countryCode: String? { __data["countryCode"] }
    /// Language code. 2 chars. For e.g. en
    public var languageCode: String? { __data["languageCode"] }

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
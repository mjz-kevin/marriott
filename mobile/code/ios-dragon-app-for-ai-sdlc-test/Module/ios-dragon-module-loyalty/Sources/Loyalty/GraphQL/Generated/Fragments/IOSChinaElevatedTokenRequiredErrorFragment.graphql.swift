// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaElevatedTokenRequiredErrorFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaElevatedTokenRequiredErrorFragment on ElevatedTokenRequiredError { __typename emailAddress mfaOptions phones { __typename number { __typename countryCode original international national display areaCityCode extension number } type { __typename code } } sessionId }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ElevatedTokenRequiredError }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("emailAddress", String?.self),
      .field("mfaOptions", [String?]?.self),
      .field("phones", [Phone?]?.self),
      .field("sessionId", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaElevatedTokenRequiredErrorFragment.self
    ] }

    /// Customer mailAddress
    public var emailAddress: String? { __data["emailAddress"] }
    /// Type of credentials for authentication
    public var mfaOptions: [String?]? { __data["mfaOptions"] }
    /// Customer Phone Numbers
    public var phones: [Phone?]? { __data["phones"] }
    /// Session id
    public var sessionId: String? { __data["sessionId"] }

    /// Phone
    ///
    /// Parent Type: `Phone`
    public struct Phone: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Phone }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("number", Number?.self),
        .field("type", Type_SelectionSet?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaElevatedTokenRequiredErrorFragment.Phone.self
      ] }

      /// Phone number
      public var number: Number? { __data["number"] }
      /// Type of phone number
      public var type: Type_SelectionSet? { __data["type"] }

      /// Phone.Number
      ///
      /// Parent Type: `PhoneNumber`
      public struct Number: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PhoneNumber }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("countryCode", String?.self),
          .field("original", String?.self),
          .field("international", String?.self),
          .field("national", String?.self),
          .field("display", String?.self),
          .field("areaCityCode", String?.self),
          .field("extension", String?.self),
          .field("number", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaElevatedTokenRequiredErrorFragment.Phone.Number.self
        ] }

        /// Country calling code, like +1 for US, +91 for IN
        public var countryCode: String? { __data["countryCode"] }
        /// Original Phone number
        public var original: String? { __data["original"] }
        /// Phone number in international format
        public var international: String? { __data["international"] }
        /// Phone number in national format
        public var national: String? { __data["national"] }
        /// Phone number in a format to be displayed on screen
        public var display: String? { __data["display"] }
        /// area city code for the number
        public var areaCityCode: String? { __data["areaCityCode"] }
        /// extension code for the number
        public var `extension`: String? { __data["extension"] }
        /// number without countrycode, area city code and extention
        public var number: String? { __data["number"] }
      }

      /// Phone.Type_SelectionSet
      ///
      /// Parent Type: `PhoneLookup`
      public struct Type_SelectionSet: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PhoneLookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaElevatedTokenRequiredErrorFragment.Phone.Type_SelectionSet.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
      }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaUXLElevatedTokenRequiredErrorFragment: UXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaUXLElevatedTokenRequiredErrorFragment on ElevatedTokenRequiredError { __typename emailAddress mfaOptions phones { __typename number { __typename countryCode original international national display areaCityCode extension number } type { __typename code } } sessionId }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.ElevatedTokenRequiredError }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("emailAddress", String?.self),
      .field("mfaOptions", [String?]?.self),
      .field("phones", [Phone?]?.self),
      .field("sessionId", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaUXLElevatedTokenRequiredErrorFragment.self
    ] }

    /// Customer mailAddress
    public var emailAddress: String? { __data["emailAddress"] }
    /// Type of credentials for authentication
    public var mfaOptions: [String?]? { __data["mfaOptions"] }
    /// Customer Phone Numbers
    public var phones: [Phone?]? { __data["phones"] }
    /// Session id
    public var sessionId: String? { __data["sessionId"] }

    public init(
      emailAddress: String? = nil,
      mfaOptions: [String?]? = nil,
      phones: [Phone?]? = nil,
      sessionId: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": UXLGraph.Objects.ElevatedTokenRequiredError.typename,
        "emailAddress": emailAddress,
        "mfaOptions": mfaOptions,
        "phones": phones._fieldData,
        "sessionId": sessionId,
      ])
    }

    /// Phone
    ///
    /// Parent Type: `Phone`
    nonisolated public struct Phone: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Phone }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("number", Number?.self),
        .field("type", Type_SelectionSet?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUXLElevatedTokenRequiredErrorFragment.Phone.self
      ] }

      /// Phone number
      public var number: Number? { __data["number"] }
      /// Type of phone number
      public var type: Type_SelectionSet? { __data["type"] }

      public init(
        number: Number? = nil,
        type: Type_SelectionSet? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Phone.typename,
          "number": number._fieldData,
          "type": type._fieldData,
        ])
      }

      /// Phone.Number
      ///
      /// Parent Type: `PhoneNumber`
      nonisolated public struct Number: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.PhoneNumber }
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
          IOSChinaUXLElevatedTokenRequiredErrorFragment.Phone.Number.self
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

        public init(
          countryCode: String? = nil,
          original: String? = nil,
          international: String? = nil,
          national: String? = nil,
          display: String? = nil,
          areaCityCode: String? = nil,
          `extension` _extension: String? = nil,
          number: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.PhoneNumber.typename,
            "countryCode": countryCode,
            "original": original,
            "international": international,
            "national": national,
            "display": display,
            "areaCityCode": areaCityCode,
            "extension": _extension,
            "number": number,
          ])
        }
      }

      /// Phone.Type_SelectionSet
      ///
      /// Parent Type: `PhoneLookup`
      nonisolated public struct Type_SelectionSet: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.PhoneLookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUXLElevatedTokenRequiredErrorFragment.Phone.Type_SelectionSet.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }

        public init(
          code: String
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.PhoneLookup.typename,
            "code": code,
          ])
        }
      }
    }
  }

}
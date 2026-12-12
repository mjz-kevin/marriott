// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaTransliterateQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaTransliterateQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaTransliterateQuery($input: TransliterateInput) { transliterate(input: $input) { __typename sourceLanguage targetLanguage transliteratedText } }"#
      ))

    public var input: GraphQLNullable<TransliterateInput>

    public init(input: GraphQLNullable<TransliterateInput>) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("transliterate", Transliterate?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTransliterateQuery.Data.self
      ] }

      /// Maps text from one language to the closest corresponding text of another language
      public var transliterate: Transliterate? { __data["transliterate"] }

      public init(
        transliterate: Transliterate? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "transliterate": transliterate._fieldData,
        ])
      }

      /// Transliterate
      ///
      /// Parent Type: `TransliterateResponse`
      nonisolated public struct Transliterate: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.TransliterateResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("sourceLanguage", GraphQLEnum<UXLGraph.TransliterateSourceLanguage>?.self),
          .field("targetLanguage", GraphQLEnum<UXLGraph.TransliterateTargetLanguage>?.self),
          .field("transliteratedText", [String?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTransliterateQuery.Data.Transliterate.self
        ] }

        /// Language of text to map from
        public var sourceLanguage: GraphQLEnum<UXLGraph.TransliterateSourceLanguage>? { __data["sourceLanguage"] }
        /// Language to map to
        public var targetLanguage: GraphQLEnum<UXLGraph.TransliterateTargetLanguage>? { __data["targetLanguage"] }
        /// Text that has been transliterated
        public var transliteratedText: [String?]? { __data["transliteratedText"] }

        public init(
          sourceLanguage: GraphQLEnum<UXLGraph.TransliterateSourceLanguage>? = nil,
          targetLanguage: GraphQLEnum<UXLGraph.TransliterateTargetLanguage>? = nil,
          transliteratedText: [String?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.TransliterateResponse.typename,
            "sourceLanguage": sourceLanguage,
            "targetLanguage": targetLanguage,
            "transliteratedText": transliteratedText,
          ])
        }
      }
    }
  }

}
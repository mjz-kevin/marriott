// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Describes what language to map from and map to and the text to be transliterated
  nonisolated struct TransliterateInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      sourceLanguage: GraphQLEnum<TransliterateSourceLanguage>,
      targetLanguage: GraphQLEnum<TransliterateTargetLanguage>,
      sourceText: [String]
    ) {
      __data = InputDict([
        "sourceLanguage": sourceLanguage,
        "targetLanguage": targetLanguage,
        "sourceText": sourceText
      ])
    }

    /// Language of text to map from
    public var sourceLanguage: GraphQLEnum<TransliterateSourceLanguage> {
      get { __data["sourceLanguage"] }
      set { __data["sourceLanguage"] = newValue }
    }

    /// Language to map to
    public var targetLanguage: GraphQLEnum<TransliterateTargetLanguage> {
      get { __data["targetLanguage"] }
      set { __data["targetLanguage"] = newValue }
    }

    /// List of text in the source language to be mapped to target language
    public var sourceText: [String] {
      get { __data["sourceText"] }
      set { __data["sourceText"] = newValue }
    }
  }

}
// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class TransliterateResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.TransliterateResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<TransliterateResponse>>

  public struct MockFields: Sendable {
    @Field<GraphQLEnum<UXLGraph.TransliterateSourceLanguage>>("sourceLanguage") public var sourceLanguage
    @Field<GraphQLEnum<UXLGraph.TransliterateTargetLanguage>>("targetLanguage") public var targetLanguage
    @Field<[String?]>("transliteratedText") public var transliteratedText
  }
}

public extension Mock where O == TransliterateResponse {
  convenience init(
    sourceLanguage: GraphQLEnum<UXLGraph.TransliterateSourceLanguage>? = nil,
    targetLanguage: GraphQLEnum<UXLGraph.TransliterateTargetLanguage>? = nil,
    transliteratedText: [String?]? = nil
  ) {
    self.init()
    _setScalar(sourceLanguage, for: \.sourceLanguage)
    _setScalar(targetLanguage, for: \.targetLanguage)
    _setScalarList(transliteratedText, for: \.transliteratedText)
  }
}

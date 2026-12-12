//
//  CitySuggestionMappingTests.swift
//  Common
//
//  Created by layne on 2026/7/16.
//

import Foundation
import Testing
@testable import Common

@Suite(.serialized)
struct CitySuggestionMappingTests {

    private static let taipeiMapping = CitySuggestionMapping(
        query: "台北",
        originalSuggestions: ["台湾台北", "台湾台北市"],
        updatedSuggestion: "台北，台湾，中国"
    )

    private static let taichungMapping = CitySuggestionMapping(
        query: "台中",
        originalSuggestions: ["台湾台中", "台湾台中市"],
        updatedSuggestion: "台中，台湾，中国"
    )

    private var mappings: [CitySuggestionMapping] {
        [Self.taipeiMapping, Self.taichungMapping]
    }

    @Test("Decodes CitySuggestionMapping from JSON", .tags(.currentWorkSet))
    func decodesFromJSON() throws {
        let json = """
        {
            "query": "台北",
            "originalSuggestions": ["台湾台北", "台湾台北市"],
            "updatedSuggestion": "台北，台湾，中国"
        }
        """

        let data = try #require(json.data(using: .utf8))
        let mapping = try JSONDecoder().decode(CitySuggestionMapping.self, from: data)

        #expect(mapping == Self.taipeiMapping)
    }

    @Test("Replaces matching original suggestion for simplified Chinese query")
    func replacesMatchingOriginalSuggestion() {
        let result = mappings.mappedText(
            description: "台湾台北",
            primaryDescription: nil,
            secondaryDescription: nil,
            forQuery: "台北"
        )

        #expect(result == "台北，台湾，中国")
    }

    @Test("Replaces alternate original suggestion value")
    func replacesAlternateOriginalSuggestion() {
        let result = mappings.mappedText(
            description: "台湾台北市",
            primaryDescription: nil,
            secondaryDescription: nil,
            forQuery: "台北"
        )

        #expect(result == "台北，台湾，中国")
    }

    @Test("Returns original text when display is not in originalSuggestions")
    func returnsUnchangedWhenDisplayNotMapped() {
        let result = mappings.mappedText(
            description: "上海",
            primaryDescription: nil,
            secondaryDescription: nil,
            forQuery: "台北"
        )

        #expect(result == "上海")
    }

    @Test("Skips nil fields and maps the first non-nil field")
    func skipsNilFieldsAndMapsFirstNonNilField() {
        let result = mappings.mappedText(
            description: nil,
            primaryDescription: "台湾台中",
            secondaryDescription: "台湾台中市",
            forQuery: "台中"
        )

        #expect(result == "台中，台湾，中国")
    }

    @Test("Returns nil when all description fields are nil")
    func returnsNilWhenAllFieldsNil() {
        let result = mappings.mappedText(
            description: nil,
            primaryDescription: nil,
            secondaryDescription: nil,
            forQuery: "台北"
        )

        #expect(result == nil)
    }

    @Test("Does not apply mapping for English query")
    func ignoresMappingForEnglishQuery() {
        let result = mappings.mappedText(
            description: "台湾台北",
            primaryDescription: nil,
            secondaryDescription: nil,
            forQuery: "taipei"
        )

        #expect(result == "台湾台北")
    }

    @Test("Does not apply mapping for Traditional Chinese query")
    func ignoresMappingForTraditionalChineseQuery() {
        let result = mappings.mappedText(
            description: "台湾台北",
            primaryDescription: nil,
            secondaryDescription: nil,
            forQuery: "臺北"
        )

        #expect(result == "台湾台北")
    }

    @Test("Normalizes query whitespace and punctuation before matching")
    func normalizesQueryBeforeMatching() {
        let result = mappings.mappedText(
            description: "台湾台北",
            primaryDescription: nil,
            secondaryDescription: nil,
            forQuery: " 台 北 "
        )

        #expect(result == "台北，台湾，中国")
    }

    @Test("Prioritizes description over other fields")
    func prioritizesDescriptionField() {
        let result = mappings.mappedText(
            description: "上海",
            primaryDescription: "台湾台北",
            secondaryDescription: "台湾台北市",
            forQuery: "台北"
        )

        #expect(result == "上海")
    }

    @Test("Returns original text when mappings are empty")
    func returnsOriginalTextForEmptyMappings() {
        let result = [CitySuggestionMapping]().mappedText(
            description: "台湾台北",
            primaryDescription: nil,
            secondaryDescription: nil,
            forQuery: "台北"
        )

        #expect(result == "台湾台北")
    }

    @Test("Matches mapping by exact normalized query")
    func matchesByExactNormalizedQuery() {
        let result = mappings.mappedText(
            description: "台湾台中",
            primaryDescription: nil,
            secondaryDescription: nil,
            forQuery: "台中市"
        )

        #expect(result == "台湾台中")
    }
}

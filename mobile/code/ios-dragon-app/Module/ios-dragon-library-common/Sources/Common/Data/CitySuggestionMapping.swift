//
//  CitySuggestionMapping.swift
//  Common
//
//  Created by layne on 2026/7/14.
//

import Foundation

public struct CitySuggestionMapping: Codable, Sendable, Equatable {
    public var query: String
    public var originalSuggestions: [String]
    public var updatedSuggestion: String

    public init(query: String, originalSuggestions: [String], updatedSuggestion: String) {
        self.query = query
        self.originalSuggestions = originalSuggestions
        self.updatedSuggestion = updatedSuggestion
    }
}

public extension Array where Element == CitySuggestionMapping {
    private func mappedDisplay(_ display: String?, forQuery query: String) -> String? {
        guard let display,
              let mapping = matchedMapping(forQuery: query),
              mapping.originalSuggestions.contains(display)
        else { return display }
        return mapping.updatedSuggestion
    }

    private func matchedMapping(forQuery query: String) -> CitySuggestionMapping? {
        let trimmedQuery = query.trimmingCharacters(in: .whitespacesAndNewlines)
        guard trimmedQuery.isSimplifiedChineseSearchInput else { return nil }
        let normalizedQuery = trimmedQuery.normalizedForKeywordMatch()
        return first { $0.query == normalizedQuery }
    }

    func mappedText(
        description: String?,
        primaryDescription: String?,
        secondaryDescription: String?,
        forQuery query: String
    ) -> String? {
        for field in [description, primaryDescription, secondaryDescription] {
            if let field {
                return mappedDisplay(field, forQuery: query)
            }
        }
        return nil
    }
}

//
//  SearchCriteriaEnvironment.swift
//  CommonData
//
//  Created by Nobel on 2026/1/26.
//

import Foundation

@Observable
public final class SearchCriteriaEnvironment {
    public var searchCriteria: NewSearchCriteria
    public var displayedLabel: String?
    public enum Kind {
        case organic
        case nonOrganic
    }
    public var kind: Kind = .organic
    
    public init(
        searchCriteria: NewSearchCriteria = .shanghai,
        displayedLabel: String? = nil,
        kind: Kind = .organic
    ) {
        self.searchCriteria = searchCriteria
        self.displayedLabel = displayedLabel
        self.kind = kind
    }
}

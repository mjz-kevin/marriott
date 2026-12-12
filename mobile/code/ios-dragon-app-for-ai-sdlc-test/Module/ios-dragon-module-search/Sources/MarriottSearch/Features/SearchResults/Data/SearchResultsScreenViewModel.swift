//
//  File.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/22.
//

import SwiftUI
import Observation
import SwiftData
import CommonData

extension SearchResults {
    @Observable
    class ViewModel {
        enum DataState: Equatable {
            case initial
            case loading
            case success([Item])
            case failed(Error)
            case reload
            
            var isSuccess: Bool {
                if case .success = self {
                    return true
                } else {
                    return false
                }
            }
            
            static func == (lhs: DataState, rhs: DataState) -> Bool {
                switch (lhs, rhs) {
                case (.initial, .initial):
                    return true
                case (.loading, .loading):
                    return true
                case (.success(let leftItems), .success(let rightItems)):
                    return leftItems == rightItems
                case (.failed(let leftError), .failed(let rightError)):
                    return leftError.localizedDescription == rightError.localizedDescription
                case (.reload, .reload):
                    return true
                default:
                    return false
                }
            }
        }
        var dataState: DataState = .initial
        
        var filterOption = FilterOption()
        
        var displayItems: [Item]?
        
        @MainActor
        func setDisplayItems(_ items: [Item], searchCriteria: NewSearchCriteria, properties: [Property]) {
            displayItems = items
                .filtered(by: filterOption, and: searchCriteria, with: properties)
                .sorted(by: searchCriteria, with: properties)
        }
        
        @MainActor
        func syncPetsFacet(with searchCriteria: NewSearchCriteria) {
            let synced = filterOption.applyingPetsRule(from: searchCriteria)
            if synced != filterOption {
                filterOption = synced
            }
        }
        
        enum ScrollPosition: Equatable {
            case positionedByUser
            case map
            case list
            case loading
            case error
        }
        var scrollPosition: ScrollPosition = .loading
        
        struct ViewHeights: Equatable {
            var header = 0.0
            var listHeader = 0.0
            var listLoyaltyInfo = 0.0
            var listCard = 0.0
        }
        var viewHeights = ViewHeights()
        
        var isToggleCriteriaSheet: Bool = false
        var selectedPropertyId: String? = nil
    }
}

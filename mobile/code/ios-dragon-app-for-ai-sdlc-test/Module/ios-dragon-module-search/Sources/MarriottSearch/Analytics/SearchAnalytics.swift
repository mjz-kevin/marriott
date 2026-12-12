//
//  SearchAnalytics.swift
//  MarriottSearch
//
//  Created by Alan Downs on 11/20/25.
//

import Common
import SwiftUI

extension AnalyticsIdentifier {
    static let AAnalyticsBookWithPoints: AnalyticsIdentifier = "mhr.bookWithPoints"
    static let AAnalyticsFlexibleDates: AnalyticsIdentifier = "mhr.flexibleDatesCheckbox"
    static let AAnalyticsSearchType: AnalyticsIdentifier = "mhr.search.type"
    static let AAnalyticsRibbonType: AnalyticsIdentifier = "mhr.ribbonType"
    static let AAnalyticsSearchFilterSelection: AnalyticsIdentifier = "mhr.search.filterSelection"
    static let AAnalyticsSearchTaxesAndFeesToggle: AnalyticsIdentifier = "mhr.taxesAndFeesToggle"
}

struct SearchAnalytics {
    private init() {}
}

extension EnvironmentValues {
    // Defaults to empty string, should be injected in every use case.
    @Entry var searchTrackingSource: String = ""
}

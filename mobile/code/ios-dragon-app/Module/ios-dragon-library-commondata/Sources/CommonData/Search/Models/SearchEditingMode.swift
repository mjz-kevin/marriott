//
//  SearchEditingMode.swift
//  CommonData
//
//  Created by Mark on 2026/1/4.
//

import SwiftUI


public enum SearchEditingMode: Sendable {
    case newSearch
    case modifyReservation
}

private struct SearchEditingModeKey: EnvironmentKey {
    static let defaultValue: SearchEditingMode = .newSearch
}

public extension EnvironmentValues {
    var searchEditingMode: SearchEditingMode {
        get { self[SearchEditingModeKey.self] }
        set { self[SearchEditingModeKey.self] = newValue }
    }
}

//
//  ImageManagerEnvironment.swift
//  CommonUI
//
//  Created by Paul Kim on 7/14/25.
//

import SwiftUI

// MARK: - Environment Key

private struct ImageManagerKey: EnvironmentKey {
    static let defaultValue: ImageManager? = nil
}

extension EnvironmentValues {
    public var imageManager: ImageManager? {
        get { self[ImageManagerKey.self] }
        set { self[ImageManagerKey.self] = newValue }
    }
}

// MARK: - View Modifier

extension View {
    public func imageManager(_ manager: ImageManager) -> some View {
        environment(\.imageManager, manager)
    }
}

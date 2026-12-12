//
//  File.swift
//  Common
//
//  Created by Sebastian Dombrowski on 9/23/25.
//

import Foundation
import SwiftUI

public extension EnvironmentValues {
    @Entry var deepLinkGenerator: DeepLinkGenerator = SimpleDeepLinkGenerator()
}

public extension View {
    func deepLinkGenerator(_ generator: DeepLinkGenerator) -> some View {
        environment(\.deepLinkGenerator, generator)
    }
}

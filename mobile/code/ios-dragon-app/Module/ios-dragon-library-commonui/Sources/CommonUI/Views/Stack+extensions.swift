//
//  VStack+extensions.swift
//  Common
//
//  Created by Bain Kennedy on 11/14/24.
//
import SwiftUI

public extension VStack {
    init(alignment: HorizontalAlignment = .center, space: SpaceToken, @ViewBuilder content: @escaping () -> Content) {
        self.init(alignment: alignment, spacing: space.size, content: content)
    }
}

public extension HStack {
    init(alignment: VerticalAlignment = .center, space: SpaceToken, @ViewBuilder content: @escaping () -> Content) {
        self.init(alignment: alignment, spacing: space.size, content: content)
    }
}

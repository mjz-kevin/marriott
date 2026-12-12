//
//  View+Extension.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 8/8/25.
//

import SwiftUI

extension View {
    @ViewBuilder
    func modifierIf<T: View>(_ condition: Bool, _ transform: (Self) -> T) -> some View {
        if condition {
            transform(self)
        } else {
            self
        }
    }
}

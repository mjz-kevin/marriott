//
//  Helpers.swift
//  MarriottTrips
//
//  Created by mai092 on 2025/4/25.
//

import SwiftUI
import CommonUI

public extension View {
    @ViewBuilder
    func `if`<T, Content: View>(
        _ value: T?,
        transform: (Self, T) -> Content
    ) -> some View {
        if let value = value {
            transform(self, value)
        } else {
            self
        }
    }
    
    @ViewBuilder
    func hiddenIf(_ condition: Bool) -> some View {
        if !condition {
            self
        }
    }
}

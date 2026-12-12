//
//  View+Additional.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/23.
//

import SwiftUI

extension View {
    func syncViewHeight(_ bindable: Binding<Double>) -> some View {
        onGeometryChange(for: Double.self) { proxy in
            proxy.size.height
        } action: { newValue in
            bindable.wrappedValue = newValue
        }
    }
}

//
//  ElevationButtonStyle.swift
//  MarriottTrips
//
//  Created by Paul Kim on 11/5/25.
//

import SwiftUI

struct ElevationButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
    }
    
}

extension ButtonStyle where Self == ScaleButtonStyle {
    static var elevation: Self { .init() }
}

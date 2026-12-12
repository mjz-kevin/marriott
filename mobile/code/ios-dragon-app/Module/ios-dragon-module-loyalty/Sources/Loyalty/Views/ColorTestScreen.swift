//
//  ColorTestScreen.swift
//  Loyalty
//
//  Created by James Kennedy on 5/22/25.
//

import SwiftUI
import CommonUI

struct ColorTestScreen: View {
    @Environment(\.colorTheme) var colorTheme
    
    
    @State var suite: Bool = false
    
    var body: some View {
        
        TrackableScrollView(title: "Filter") {
            VStack {
                SelectionChip("Suite".localizedStringResource, isSelected: $suite )
            }
        }
    }
}

#Preview("Color Test Screen", traits: .english, .loyalty) {
    NavigationStack {
        ColorTestScreen()
    }
}

#Preview("Color Test Screen - 中文", traits: .english, .loyalty) {
    NavigationStack {
        ColorTestScreen()
    }
}

//
//  ContentView.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 10/24/25.
//

import SwiftUI
import CommonUI

struct ContentView: View {
    @Environment(\.dismiss) var dismiss
    var body: some View {
        BonvoyNavigationStack {
            TrackableScrollView(title: .helloWorld) {
                EmptyView()
            }
            .toolbar {
                ToolbarItem(placement: .destructiveAction) {
                    Button {
                        dismiss()
                    } label: {
                        Image.icon(.system(type: .clear))
                    }
                }
            }
            
        }
        
    }
}

#Preview(traits: .chinese) {
    ContentView()
}

#Preview(traits: .english) {
    ContentView()
}

//
//  ContentView.swift
//  UXLHarnessApp
//
//  Created by Bain Kennedy on 12/9/24.
//

import SwiftUI
import UXL

struct ContentView: View {
    @Environment(AppState.self) var appState
    
    var body: some View {
        NavigationStack {
            HomeView()
                
        }
        .authEnvironment(appState.authEnvironment)
        .snackbarContainer()
    }
}

#Preview {
    ContentView()
}

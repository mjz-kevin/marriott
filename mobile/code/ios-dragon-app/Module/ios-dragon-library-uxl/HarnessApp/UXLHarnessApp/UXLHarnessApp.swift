//
//  UXLHarnessApp.swift
//  UXLHarnessApp
//
//  Created by Bain Kennedy on 12/9/24.
//

import SwiftUI
import UXL
import CommonUI

@main
struct UXLHarnessApp: App {
    
    @State var appState: AppState
    
    init() {
        do {
            Font.registerMarriottFonts()
            self.appState = try AppState(keychainStorage: true)
            
        } catch {
            fatalError(error.localizedDescription)
        }
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
                .environment(appState)
        }
    }
}

//
//  MobileKeyHarnessAppApp.swift
//  MobileKeyHarnessApp
//
//  Created by Bain Kennedy on 10/24/25.
//

import SwiftUI
import CommonUI

@main
struct MobileKeyHarnessApp: App {
    @State private var mainEnvironment = MainEnvironment()

    init() {
        Font.registerMarriottFonts()
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
                .environment(mainEnvironment)
        }
    }
}

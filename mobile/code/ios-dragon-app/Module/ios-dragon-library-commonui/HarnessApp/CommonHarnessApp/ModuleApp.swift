//
//  ModuleApp.swift
//  Module
//
//  Created by Alan Downs on 9/24/24.
//

import SwiftUI
import CommonUI

@main
struct ModuleApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
                .snackbarContainer()
                .environment(\.imageManager, ImageManager())
                .task {
                    Font.registerMarriottFonts()
                }
        }
    }
}

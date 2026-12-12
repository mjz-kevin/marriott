//
//  LoyaltyHarnessApp.swift
//  LoyaltyHarnessApp
//
//  Created by Bain Kennedy on 10/3/24.
//

import SwiftUI
import CommonUI
import Loyalty
import UXL
import Apollo
import CoreTestUtilities

@main
struct LoyaltyHarnessApp: App {
    @State var mainEnvironment: MainEnvironment
    
    init() {
        Font.registerMarriottFonts()
        self.mainEnvironment = MainEnvironment()
        
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
                .environment(mainEnvironment)
                .environment(\.imageManager, ImageManager())
                .onAppear {
                    LaunchArgument.disableAnimationForTests()
                }
        }
    }
}


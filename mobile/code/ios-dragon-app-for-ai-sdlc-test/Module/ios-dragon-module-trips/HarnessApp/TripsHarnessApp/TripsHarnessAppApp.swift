//
//  TripsHarnessAppApp.swift
//  TripsHarnessApp
//
//  Created by Alan Downs on 12/18/24.
//

import SwiftUI
import MarriottTrips
import UXL
import Combine
import CommonUI
import CoreTestUtilities

@main
struct TripsHarnessAppApp: App {
    var harnessEnvironment: HarnessEnvironment?
    
    init() {
        do {
            Font.registerMarriottFonts()
            harnessEnvironment = try HarnessEnvironment()
        } catch {
            print("error setting up trips module: \(error.localizedDescription)")
        }
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
                .environment(harnessEnvironment)
                .environment(\.locale, Locale.currentAppLocale)
                .environment(\.imageManager, ImageManager())
//                .disableAnimationForTests()
        }
    }
}


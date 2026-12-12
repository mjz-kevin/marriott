//
//  MBoxHarnessApp.swift
//  MBoxHarness
//
//  Created by Bain Kennedy on 2/25/25.
//

import SwiftUI
import CommonUI
import MBoxes
import Common
import AEPCore
import AEPIdentity
import AEPTarget

@main
struct MBoxHarnessApp: App {
    
    @State var mainEnvironment = MainEnvironment()
    
    init() {
        MobileCore.setLogLevel(.debug)
        MobileCore.configureWith(appId: Mbox.ADOBE_APP_ID_KEY_SWIFT)
        MobileCore.updateConfigurationWith(
            configDict: [
                "target.propertyToken": Mbox.TARGET_AT_PROPERTY_SWIFT
            ])
        let extensions = [
            AEPIdentity.Identity.self,
            Target.self,
        ]
        
        MobileCore.registerExtensions(extensions) {}
        Font.registerMarriottFonts()
        Mbox.configure(with: mainEnvironment)
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

private extension Mbox {

#if DEBUG
    static let ADOBE_APP_ID_KEY_SWIFT = "697d0c070f1e/f3fb5bb59d2a/launch-cc9c89e1f45e-development" // iOS Dev
    static let TARGET_AT_PROPERTY_SWIFT = "3942393d-7dc4-0092-87ad-d21061fd1368" // China App Dev
#else
    static let ADOBE_APP_ID_KEY_SWIFT = "697d0c070f1e/f3fb5bb59d2a/launch-bcad1ead96c9" // iOS Prod
    static let TARGET_AT_PROPERTY_SWIFT = "1cb3ae3f-a04b-ad41-dfd3-3e66367e7b71" // China App Prod
#endif
}


final class MainEnvironment: MboxDelegate {
    
    var defaultParameter: [MBoxes.Mbox.Parameter : String] {
//        [.memberLevel: "Basic", .region: "Shanghai"]
        [.memberLevel: "Ambassador", .country: "china"]
    }
}

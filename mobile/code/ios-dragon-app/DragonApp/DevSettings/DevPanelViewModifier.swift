//
//  DevPanelViewModifier.swift
//  DragonApp
//
//  Created by Tao on 2026/4/10.
//

#if DEBUG

import Common
import SwiftUI

extension Notification.Name {
    static let deviceDidShake = Notification.Name("deviceDidShake")
}

extension UIWindow {
    open override func motionEnded(_ motion: UIEvent.EventSubtype, with event: UIEvent?) {
        super.motionEnded(motion, with: event)
        if motion == .motionShake {
            NotificationCenter.default.post(name: .deviceDidShake, object: nil)
        }
    }
}

struct DevPanelViewModifier: ViewModifier {
    @Binding var isPanelPresented: Bool
    
    func body(content: Content) -> some View {
        content
            .sheet(isPresented: $isPanelPresented) {
                DebugSettingsScreen()
            }
            .onReceive(NotificationCenter.default.publisher(for: .deviceDidShake)) { _ in
                isPanelPresented = true
            }
    }
}

#endif

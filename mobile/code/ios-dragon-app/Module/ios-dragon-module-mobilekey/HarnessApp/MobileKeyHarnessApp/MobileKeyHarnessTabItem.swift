import CommonUI
import Foundation
import SwiftUI

enum MobileKeyHarnessTabItem: TabBarItem {
    case keys
    case status
    case moduleIntegration
    case onityFramework
    case vingFramework
    case saflokFramework

    var icon: TabBarIcon {
        switch self {
        case .keys:
            return .systemImage(name: "key")
        case .status:
            return .systemImage(name: "checklist")
        case .moduleIntegration:
            return .systemImage(name: "app.badge")
        case .onityFramework:
            return .systemImage(name: "antenna.radiowaves.left.and.right")
        case .vingFramework:
            return .systemImage(name: "wifi")
        case .saflokFramework:
            return .systemImage(name: "door.left.hand.closed")
        }
    }

    var selectedIcon: TabBarIcon {
        switch self {
        case .keys:
            return .systemImage(name: "key.fill")
        case .status:
            return .systemImage(name: "checklist.checked")
        case .moduleIntegration:
            return .systemImage(name: "app.badge.fill")
        case .onityFramework:
            return .systemImage(name: "antenna.radiowaves.left.and.right")
        case .vingFramework:
            return .systemImage(name: "wifi")
        case .saflokFramework:
            return .systemImage(name: "door.left.hand.open")
        }
    }

    var title: LocalizedStringResource {
        switch self {
        case .keys:
            return "Keys"
        case .status:
            return "Status"
        case .moduleIntegration:
            return "Module"
        case .onityFramework:
            return "Onity"
        case .vingFramework:
            return "Ving"
        case .saflokFramework:
            return "Saflok"
        }
    }
}

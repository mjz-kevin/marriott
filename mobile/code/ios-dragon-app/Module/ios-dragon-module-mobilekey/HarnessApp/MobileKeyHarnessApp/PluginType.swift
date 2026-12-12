import Foundation

enum PluginType: String, CaseIterable, Identifiable {
    case onity = "Onity"
    case ving = "Ving"
    case saflok = "Saflok"
    case mock = "Mock"

    var id: String { rawValue }
}

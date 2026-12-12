
import SwiftUI


enum TripsNavigationLauncher: Identifiable {
    var id: String {
        switch self {
        case .chatService(let confNum):
            confNum
        default:
            UUID().uuidString
        }
    }
    
    case chatService(String)
}

@MainActor
@Observable
class TripsEnvironment {
    var activeLauncher: TripsNavigationLauncher?
}

struct TripsEnvironmentWithSheetModifier: ViewModifier {
    @Environment(\.authEnvironment) var authEnvironment
    
    let tripsModule: TripsModule
    
    func body(content: Content) -> some View {
        @Bindable var tripsEnvironment = tripsModule.environment
        
        content.sheetWithAuth(item: $tripsEnvironment.activeLauncher, environment: authEnvironment) { launcher in
            Group {
                switch launcher {
                case let .chatService(confirmationNumber):
                    ChatScreenContainerView(confirmationNumber: confirmationNumber)
                }
            }
            .environment(tripsModule.dataStore)
        }
    }
}

public extension View {
    @ViewBuilder
    @MainActor
    func tripsEnvironment(_ tripsModule: TripsModule) -> some View {
        modifier(TripsEnvironmentWithSheetModifier(tripsModule: tripsModule))
    }
}

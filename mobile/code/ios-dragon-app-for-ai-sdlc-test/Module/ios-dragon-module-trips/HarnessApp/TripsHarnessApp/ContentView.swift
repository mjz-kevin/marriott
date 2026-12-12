//
//  ContentView.swift
//  TripsHarnessApp
//
//  Created by Alan Downs on 12/18/24.
//

import SwiftUI
import CommonUI
@testable import UXL
import MarriottTrips

extension AuthEnvironment {
    var customerId: String? {
        switch guestDataState {
        case .signedIn(let guest):
            return guest.customerId
        default:
            return nil
        }
    }
}

struct ContentView: View {
    @Environment(HarnessEnvironment.self) var environment
    
    var body: some View {
        @Bindable var environment = environment
        
        TabView(selection: $environment.selectedTab) {
            ConfigView()
                .tabItem {
                    Label("Config", systemImage: "gear")
                }
                .tag(HarnessTab.config)
            
            TripsView()
                .tabItem {
                    Label("Trips", systemImage: "star")
                }
                .tag(HarnessTab.trips)
            
//            TripsViewV2()
//                .tabItem {
//                    Label("Trips V2", systemImage: "star.fill")
//                }
//                .tag(HarnessTab.tripsV2)
            
            SettingsView()
                .tabItem {
                    Label("Settings", systemImage: "slider.horizontal.3")
                }
                .tag(HarnessTab.settings)
            
            TestUserPreferencesView()
                .tabItem {
                    Label("User Prefs", systemImage: "person.crop.circle")
                }
                .tag(HarnessTab.userPrefs)
            
            TestNotificationsTabView()
                .tabItem {
                    Label("Test", systemImage: "hammer.fill")
                }
                .tag(HarnessTab.testNotifications)
            
        }
        .authEnvironment(environment.authEnvironment)
        .userPreferencesStorage(id: environment.authEnvironment.customerId)
//        .previewLocale("en_US", showControl: true)
    }
    
    func TripsView() -> some View {
        environment.tripsView()
    }
    
    func TestNotificationsTabView() -> some View {
        Text("environment.tripsModule?.testNotificationsView()")
    }
    
//    func TripsViewV2() -> some View {
//        environment.tripsViewV2()
//    }
}


struct ConfigView: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(HarnessEnvironment.self) var environment
    
    var body: some View {
        NavigationStack {
            VStack(alignment: .leading) {
                Text("A quick configuration View")
                
                if environment.loggedIn {
                    PrimaryButton("Sign Out") {
                        environment.guestSignOut()
                    }
                } else {
                    PrimaryButton("Sign In Plat Test User") {
                        Task {
                            try await environment.authEnvironment.login(userName: "", password: "")
                        }
                    }
                }
            }
            .navigationTitle("Trips Harness App")
            .safeAreaPadding()
        }
        
        .background(colorTheme.backgroundColor.baseBackground.colorValue)
    }
    
}

#Preview {
    @Previewable @State var previewEnvironment = try! HarnessEnvironment(credentialStorage: nil)
    
    ContentView()
        .environment(previewEnvironment)
}
//
//
////
////  TestUserPreferencesView.swift
////  MarriottTrips
////
////  Created by Paul Kim on 1/10/25.
////
//
//import SwiftUI
//import UXL
//
// Test preference type
public struct TestPreferences: UserPreferenceKey {
    public var counter: Int = 0
    public var message: String = "Default"
    
    public static var defaultValue: TestPreferences {
        TestPreferences()
    }
    
    public init(counter: Int = 0, message: String = "Default") {
        self.counter = counter
        self.message = message
    }
}

// Test view for UserPreferences
public struct TestUserPreferencesView: View {
    @UserPreferences(TestPreferences.self) private var prefs
    @Environment(\.authEnvironment) private var authEnvironment
    
    public init() {}
    
    public var body: some View {
        VStack(spacing: 20) {
            Text("User Preferences Test")
                .font(.title2)
            
            // Show current user
            Group {
                switch authEnvironment.guestDataState {
                case .signedIn(let guest):
                    Text("User: \(guest.customerId)")
                        .foregroundStyle(.green)
                case .signedOut:
                    Text("User: Logged Out")
                        .foregroundStyle(.secondary)
                default:
                    Text("User: Unknown")
                        .foregroundStyle(.orange)
                }
            }
            
            Divider()
            
            // Show preferences
            VStack(alignment: .leading, spacing: 12) {
                Text("Counter: \(prefs.counter)")
                Text("Message: \(prefs.message)")
            }
            .padding()
            .background(Color.blue.opacity(0.1))
            .cornerRadius(8)
            
            // Modify preferences
            HStack {
                Button("Increment") {
                    prefs.counter += 1
                }
                .buttonStyle(.borderedProminent)
                
                Button("Update Message") {
                    prefs.message = "Updated at \(Date.now.formatted(date: .omitted, time: .standard))"
                }
                .buttonStyle(.bordered)
            }
            
            Spacer()
        }
        .padding()
    }
}

#Preview("UserPreferences Auto-Switching") {
    TestUserPreferencesView()
}

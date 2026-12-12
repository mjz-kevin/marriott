//
//  SettingsView.swift
//  TripsHarnessApp
//
//  Created by Paul Kim on 7/4/25.
//

// TODO: User preferences implementation to be continued later
// This entire file is commented out pending completion of user preferences feature

/*
import SwiftUI
import MarriottTrips
import CommonUI

struct SettingsView: View {
    @UserPreference(key: "displayPreferences", defaultValue: UserDisplayPreferences())
    private var displayPrefs
    
    @UserPreference(key: "notificationPreferences", defaultValue: UserNotificationPreferences())
    private var notificationPrefs
    
    @Environment(\.colorTheme) var colorTheme
    
    var body: some View {
        NavigationStack {
            Form {
                Section("Display Settings") {
                    Toggle("Show Room Numbers", isOn: $displayPrefs.showRoomNumbers)
                    Toggle("Show Confirmation Numbers", isOn: $displayPrefs.showConfirmationNumbers)
                    Toggle("Use Compact Cards", isOn: $displayPrefs.useCompactCards)
                }
                
                Section("Notification Settings") {
                    Toggle("Check-in Reminders", isOn: $notificationPrefs.checkInReminders)
                    Toggle("Digital Key Ready", isOn: $notificationPrefs.digitalKeyReady)
                    Toggle("Room Upgrade Offers", isOn: $notificationPrefs.roomUpgrades)
                }
                
                Section("Debug Info") {
                    LabeledContent("Display Prefs") {
                        VStack(alignment: .trailing, spacing: 4) {
                            Text("Room Numbers: \(displayPrefs.showRoomNumbers ? "ON" : "OFF")")
                            Text("Confirmations: \(displayPrefs.showConfirmationNumbers ? "ON" : "OFF")")
                            Text("Compact Cards: \(displayPrefs.useCompactCards ? "ON" : "OFF")")
                        }
                        .font(.caption)
                    }
                }
            }
            .navigationTitle("Settings")
        }
        .background(colorTheme.backgroundColor.baseBackground.colorValue)
    }
}

#Preview {
    SettingsView()
}
*/

// Temporary placeholder view until user preferences are implemented
import SwiftUI

struct SettingsView: View {
    var body: some View {
        NavigationStack {
            VStack {
                Text("Settings")
                    .font(.largeTitle)
                    .padding()
                
                Text("User preferences coming soon")
                    .foregroundColor(.secondary)
                
                Spacer()
            }
            .navigationTitle("Settings")
        }
    }
}

#Preview {
    SettingsView()
}
//
//  MessageListView.swift
//  CommonHarnessApp
//
//  Created by Nobel on 2025/5/23.
//

import SwiftUI
import CommonUI

struct MessageListView: View {
    @Environment(\.snackbar) var snackbar
    var message: String {
        Date().formatted(date: .omitted, time: .standard)
    }
    
    var body: some View {
        List {
            Section {
                Button("Standard") {
                    snackbar.show(message: message)
                }
                
                Button("Error", role: .destructive) {
                    snackbar.show(message: message, style: .error)
                }
                
                Button("Standard + Dismiss") {
                    snackbar.show(message: message, actions: [.dismiss])
                }
                
                Button("Error + Dismiss", role: .destructive) {
                    snackbar
                        .show(
                            message: message,
                            style: .error,
                            actions: [.dismiss]
                        )
                }
                
                Button("Standard + Dismiss + Action") {
                    snackbar
                        .show(
                            message: message,
                            actions: [
                                .dismiss,
                                .button(
                                    title: "Action",
                                    action: {}
                                )
                            ]
                        )
                }
                
                Button("Error + Dismiss + Action", role: .destructive) {
                    snackbar
                        .show(
                            message: message,
                            style: .error,
                            actions: [
                                .dismiss,
                                .button(
                                    title: "Action",
                                    action: {}
                                )
                            ]
                        )
                }
            } header: {
                Text("Snackbar")
            }
        }
    }
}

#Preview {
    NavigationStack {
        MessageListView()
    }
    .snackbarContainer()
}

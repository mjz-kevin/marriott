//
//  HomeView.swift
//  UXLHarnessApp
//
//  Created by Bain Kennedy on 12/10/24.
//

import SwiftUI
import CommonUI
@testable import UXL


struct HomeView: View {
    @Environment(AppState.self) var appState
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    
    @State private var authState: AuthState = .unknown
    @State private var paymentMethods: [UXLPaymentMethod]?
    
    @State private var fullScreenCoverTest: Bool = false
    @State private var sheetTest:Bool = false
    
    @State private var enhancedSecurity = false
    @State private var updating = false
    
    var loggedIn: Bool {
        if case .loggedIn = authState {
            return true
        } else {
            return false
        }
    }
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 10) {
                Text("Login Callback Counter: \(appState.loginCallbackCounter)")
                
                switch appState.authState {
                case .loggedIn(let data):
                    VStack(alignment: .leading) {
                        
                        Text("Logged In")
                            .accessibilityIdentifier("loggedInText")
                        Text("Guest Number: \(data.customerId)")
                            .accessibilityIdentifier("customerId")
                        Text("Guest Alt Customer ID: \(data.altCustomerId)")
                            .accessibilityIdentifier("altCustomerId")

                        FlowLayout {
                            
                            Button {
                                Task {
                                    try await authEnvironment.signOut()
                                }
                            } label: {
                                Text("Sign Out")
                            }
                            .accessibilityIdentifier("signOutButton")

                            Button {
                                Task {
                                    let paymentMethods = try? await appState.paymentMethodsEAPICall()
                                    withAnimation { 
                                        self.paymentMethods = paymentMethods
                                    }
                                }
                            } label: {
                                Text("Fetch Payment Methods")
                            }
                            .accessibilityIdentifier("fetchPaymentButton")
                            
                            
                            
                            
                            Button {
                                Task {
                                    if let guestCustomerInfo = try? await appState.guestInformationAPICall() {
                                        print("Guest Customer Info: \(guestCustomerInfo.profile?.name.debugDescription ?? "NO NAME")")
                                    } else {
                                        print("No Guest Information")
                                    }
                                    
                                }
                            } label: {
                                Text("Fetch Guest Information")
                            }
                        }
                        .buttonStyle(.borderedProminent)

                        Divider()
                        
                        
                        ZStack {
                            Toggle("Guest Auth Preference Toggle", isOn: $enhancedSecurity)
                                .disabled(updating)
                                .onChange(of: enhancedSecurity) {
                                    guard enhancedSecurity != appState.enhancedSecurity else { return }
                                    
                                    Task {
                                        @Bindable var state = appState
                                        
                                        self.updating = true
                                        defer { self.updating = false }
                                        
                                        do {
                                            try await authEnvironment.withHighRiskTransactionHandling {
                                                try await appState.toggleGuestAuthPreferences(optIn: enhancedSecurity)
                                                
                                                await MainActor.run {
                                                    state.enhancedSecurity = self.enhancedSecurity
                                                }
                                            }
                                        } catch {
                                            print("Error occurring")
                                            self.enhancedSecurity = appState.enhancedSecurity
                                            snackbar.show(message: "Elevated Token Required")
                                        }
                                        
                                    }
                                }
                            
                            if updating {
                                ProgressView()
                            }
                        }
                        
                        
                        Divider()
                        
                        if let paymentMethods {
                            Divider()
                            ForEach(paymentMethods, id: \.href) { method in 
                                Text("Last 4:")
                                Text("\(method.panLast4)")
                                Divider()
                            }
                        }
                    }
                    .task {
                        self.enhancedSecurity = appState.enhancedSecurity
                    }
                default:
                    Text(verbatim: "State: \(String(describing: appState.authState))")
                    VStack {
                        Button {
                            authEnvironment.launchEnrollment()
                        } label: {
                            Text("Enroll")
                        }
                        .accessibilityIdentifier("enrollButton")
                        
                        Button {
                            print("auth environment handler id: \(authEnvironment.currentAuthHandler?.id.uuidString ?? "none")")
                            authEnvironment.launchSignIn()
                        } label: {
                            Text("Sign In")
                        }
                        
                        Button {
                            self.fullScreenCoverTest.toggle()
                        } label: {
                            Text("Launch Full Screen Cover Test")
                        }
                        .accessibilityIdentifier("fullScreenCoverButton")
                        
                        Button {
                            self.sheetTest.toggle()
                        } label: {
                            Text("Launch Sheet Test")
                        }
                        .accessibilityIdentifier("sheetButton")
                    }
                    .buttonStyle(.bordered)
                    .fullScreenCoverWithAuth(isPresented: $fullScreenCoverTest, environment: authEnvironment) {
                        ModalTestView()
                    }
                    .sheetWithAuth(isPresented: $sheetTest, environment: authEnvironment) {
                        ModalTestView()
                    }
                }
                
            }
            .frame(maxWidth: .infinity)
        }
        .safeAreaPadding()
        .navigationTitle("UXL Home")
        .snackbarContainer()
        
    }
}

struct ModalTestView: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.authEnvironment) var authEnvironment
    
    var body: some View {
        VStack {
            Button {
                print("auth environment handler id: \(authEnvironment.currentAuthHandler?.id.uuidString ?? "none")")
                authEnvironment.launchSignIn()
            } label: {
                Text("Sign In on Sheet")
            }
            
            Button {
                dismiss()
            } label: {
                Text("Close Full Screen")
            }
        }
    }
}

#Preview {
    @Previewable @State var appState: AppState = try! .init()
    
    VStack {
        NavigationStack {
            HomeView()
        }
    }
    .authEnvironment(appState.authEnvironment)
    .environment(appState)
    .previewLocale()
}


//
//  AuthorizationScreen.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 1/24/25.
//

import SwiftUI
import CommonUI

struct AuthorizationScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
   
    @Environment(\.dismiss) var dismiss
    
    var firstScreen: AuthDestination = .signIn
    var body: some View {
        BonvoyNavigationStack(navigationControl: authEnvironment.navigationControlBinding) {
            Group {
                switch firstScreen {
                case .signIn:
                     SignInScreen()
                case .enrollment(let guestProfile):
                    EnrollmentScreen(guestProfile: guestProfile)
                case .elevatedTokenError(let errorData):
                    if let altCustomerId = authEnvironment.altCustomerId, let sessionId = errorData.sessionId {
                        OTPRequiredScreen(
                            alternateCustomerId: altCustomerId,
                            securedCode: nil,
                            emailAddress: errorData.emailAddress,
                            phoneNumbers: errorData.phones.compactMap(\.displayNumber),
                            mfaOptions: errorData.mfaOptions,
                            sessionId: sessionId)
                    } else {
                        SignInScreen()
                    }
                }
            }
            .toolbar {
                ToolbarItem(placement: .destructiveAction) {
                    Button {
                        dismiss()
                    } label: {
                        Image(systemName: "xmark")
                    }
                }
            }
            .navigationBarBackButtonHidden()
            .navigationDestination(AuthDestination.self)
            .navigationDestination(SignInNavOptions.self)
        }
        .environment(authEnvironment)
        .tint(.primary)
    }
}

#if DEBUG

#Preview("LaunchPad") {
    
    @Previewable @State var authEnvironment: AuthEnvironment = {
        let credentialManager = CredentialManagerActor()
        let fetcher = try! ApolloGQLService(configuration: .tst1Environment,
                                            credentialManager: credentialManager)
        return .init(fetcher: fetcher, credentialManager: credentialManager)
    }()
    
    VStack {
        Text("Launch Pad").font(.headline)
        Button {
            authEnvironment.launchSignIn()
        } label: {
            Text("Sign In")
        }
        
        Button {
            authEnvironment.launchEnrollment()
        } label: {
            Text("Enrollment")
        }
    }
    .authEnvironment(authEnvironment)
    .previewLocale()
    
}

#endif

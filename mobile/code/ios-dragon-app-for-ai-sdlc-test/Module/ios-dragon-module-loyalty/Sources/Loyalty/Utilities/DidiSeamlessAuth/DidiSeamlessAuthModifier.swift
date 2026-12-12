//
//  DidiSeamlessAuthModifier.swift
//  Loyalty
//
//  Created by Tao on 2026/9/14.
//  

import Foundation
import SwiftUI

struct DidiSeamlessAuthModifier: ViewModifier {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @State var decider: DidiNavigationDecider = DidiNavigationDecider()
    
    func body(content: Content) -> some View {
        content
            .onChange(of: decider, initial: true) {
                decider.requestAccessToken = { [delegate = loyaltyEnvironment.delegate] in
                    await refreshGuestCredential()
                    return try? await authEnvironment.getAccessToken()
                }
                decider.basicAuthHeader = loyaltyEnvironment.delegate?.appBasicCredentail().basicAuthHeader ?? ""
            }
            .webViewNavigationDeciding(decider)
    }
    
    func refreshGuestCredential() async {
        await loyaltyEnvironment.delegate?.refreshGuestCredential()
    }
}

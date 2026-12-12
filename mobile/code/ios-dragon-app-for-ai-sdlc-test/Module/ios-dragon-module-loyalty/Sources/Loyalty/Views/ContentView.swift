//
//  ContentView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 10/4/24.
//

import SwiftUI
import CommonUI
import AVFoundation

struct ContentView: View {
    @Environment(LoyaltyEnvironment.self) private var environment
    
    var body: some View {
        VStack {
            switch environment.loginState {
            case .authenticated:
                AccountSkeletonLoader()
            case .loggedIn:
                AccountHomeScreen()
            default:
                LoggedOutScreen()
            }
        }        
    }
}

#Preview {
    @Previewable @Environment(\.authEnvironment) var authEnvironment
    
    TabView {
        ContentView()
            .previewLoyaltyEnvironment(authEnvironment: authEnvironment)
    }
}

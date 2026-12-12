//
//  HarnessAppConfigView.swift
//  LoyaltyHarnessApp
//
//  Created by Bain Kennedy on 10/14/24.
//

import SwiftUI
@testable import Loyalty
import UXL

struct HarnessAppConfigView: View {
    @Environment(\.snackbar) var snackbar
    var body: some View {
        ScrollView {
            VStack(alignment: .leading) {
                Text("")
                    .frame(maxWidth: .infinity, alignment: .leading)
                
                
            }
            .padding(.horizontal, 20)
            
            
        }
        .navigationTitle("Account Module")
        
    }
}

enum ApiEnvironment {
    case tst1
}

// Create an environment key that
private struct ApiEnvironmentKey: EnvironmentKey {
    static let defaultValue: ApiEnvironment = .tst1
}

extension EnvironmentValues {
    var apiEnvironment: ApiEnvironment {
        get { self[ApiEnvironmentKey.self] }
        set { self[ApiEnvironmentKey.self] = newValue }
    }
}

#Preview {
    NavigationStack {
        HarnessAppConfigView()
    }
    .navigationBarHidden(true)
}

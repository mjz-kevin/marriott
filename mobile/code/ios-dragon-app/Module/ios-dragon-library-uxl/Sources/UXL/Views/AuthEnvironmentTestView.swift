//
//  AuthEnvironmentTestView.swift
//  UXL
//
//  Created by Claude on 1/7/25.
//

import SwiftUI

#if DEBUG
let defaultGQLService = try! ApolloGQLService(configuration: .tst1Environment, credentialManager: UXLCredentialManager())
struct AuthEnvironmentTestView: View {
    let authEnvironment1 = AuthEnvironment(fetcher: defaultGQLService, credentialManager: CredentialManagerActor.noStorage)
    let authEnvironment2 = AuthEnvironment(fetcher: defaultGQLService, credentialManager: CredentialManagerActor.noStorage)
    
    var body: some View {
        VStack(spacing: 20) {
            Text("First Auth Environment Install")
                .authEnvironment(authEnvironment1, caller: "TestView1", line: 17)
            
            Text("Second Auth Environment Install - Will Log Warning")
                .authEnvironment(authEnvironment2, caller: "TestView2", line: 20)
            
            Text("Check console for warning about duplicate installation")
                .font(.caption)
                .foregroundStyle(.secondary)
        }
        .padding()
    }
}

#Preview("Auth Once Test - Single Install") {
    struct PreviewContent: View {
        let authEnvironment = AuthEnvironment(fetcher: defaultGQLService, credentialManager: CredentialManagerActor.noStorage)
        
        var body: some View {
            Text("Single Auth Environment Install")
                .authEnvironment(authEnvironment, caller: "PreviewSingle")
        }
    }
    
    AuthEnvironmentRegistry.shared.reset()
    return PreviewContent()
}

#Preview("Auth Once Test - Multiple Installs") {
    AuthEnvironmentRegistry.shared.reset()
    return AuthEnvironmentTestView()
}
#endif

////
////  PreviewAuthEnvironment.swift
////  UXL
////
////  Created by Bain Kennedy on 1/17/25.
////
//
//import SwiftUI
//
//func previewAuthEnvironment() -> TestAuthEnvironment {
//    let credentialManager = UXLCredentialManager()
//    let guestAuthProvider = try? ApolloGQLService(configuration: .tst1Environment, credentialManager: credentialManager)
//    
//    guard let guestAuthProvider else {
//        fatalError("Could not create guest auth provider")
//    }
//    
//    return TestAuthEnvironment(authProvider: guestAuthProvider, credentialManager: credentialManager)
//}

////
////  AuthModule.swift
////  UXL
////
////  Created by Bain Kennedy on 1/16/25.
////
//
//import SwiftUI
//
//public class AuthModule {
//    let uxlEnvironment: UXLEnvironment
//    let credentialManager: CredentialManager
//    
//    
//    public init(credentialManager: CredentialManager) {
//        self.credentialManager = credentialManager
//        
//        uxlEnvironment = UXLEnvironment()
//    }
//    
//    @ViewBuilder
//    func mainView() -> some View {
//        MainView()
//            .environment(uxlEnvironment)
//    }
//}
//
//
//struct MainView: View {
//    @Environment(UXLEnvironment.self) var environment
//    
//    
//    
//    var body: some View {
//        NavigationStack(path: environment.pathBinding) {
//            TestPathView()
//        }
//    }
//}
//
//
//
//
//public enum NavigationScreen {
//    case screen
//    case root
//    case home
//}
//
//extension NavigationScreen: NavigationDestination {
//    public var view: some View {
//        switch self {
//        case .screen:
//            AccountView()
//        case .home:
//            Text("Home View")
//        default:
//            Text("Unimplemented")
//        }
//    }
//}
//
//struct TestPathView: View {
//    @Environment(UXLEnvironment.self) var environment
//    var body: some View {
//        List {
//            NavigationLink(value: NavigationScreen.screen) {
//                Text("Quick View #1")
//            }
//            NavigationLink(value: NavigationScreen.root) {
//                Text("Quick View #2")
//            }
//            Button {
//                environment.testPathChange()
//            } label: {
//                Text("Nav Change")
//            }
//        }
//        .navigationDestination(NavigationScreen.self)
//    }
//}
//
//@Observable
//class AuthNavigationModel {
//    var path = NavigationPath()
//}
//
//
//
//#Preview {
//    @Previewable @State var testEnvironment = previewAuthEnvironment()
//    @Previewable @State var uxlEnvironment = UXLEnvironment()
//    
//    MainView()
//        .environment(uxlEnvironment)
//        .environment(testEnvironment)
//        .textFieldStyle(RoundedBorderTextFieldStyle())
//}

//
//  SwiftUIView.swift
//  Module
//
//  Created by Alan Downs on 9/24/24.
//

import SwiftUI

struct ModuleEntryView: View {
    @Environment(MainEnvironment.self) private var environment
    @Environment(\.appConfig) private var appConfig
    
    var body: some View {
        VStack {
            Text("Module Example View")
                .font(.title)
            
            Spacer()
            
            // Test data controller functionality
            VStack {
                Text("Test Value: \(environment.testValue)")
                
                Button {
                    environment.execute(action: .updateTestValue)
                } label: {
                    Text("Update Test Value")
                }
                .buttonStyle(.bordered)
            }
            
            Spacer()
            
            // Example AppConfiguration usage
            VStack {
                Text("App Configuration Example")
                  
                
                // What to Expect link example
                if let whatToExpectURL = appConfig.link(for: .whatToExpectUrl, locale: "en") {
                    Link(destination: URL(string: whatToExpectURL)!) {
                        HStack {
                            Image(systemName: "safari")
                            Text("What to Expect (SHAOS)")
                        }
                        .overlay(
                            RoundedRectangle(cornerRadius: 8)
                                .stroke(.gray, lineWidth: 1)
                        )
                    }
                } else {
                    Text("What to Expect link not available")
                }
                
                // Show available locales as an example
                let availableLocales = appConfig.availableLocales(for: .whatToExpectUrl)
                if !availableLocales.isEmpty {
                    Text("Available in: \(availableLocales.joined(separator: ", "))")
                }
                
                // Phone number example
                if let phoneNumber = appConfig.phoneNumber(for: .globalRewards, locale: "zh") {
                    Link(destination: URL(string: "tel:\(phoneNumber)")!) {
                        HStack {
                            Image(systemName: "phone")
                            Text("Call Support (CN): \(phoneNumber)")
                        }
                        .overlay(
                            RoundedRectangle(cornerRadius: 8)
                                .stroke(.green, lineWidth: 1)
                        )
                    }
                } else {
                    Text("Support phone number not available")
                }
            }
            
            Spacer()
        }
        
    }
}

#Preview {
    NavigationStack {
        ModuleEntryView()
    }
    .environment(\.openURL, OpenURLAction { url in
        print("Open \(url)")
        return .handled
    })
    .environment(MainEnvironment(dataController: TestModuleDataControler()))
}

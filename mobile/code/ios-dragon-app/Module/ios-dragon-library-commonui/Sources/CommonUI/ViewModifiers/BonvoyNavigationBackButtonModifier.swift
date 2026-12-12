//
//  BonvoyNavigationBackButtonModifier.swift
//  Common
//
//  Created by Bain Kennedy on 11/21/24.
//

import SwiftUI
import UIKit

struct BonvoyNavigationBackButtonModifier: ViewModifier {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    
    
    func body(content: Content) -> some View {
        content
            .navigationBarBackButtonHidden(true)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                                // Custom back button
                                Button(action: {
                                    dismiss()
                                }) {
                                    Image(icon: .system(type: .arrow_back))
                                }
                            }
            }
            .tint(colorTheme.textColor.defaultText.colorValue)
            .onAppear {
                Task {
                    await enableSwipeToPopGesture()
                }
            }
        
    }
}

public extension View {
    func bonvoyNavigationTitle(_ title: String) -> some View {
        self
            .navigationTitle(title)
            .bonvoyNavigationBackButton()
    }
    
    func bonvoyNavigationBackButton() -> some View {
        modifier(BonvoyNavigationBackButtonModifier())
    }
}

#Preview {
    @Previewable @State var fontsLoaded = false
    
    NavigationStack {
        if fontsLoaded {
            VStack {
                NavigationLink(value: "Sample") {
                    Text("Go to Detail")
                }
            }
            .navigationTitle("Preview")
            .navigationDestination(for: String.self) { str in
                ScrollView {
                    VStack {
                        Text(str)
                    }
                }
                .toolbar {
                    ToolbarItem(placement: .navigationBarTrailing) {
                        Button {
                            print("Here we go...")
                        } label: {
                            Image(icon: .hospitality(type: .city))
                        }
                    }
                }
                .bonvoyNavigationTitle("Detail")
            }
        }
    }
    .task {
        Font.registerMarriottFonts()
        fontsLoaded = true
    }
}


// Helper to enable swipe-to-pop
func enableSwipeToPopGesture() async {
    // Access the UINavigationController and enable the interactive pop gesture
    await MainActor.run {
        if let navigationController = findNavigationController() {
            navigationController.interactivePopGestureRecognizer?.isEnabled = true
            navigationController.interactivePopGestureRecognizer?.delegate = nil
        }
    }
}

// Helper to find the UINavigationController
@MainActor
func findNavigationController() -> UINavigationController? {
    guard let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
          let window = windowScene.windows.first,
          let rootViewController = window.rootViewController else {
        return nil
    }
    return findNavigationController(from: rootViewController)
}

@MainActor
func findNavigationController(from viewController: UIViewController) -> UINavigationController? {
    if let navigationController = viewController as? UINavigationController {
        return navigationController
    }
    for child in viewController.children {
        if let navigationController = findNavigationController(from: child) {
            return navigationController
        }
    }
    return nil
}

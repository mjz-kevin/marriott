//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 9/15/25.
//

import SwiftUI
import SafariServices
import WebKit

public struct WrappedWebView: View {
    let url: URL
    let needDismiss: Bool
    
    public init(url: URL, needDismiss: Bool = true) {
        self.url = url
        self.needDismiss = needDismiss
    }
    
    public var body: some View {
        WebView(url: url, needDismiss: needDismiss)
            .hideBonvoyTabBar()
            .navigationBarBackButtonHidden()
            .ignoresSafeArea()
            .accessibilityIdentifier("\(url)")
    }
}


fileprivate struct WebView: UIViewControllerRepresentable {
    @Environment(\.dismiss) private var dismiss
    let url: URL
    let needDismiss: Bool
    
    func makeCoordinator() -> Coordinator {
        Coordinator {
            needDismiss ? dismiss() : nil
        }
    }
    
    func makeUIViewController(context: Context) -> SFSafariViewController {
        let safari = SFSafariViewController(url: url)
        safari.delegate = context.coordinator
        return safari
    }
    
   func updateUIViewController(_ uiViewController: SFSafariViewController, context: Context) {
        
    }
    
    // MARK: – Coordinator
    class Coordinator: NSObject, SFSafariViewControllerDelegate {
        let dismissAction: (() -> Void)?

        init(dismissAction: (() -> Void)?) {
            self.dismissAction = dismissAction
        }

        func safariViewControllerDidFinish(_ controller: SFSafariViewController) {
            dismissAction?()
        }
    }

}


#Preview {
    WrappedWebView(url: URL(string: "https://www.marriott.com")!)
}

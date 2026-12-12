//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 9/15/25.
//

import SwiftUI
import SafariServices
import Common

public struct WrappedWebView: View {
    let url: URL
    let needDismiss: Bool
    let useFragmentWebView: Bool
    
    var fragment: String {
        url.fragment(percentEncoded: false)?.nilIfEmpty() ?? ""
    }
    
    public init(url: URL, needDismiss: Bool = true, useFragmentWebView: Bool = false) {
        self.url = url
        self.needDismiss = needDismiss
        self.useFragmentWebView = useFragmentWebView
    }
    
    public var body: some View {
        Group {
            if url.hasFragment && useFragmentWebView {
                FragmentMRTWebView(url: url, fragment: fragment)
            } else {
                SafariWebView(url: url, needDismiss: needDismiss)
            }
        }
        .hideBonvoyTabBar()
        .navigationBarBackButtonHidden()
        .ignoresSafeArea()
        .accessibilityIdentifier("\(url)")
    }
}

/// Loads external pages with `#fragment` via `MRTWebView` and scrolls after SPA hydration.
private struct FragmentMRTWebView: View {
    @Environment(\.dismiss) private var dismiss

    let url: URL
    let fragment: String
    var urlWithoutFragment: URL {
        url.withoutFragment ?? url
    }

    @State private var webPage = MRTWebView.WebPage(tracker: nil)

    var body: some View {
        @Bindable var webPage = webPage
        MRTWebView(webpage: webPage)
            .webViewToolbarVisibility(.hidden, for:  .topBarTrailing)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(.theme.background.content)
            .task(id: url) {
                await loadAndScrollToFragment()
            }
    }

    @MainActor
    private func loadAndScrollToFragment() async {
        do {
            for try await event in webPage.load(urlWithoutFragment) {
                if case .finished = event {
                    webPage.scheduleScrollToFragment(fragment)
                }
            }
        } catch {
            webPage.scheduleScrollToFragment(fragment)
        }
    }
}

fileprivate struct SafariWebView: UIViewControllerRepresentable {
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
    
    func updateUIViewController(_ uiViewController: SFSafariViewController, context: Context) {}
    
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

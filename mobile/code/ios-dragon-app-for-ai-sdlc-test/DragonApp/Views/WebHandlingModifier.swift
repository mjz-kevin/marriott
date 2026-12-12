//
//  WebHandlingModifier.swift
//  DragonApp
//
//  Created by Tao on 2026/9/14.
//  

import SwiftUI
import CommonUI

struct PresentedWebView: View {
    @Environment(\.loyaltyTier) var loyaltyTier
    
    @State private var webPage = MRTWebView.WebPage(tracker: nil)
    let url: URL
    
    var body: some View {
        BonvoyNavigationStack {
            MRTWebView(webpage: webPage)
                .tint(loyaltyTier?.highlightColor())
                .onAppear {
                    webPage.load(url)
                }
        }
    }
}

struct WebHandlingModifier: ViewModifier {
    @Binding var url: URL?
    
    func body(content: Content) -> some View {
        content
            .fullScreenCover(item: $url) { url in
                PresentedWebView(url: url)
            }
    }
}

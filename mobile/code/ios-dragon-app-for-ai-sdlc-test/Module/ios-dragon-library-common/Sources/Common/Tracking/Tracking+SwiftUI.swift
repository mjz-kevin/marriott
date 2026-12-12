//
//  Tracking+SwiftUI.swift
//  Common
//
//  Created by Tao on 2026/8/6.
//  

import SwiftUI

public extension View {
    func trackPageView(_ pageName: String, channel: TrackingChannel, on tracker: Tracker) -> some View {
        modifier(TrackPageViewModifier(tracker: tracker, pageName: pageName, channel: channel))
    }
}

struct TrackPageViewModifier: ViewModifier {
    let tracker: Tracker
    let pageName: String
    let channel: TrackingChannel
    
    func body(content: Content) -> some View {
        content
            .onAppear {
                tracker.enterPage(pageName, channel: channel)
            }
            .onDisappear {
                tracker.exitPage(pageName, channel: channel)
            }
    }
}

//
//  LaunchScreen.swift
//  DragonApp
//
//  Created by Tao on 2025/12/26.
//

import SwiftUI

struct LaunchScreen: View {
    let launchContext: LaunchContext
    let appDelegate: AppDelegate
    
    var body: some View {
        ZStack {
            Color.clear
            if launchContext.isLaunchAdsPresented {
                LaunchAdsScreen(viewModel: launchContext.launchAdsViewModel)
                    .transition(.opacity)
                    .environment(\.analytics, appDelegate.analytics)
            }
        }
        .overlay {
            if let progress = launchContext.splashProgress {
                SplashView(loading: launchContext.isSplashLoading, showSplash: .constant(true), progress: .constant(progress))
                    .allowsHitTesting(false)
            }
        }
        .overlay {
            if launchContext.isConsentAccepted == false {
                ConsentView {
                    launchContext.acceptConsent()
                }
                .environment(\.analytics, appDelegate.analytics)
            }
        }
    }
}

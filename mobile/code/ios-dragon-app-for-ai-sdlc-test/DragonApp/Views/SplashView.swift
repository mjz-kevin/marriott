//
//  SplashView.swift
//  DragonApp
//
//  Created by mai092 on 2025/10/14.
//

import SwiftUI
import Lottie

struct SplashView: View {
    struct Progress {
        let from: CGFloat
        let to: CGFloat
    }
    
    @Environment(\.colorScheme) var colorScheme
    
    var loading: Bool
    @Binding var showSplash: Bool
    @Binding var progress: Progress
    
    var animation: LottieAnimation? {
        colorScheme == .light ? Self.animationDataLight : Self.animationDataDark
    }
    
    init(loading: Bool, showSplash: Binding<Bool>, progress: Binding<Progress>) {
        self.loading = loading
        self._showSplash = showSplash
        self._progress = progress
    }

    var body: some View {
        ZStack {
            Color.clear
            loadFinishedView
                .aspectRatio(contentMode: .fill)
            if loading {
                loadingView
                    .frame(width: 50)
                    .padding(.top, 260)
            }
        }
        .ignoresSafeArea()
    }

    private var loadingView: some View {
        LottieView(animation: .named("BonvoySplashLoading"))
            .playing(loopMode: .loop)
    }

    private var loadFinishedView: some View {
        LottieView(animation: animation)
            .playing(
                .fromProgress(progress.from, toProgress: progress.to, loopMode: .playOnce)
            )
            .animationDidFinish({ completed in
                guard completed else { return }
                showSplash = false
            })
    }
    
    static let animationDataDark: LottieAnimation? = {
        let url = Bundle.main.bundleURL.appending(path: "BonvoySplashDark.json")
        return (try? LottieAnimation.from(data: Data(contentsOf: url))) ?? LottieAnimation.named("BonvoySplashLight")
    }()
    
    static let animationDataLight: LottieAnimation? = {
        let url = Bundle.main.bundleURL.appending(path: "BonvoySplashLight.json")
        return (try? LottieAnimation.from(data: Data(contentsOf: url))) ?? LottieAnimation.named("BonvoySplashDark")
    }()
}

#Preview {
    @Previewable @State var loading = true
    @Previewable @State var showSplash = true
    @Previewable @State var from: Int = 0
    @Previewable @State var to: Int = 70
    
    SplashView(
        loading: loading,
        showSplash: $showSplash,
        progress: .constant(
            SplashView.Progress(
                from: CGFloat(from) * 0.01,
                to: CGFloat(to) * 0.01
            )
        )
    )
    .overlay(alignment: .top) {
        VStack {
            Picker("", selection: $from) {
                Text("0").tag(0)
                Text("10%").tag(10)
                Text("70%").tag(70)
                Text("100%").tag(100)
            }
            .pickerStyle(.segmented)
            Picker("", selection: $to) {
                Text("0").tag(0)
                Text("10%").tag(10)
                Text("70%").tag(70)
                Text("100%").tag(100)
            }
            .pickerStyle(.segmented)
        }
    }
}

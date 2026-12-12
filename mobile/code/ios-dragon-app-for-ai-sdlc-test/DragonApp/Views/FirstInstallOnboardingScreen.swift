//
//  FirstInstallOnboardingScreen.swift
//  DragonApp
//
//  Created by mhou516 on 2026/4/17.
//

import SwiftUI
import AVFoundation
import CommonUI
import Common
import UXL

private enum FirstInstallOnboardingStorage {
    static let seenKey = "FirstInstallOnboardingSeenKey"
}

extension View {
    func firstInstallOnboarding(
        isLaunchTransitionFinished: Bool,
        hasInitialDeeplink: Bool
    ) -> some View {
        modifier(
            FirstInstallOnboardingModifier(
                isLaunchTransitionFinished: isLaunchTransitionFinished,
                hasInitialDeeplink: hasInitialDeeplink
            )
        )
    }
}

struct FirstInstallOnboardingScreen: View {
    final class ViewModel {
        let onReady: () -> Void
        let onSignIn: () -> Void
        let onRegister: () -> Void
        let onContinueAsGuest: () -> Void
        
        init(
            onReady: @escaping () -> Void = { },
            onSignIn: @escaping () -> Void = { },
            onRegister: @escaping () -> Void = { },
            onContinueAsGuest: @escaping () -> Void = { }
        ) {
            self.onReady = onReady
            self.onSignIn = onSignIn
            self.onRegister = onRegister
            self.onContinueAsGuest = onContinueAsGuest
        }
    }
    
    let viewModel: ViewModel
    let shouldAutoplay: Bool
    @State private var hasReportedReady = false
    
    init(viewModel: ViewModel, shouldAutoplay: Bool = true) {
        self.viewModel = viewModel
        self.shouldAutoplay = shouldAutoplay
    }
    
    var body: some View {
        GeometryReader { proxy in
            ZStack {
                Color.black
                    .ignoresSafeArea()
                backgroundView
                overlayGradient
                
                VStack(spacing: 0) {
                    Image("OnboardingBonvoyLogo", bundle: .main)
                        .resizable()
                        .scaledToFit()
                        .frame(width: 133, height: 55)
                        .padding(.top, proxy.safeAreaInsets.top + 16)

                    Spacer()
                    
                    footer(bottomInset: proxy.safeAreaInsets.bottom)
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .background(Color.black)
    }
    
    @ViewBuilder
    private var backgroundView: some View {
        if let videoURL = Bundle.main.url(forResource: "video_DEV", withExtension: "mp4") {
            LoopingVideoView(
                url: videoURL,
                shouldPlay: shouldAutoplay,
                onReady: reportReady
            )
                .ignoresSafeArea()
        } else {
            Color.black
                .ignoresSafeArea()
                .task {
                    reportReady()
                }
        }
    }
    
    private var overlayGradient: some View {
        LinearGradient(
            stops: [
                .init(color: .black.opacity(0.6), location: 0),
                .init(color: .clear, location: 0.4),
                .init(color: .clear, location: 0.6),
                .init(color: .black.opacity(0.9), location: 1)
            ],
            startPoint: .top,
            endPoint: .bottom
        )
        .ignoresSafeArea()
    }
    
    private func footer(bottomInset: CGFloat) -> some View {
        VStack(spacing: .space.xLarge) {
            HStack(space: .spaceMedium) {
                frostedButton(.firstInstallOnboardingSignIn, action: viewModel.onSignIn)
                    .accessibilityIdentifier("firstInstallOnboarding.signIn")
                
                solidButton(.firstInstallOnboardingRegister, action: viewModel.onRegister)
                    .accessibilityIdentifier("firstInstallOnboarding.register")
            }
            
            Button(action: viewModel.onContinueAsGuest) {
                HStack(space: .spaceSmall) {
                    Text(.firstInstallOnboardingContinueAsGuest)
                        .textStyle(.buttonSmall)
                    Image(icon: .system(type: .arrow_forward))
                        .resizable()
                        .frame(width: 16, height: 16)
                }
                .foregroundStyle(.white)
            }
            .buttonStyle(ScaleButtonStyle())
            .accessibilityIdentifier("firstInstallOnboarding.guest")
        }
        .padding(.horizontal, .space.xLarge)
        .padding(.bottom, bottomInset + 16)
    }
    
    private func frostedButton(_ title: LocalizedStringResource, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .textStyle(.buttonLarge)
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background {
                    Blur(style: .systemUltraThinMaterialDark)
                        .overlay(Color.white.opacity(0.12))
                        .clipShape(Capsule())
                }
                .clipShape(Capsule())
        }
        .buttonStyle(ScaleButtonStyle())
    }
    
    private func solidButton(_ title: LocalizedStringResource, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .textStyle(.buttonLarge)
                .foregroundStyle(Color.black)
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background(Color.white, in: Capsule())
        }
        .buttonStyle(ScaleButtonStyle())
    }
    
    private func reportReady() {
        guard hasReportedReady == false else { return }
        hasReportedReady = true
        viewModel.onReady()
    }
}

private struct FirstInstallOnboardingModifier: ViewModifier {
    @Environment(\.authEnvironment) private var authEnvironment
    @Environment(\.analytics) private var analytics
    @AppStorage(FirstInstallOnboardingStorage.seenKey) private var hasSeenOnboarding = false

    let isLaunchTransitionFinished: Bool
    let hasInitialDeeplink: Bool

    @State private var hasResolvedEligibility = false
    @State private var isPresented = false
    @State private var isScreenReady = false
    @State private var hasTrackedScreenView = false

    func body(content: Content) -> some View {
        content
            .overlay {
                if isPresented {
                    FirstInstallOnboardingScreen(
                        viewModel: .init(
                            onReady: {
                                handleScreenReady()
                            },
                            onSignIn: {
                                analytics.track(event: FirstInstallOnboardingAnalytics.loginCTA)
                                authEnvironment.launchSignIn()
                            },
                            onRegister: {
                                analytics.track(event: FirstInstallOnboardingAnalytics.joinCTA)
                                authEnvironment.launchEnrollment()
                            },
                            onContinueAsGuest: {
                                analytics.track(event: FirstInstallOnboardingAnalytics.continueAsGuestCTA)
                                completePresentation()
                            }
                        ),
                        shouldAutoplay: isLaunchTransitionFinished
                    )
                    .transition(.opacity)
                }
            }
            .task {
                await resolveEligibilityIfNeeded()
            }
            .onChange(of: authEnvironment.altCustomerId, initial: true) { _, newValue in
                guard newValue != nil else { return }
                completePresentation()
            }
            .onChange(of: hasInitialDeeplink, initial: true) { oldValue, newValue in
                if newValue {
                    isPresented = false
                }
            }
            .onChange(of: isLaunchTransitionFinished) { _, _ in
                trackScreenViewIfNeeded()
            }
            .onChange(of: isPresented) { _, _ in
                trackScreenViewIfNeeded()
            }
            .onChange(of: isScreenReady) { _, _ in
                trackScreenViewIfNeeded()
            }
    }

    @MainActor
    private func resolveEligibilityIfNeeded() async {
        guard hasResolvedEligibility == false else { return }
        hasResolvedEligibility = true

        guard hasSeenOnboarding == false else { return }
        guard hasInitialDeeplink == false else { return }

        let hasAccessToken: Bool
        if authEnvironment.altCustomerId != nil {
            hasAccessToken = true
        } else {
            hasAccessToken = (try? await authEnvironment.getAccessToken())?.isEmpty == false
        }
        guard hasAccessToken == false else { return }
        guard hasInitialDeeplink == false else { return }

        withAnimation(.easeOut(duration: 0.25)) {
            isPresented = true
        }
    }

    private func handleScreenReady() {
        guard isScreenReady == false else { return }
        isScreenReady = true
        trackScreenViewIfNeeded()
    }

    private func completePresentation() {
        guard isPresented else { return }

        hasSeenOnboarding = true
        isScreenReady = false

        withAnimation(.easeOut(duration: 0.25)) {
            isPresented = false
        }
    }

    private func trackScreenViewIfNeeded() {
        guard isPresented else { return }
        guard isLaunchTransitionFinished else { return }
        guard isScreenReady else { return }
        guard hasTrackedScreenView == false else { return }

        hasTrackedScreenView = true
        analytics.track(event: FirstInstallOnboardingAnalytics.screenViewed)
    }
}

private extension LocalizedStringResource {
    static var firstInstallOnboardingSignIn: LocalizedStringResource {
        .init(
            "first_install_onboarding_sign_in",
            defaultValue: "登录",
            table: "FirstInstallOnboarding",
            comment: "First install onboarding sign in button title"
        )
    }

    static var firstInstallOnboardingRegister: LocalizedStringResource {
        .init(
            "first_install_onboarding_register",
            defaultValue: "免费注册",
            table: "FirstInstallOnboarding",
            comment: "First install onboarding register button title"
        )
    }

    static var firstInstallOnboardingContinueAsGuest: LocalizedStringResource {
        .init(
            "first_install_onboarding_continue_as_guest",
            defaultValue: "以访客模式继续",
            table: "FirstInstallOnboarding",
            comment: "First install onboarding continue as guest button title"
        )
    }
}

private struct ScaleButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .opacity(configuration.isPressed ? 0.92 : 1)
            .scaleEffect(configuration.isPressed ? 0.98 : 1)
            .animation(.easeInOut(duration: 0.12), value: configuration.isPressed)
    }
}

private struct LoopingVideoView: UIViewRepresentable {
    let url: URL
    let shouldPlay: Bool
    let onReady: () -> Void
    
    func makeUIView(context: Context) -> LoopingVideoPlayerView {
        let view = LoopingVideoPlayerView()
        view.onReady = onReady
        view.configure(url: url, shouldPlay: shouldPlay)
        return view
    }
    
    func updateUIView(_ uiView: LoopingVideoPlayerView, context: Context) {
        uiView.onReady = onReady
        uiView.configure(url: url, shouldPlay: shouldPlay)
    }
}

private final class LoopingVideoPlayerView: UIView {
    private let playerLayer = AVPlayerLayer()
    private var player: AVPlayer?
    private var currentURL: URL?
    private var itemStatusObservation: NSKeyValueObservation?
    private var itemDidPlayToEndObserver: NSObjectProtocol?
    private var hasReportedReady = false
    private var isPreparedToPlay = false
    private var shouldPlay = false
    
    var onReady: (() -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        isOpaque = true
        backgroundColor = .black
        layer.backgroundColor = UIColor.black.cgColor
        clipsToBounds = true
        playerLayer.backgroundColor = UIColor.black.cgColor
        playerLayer.videoGravity = .resizeAspectFill
        layer.addSublayer(playerLayer)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        playerLayer.frame = bounds
    }
    
    override func didMoveToWindow() {
        super.didMoveToWindow()
        if window == nil {
            player?.pause()
        } else {
            updatePlaybackState()
        }
    }
    
    func configure(url: URL, shouldPlay: Bool) {
        let previousShouldPlay = self.shouldPlay
        self.shouldPlay = shouldPlay

        guard currentURL != url else {
            updatePlaybackState(forceRestart: shouldPlay && previousShouldPlay == false)
            return
        }
        
        clearObservers()
        hasReportedReady = false
        isPreparedToPlay = false
        
        let item = AVPlayerItem(url: url)
        item.preferredForwardBufferDuration = 2

        let player = AVPlayer(playerItem: item)
        player.isMuted = true
        player.actionAtItemEnd = .pause
        player.automaticallyWaitsToMinimizeStalling = true
        
        self.player = player
        self.playerLayer.player = player
        self.currentURL = url
        
        itemStatusObservation = item.observe(\.status, options: [.initial, .new]) { [weak self] item, _ in
            guard let self else { return }
            switch item.status {
            case .readyToPlay:
                self.prepareForPlayback()
            case .failed:
                self.reportReady()
            default:
                break
            }
        }
        itemDidPlayToEndObserver = NotificationCenter.default.addObserver(
            forName: .AVPlayerItemDidPlayToEndTime,
            object: item,
            queue: .main
        ) { [weak self] _ in
            self?.restartPlaybackFromBeginning()
        }
    }
    
    deinit {
        clearObservers()
    }
    
    private func clearObservers() {
        itemStatusObservation = nil
        if let itemDidPlayToEndObserver {
            NotificationCenter.default.removeObserver(itemDidPlayToEndObserver)
        }
        itemDidPlayToEndObserver = nil
    }
    
    private func prepareForPlayback() {
        guard isPreparedToPlay == false else { return }
        guard let player else { return }

        player.pause()
        player.seek(to: .zero, toleranceBefore: .zero, toleranceAfter: .zero) { [weak self] _ in
            guard let self else { return }
            player.preroll(atRate: 1.0) { [weak self] _ in
                DispatchQueue.main.async {
                    guard let self else { return }

                    self.isPreparedToPlay = true
                    self.reportReady()
                    self.updatePlaybackState(forceRestart: self.shouldPlay)
                }
            }
        }
    }

    private func updatePlaybackState(forceRestart: Bool = false) {
        guard let player else { return }

        guard window != nil else {
            player.pause()
            return
        }

        guard shouldPlay else {
            pauseAndResetToStart()
            return
        }

        guard isPreparedToPlay else { return }

        if forceRestart {
            restartPlaybackFromBeginning()
            return
        }

        if player.rate == 0 {
            player.play()
        }
    }

    private func pauseAndResetToStart() {
        guard let player else { return }

        player.pause()
        guard player.currentTime().seconds > 0 else { return }

        player.seek(to: .zero, toleranceBefore: .zero, toleranceAfter: .zero)
    }

    private func restartPlaybackFromBeginning() {
        guard let player else { return }
        guard shouldPlay else {
            pauseAndResetToStart()
            return
        }

        player.seek(to: .zero, toleranceBefore: .zero, toleranceAfter: .zero) { _ in
            player.playImmediately(atRate: 1.0)
        }
    }
    
    private func reportReady() {
        guard hasReportedReady == false else { return }
        hasReportedReady = true
        onReady?()
    }
}

#Preview {
    FirstInstallOnboardingScreen(viewModel: .init())
}

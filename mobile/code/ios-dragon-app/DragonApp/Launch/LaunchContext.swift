//
//  LaunchContext.swift
//  DragonApp
//
//  Created by Tao on 2025/12/22.
//  

import Foundation
import UIKit
import Synchronization
import SwiftUI
import CommonUI
import Common

@Observable
@MainActor
class LaunchContext {
    enum Status {
        case inProgress
        case finished
    }
    
    @ObservationIgnored
    var launchAdsViewModel: LaunchAdsScreen.ViewModel = LaunchAdsScreen.ViewModel()
    @ObservationIgnored
    lazy var mainEnvironment: MainEnvironment = { MainEnvironment() }()
    
    private(set) var status: Status? = nil
    private(set) var deeplink: URL? = nil

    private(set) var isConsentAccepted: Bool = UserDefaults.standard.bool(forKey: LaunchContext.consentAcceptedKey)
    private(set) var splashProgress: SplashView.Progress? = SplashView.Progress(from: 0, to: 0)
    private(set) var isSplashLoading: Bool = false
    private(set) var isModulesInitialized: Bool = false
    private(set) var isLaunchAdsPresented: Bool = false
    private(set) var isMainScreenPresented: Bool = false
    
    init() {
        // Snapshot before SetupPropertyDB may write PropertyDBKey (runs in parallel with config fetch).
        NetworkDiagnostics.captureLaunchState()
    }
    
    @MainActor
    func launch(_ appDelegate: AppDelegate, _ mainEnvironment: MainEnvironment) async {
        guard status == nil else { return }
        
        deeplink = appDelegate.sceneConnectionOptions?.urlContexts.first?.url
        
        status = .inProgress
        defer { status = .finished }
        appDelegate.analytics.mainEnvironment = mainEnvironment
        
        var window: UIWindow?
        if let currentWindowScene = UIApplication.shared.connectedScenes.first as?  UIWindowScene {
            let overlayWindow = UIWindow(windowScene: currentWindowScene)
            overlayWindow.frame = UIScreen.main.bounds
            overlayWindow.windowLevel = .alert
            let viewController = UIHostingController(
                rootView: LaunchScreen(
                    launchContext: self,
                    appDelegate: appDelegate
                )
                .environment(\.imageManager, mainEnvironment.imageManager)
            )
            viewController.view.backgroundColor = .clear
            overlayWindow.rootViewController = viewController
            overlayWindow.isHidden = false
            
            window = overlayWindow
        }
        defer {
            window?.isHidden = true
            window = nil
        }
        
        let isLaunchAdsEnabled: Bool = await {
            let isLogedIn = await (try? mainEnvironment.authServices.getAccessToken()?.isEmpty) == false
            return isLogedIn && (deeplink == nil)
        }()
        
        self.launchAdsViewModel = LaunchAdsScreen.ViewModel(
            onCTAClicked: { [weak self, weak window] model in
                window?.isHidden = true
                self?.dismissLaunchAds()
                if let url = (model.callToAction?.destination).flatMap(URL.init(string:)) {
                    UIApplication.shared.open(url)
                }
            },
            onSkipClicked: { [weak self, weak window] in
                window?.isHidden = true
                self?.dismissLaunchAds()
            }
        )
        
        let loadAllConfigurations = LaunchTasks.LoadAllConfigurations(self)
        let consentGuard = LaunchTasks.ConsentGuard(self)
        let initializeSDKs = appDelegate
        let splashPart1 = LaunchTasks.SplashAnimation.Part1(self)
        let splashLoaing = LaunchTasks.SplashAnimation.Loading(self)
        let splashPart2 = LaunchTasks.SplashAnimation.Part2(self)
        let loyaltyInfo = LaunchTasks.LoyaltyInfo(self)
        let launchAds = LaunchTasks.LaunchAds(self)
        let setupPropertyDB = LaunchTasks.SetupPropertyDB(self)
        
        let checkLaunchAdsReady = StandardTask { @MainActor in
            if self.launchAdsViewModel.isReady == false {
                self.dismissLaunchAds()
            }
        }
        
        let startLaunchAdsCountDown = StandardTask { @MainActor in
            guard self.launchAdsViewModel.isReady == true else { return }
            await self.launchAdsViewModel.startToCountdown()
        }
        
        let presentMainScreen = StandardTask { @MainActor in self.presentMainScreen() }
        let initializeModules = LaunchTasks.InitializeModules(self)
        
        let waitedByLoaing = ParellelTask([
            initializeModules.waitUntilFinished(),
            isLaunchAdsEnabled ? launchAds.waitUntilFinished() : nil
        ])
        
        let mainProcess = SequentialTask([
            self.isConsentAccepted ? nil : consentGuard,
            ParellelTask([
                SequentialTask([
                    initializeSDKs,
                    ParellelTask([
                        loadAllConfigurations,
                        SequentialTask([
                            setupPropertyDB,
                            initializeModules,
                            loyaltyInfo,
                            loadAllConfigurations.waitUntilFinished(),
                            presentMainScreen
                        ]),
                        isLaunchAdsEnabled ? SequentialTask([
                            loyaltyInfo.waitUntilFinished(),
                            launchAds,
                        ]) : nil
                    ]),
                ]),
                SequentialTask([
                    splashPart1,
                    ParellelTask(
                        strategy: .first,
                        [waitedByLoaing, splashLoaing]
                    )
                ])
            ])
            .timeout(8),
            isLaunchAdsEnabled ? checkLaunchAdsReady : nil,
            splashPart2,
            isLaunchAdsEnabled ? startLaunchAdsCountDown: nil
        ])
        
        await mainProcess.execute()
        
        self.acceptConsent()
        self.dismissSplash()
        self.dismissLaunchAds()
        self.presentMainScreen()

        ImageManager.clearLegacyURLCacheIfNeeded()
        mainEnvironment.apolloService.clearLegacyDiskCacheIfNeeded()
    }
}

extension LaunchContext {
    static let consentAcceptedKey = "ConsentAcceptedKey"
    
    func acceptConsent() {
        isConsentAccepted = true
        UserDefaults.standard.set(true, forKey: Self.consentAcceptedKey)
    }
}

extension LaunchContext {
    func startSplashPart1() {
        isSplashLoading = false
        splashProgress = .init(from: 0, to: 0.7)
    }
    
    func startSplashLoading() {
        splashProgress = .init(from: 0.7, to: 0.7)
        isSplashLoading = true
    }
    
    func startSplashPart2() {
        splashProgress = .init(from: 0.7, to: 1.0)
        isSplashLoading = false
    }
    
    func dismissSplash() {
        splashProgress = nil
    }
    
    func presentLaunchAds() {
        isLaunchAdsPresented = true
    }
    
    func dismissLaunchAds() {
        isLaunchAdsPresented = false
    }
    
    func presentMainScreen() {
        isMainScreenPresented = true
    }
    
    func updateModulesState() {
        isModulesInitialized = true
    }
}

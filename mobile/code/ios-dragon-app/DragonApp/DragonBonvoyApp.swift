//
//  DragonBonvoyApp.swift
//  DragonApp
//
//  Created by Bain Kennedy on 8/4/25.
//

import SwiftUI
import CommonUI
import Common
import Synchronization

@main
struct DragonBonvoyApp: App {
    @UIApplicationDelegateAdaptor private var appDelegate: AppDelegate
    @Environment(\.scenePhase) private var scenePhase

    @State var launchContext = LaunchContext()
    @State private var configManager = MobileConfigManager.shared
    @State private var appContentConfigManager = AppContentConfigManager.shared
    @State private var featureFlagsManager = FeatureFlagsManager.shared
#if DEBUG
    @State private var isPanelPresented: Bool = false
#endif

    var body: some Scene {
        WindowGroup {
            ZStack {
                Color.clear
                if launchContext.isMainScreenPresented {
                    MainView()
                        .environment(launchContext.mainEnvironment)
                        .environment(\.analytics, appDelegate.analytics)
                        .onOpenURL { url in
                            launchContext.mainEnvironment.handleDeeplink(url: url)
                        }
                }
            }
            .firstInstallOnboarding(
                isLaunchTransitionFinished: launchContext.status == .finished,
                hasInitialDeeplink: appDelegate.sceneConnectionOptions?.urlContexts.first?.url != nil
            )
            .environment(\.analytics, appDelegate.analytics)
            .dynamicTypeSize(.large)
            .onChange(of: scenePhase) { oldValue, newValue in
                appDelegate.analytics.appSceneUpdated(newValue)
                if newValue == .active {
                    Task { await PushNotificationService.shared.clearApplicationBadge() }
                }
            }
            .onChange(of: launchContext.mainEnvironment.authServices.altCustomerId, initial: true) { _, newValue in
                appDelegate.analytics.userLogin(with: newValue)
            }
            .authEnvironment(launchContext.mainEnvironment.authServices)
            .imageManager(launchContext.mainEnvironment.imageManager)
#if DEBUG
            .modifier(DevPanelViewModifier(isPanelPresented: $isPanelPresented))
#endif
            .mobileConfiguration(configManager.configuration)
            .appConfiguration(appContentConfigManager.configuration)
            .featureFlags(featureFlagsManager.configuration.featureFlags)
            .task {
                /// Please consider to put any addtional stuff prior to show main view in the LaunchContext
                await launchContext.launch(appDelegate, launchContext.mainEnvironment)
            }
        }
        .commands {
#if DEBUG
            CommandMenu("Development") {
                Button("Toggle Dev Menu") {
                    isPanelPresented.toggle()
                }
                .keyboardShortcut("z", modifiers: [.control, .command])
            }
#endif
        }
    }
}

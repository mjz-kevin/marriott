//
//  Appdelegate.swift
//  DragonApp
//
//  Created by mai092 on 2025/10/13.
//

import UIKit
import EmbraceIO
import Common
import AkamaiBMP
import UXL
import CommonData
import ClientAttestation
import TCBasCommon
import TipKit

class AppDelegate: NSObject, UIApplicationDelegate {
#if DEBUG
    static let ADOBE_APP_ID_KEY_SWIFT = "697d0c070f1e/f3fb5bb59d2a/launch-cc9c89e1f45e-development" // iOS Dev
#else
    static let ADOBE_APP_ID_KEY_SWIFT = "697d0c070f1e/f3fb5bb59d2a/launch-bcad1ead96c9" // iOS Prod
#endif

    let analytics = AdobeAnalyticsService(configuration: .default, environmentFileId: ADOBE_APP_ID_KEY_SWIFT)
    var launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    var sceneConnectionOptions: UIScene.ConnectionOptions?
    var window: UIWindow?

    override init() {
        AppLanguageManager.setupOnLaunch()
        super.init()
    }

    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey : Any]? = nil) -> Bool {
        self.launchOptions = launchOptions

        try? Tips.configure()
        UNUserNotificationCenter.current().delegate = PushNotificationService.shared

        return true
    }
    
    func application(
        _ application: UIApplication,
        configurationForConnecting connectingSceneSession: UISceneSession,
        options: UIScene.ConnectionOptions
    ) -> UISceneConfiguration {
        sceneConnectionOptions = options
        
        let configuration = UISceneConfiguration(name: "Default Configuration", sessionRole: connectingSceneSession.role)
        configuration.delegateClass = SceneDelegate.self
        return configuration
    }
}

class SceneDelegate: NSObject, UIWindowSceneDelegate {
    func scene(_ scene: UIScene, willConnectTo session: UISceneSession, options connectionOptions: UIScene.ConnectionOptions) {
        connectionOptions.urlContexts.map(\.url).forEach(QTTrackingProvider.shared.handleURL(_:))
    }
    
    func scene(_ scene: UIScene, openURLContexts URLContexts: Set<UIOpenURLContext>) {
        URLContexts.map(\.url).forEach(QTTrackingProvider.shared.handleURL(_:))
    }
}

extension AppDelegate: CommonTask {
    func execute() async {
        initializeSDKs()
    }
    
    nonisolated func waitUntilFinished() -> ExecutionObservation {
        /// This is a placeholder implementation since InitializeSDKs must be the very first task when app launches 
        ExecutionObservation()
    }
    
    func initializeSDKs() {
        setupPushNotification()
        initializeEmbraceSdk()
        initializeAkamaiBMP()
        initializeEdgeOne()
        initializeAnalytics()
        initializeBVSDK()
        
        Task {
            ResetQTStorePath()
            
            await initializeQuickTracking()
        }
    }

    func initializeEmbraceSdk() {
        // Currently, "cipts" is used for the QA environment.
        // It will support the Production environment as well once that environment is ready and available for use.
        do {
            var embraceKey = ""
            #if DEBUG
            embraceKey = "cipts"
            #else
            embraceKey = "3mgr7"
            #endif
            try Embrace
                .setup(
                    options: Embrace.Options(
                        appId: embraceKey
                    ))
                .start()
            Embrace.client?.metadata.userIdentifier = BaseFoundation.deviceIdentifier
            Log.register(EmbraceLogClient())
        } catch let e {
            print("Error starting Embrace \(e.localizedDescription)")
        }
    }
    
    func initializeAkamaiBMP() {
        let apiUrlString = ApolloGQLServiceConfiguration.default.url
        guard let components = URLComponents(string: apiUrlString),
              let scheme = components.scheme,
              let apiHost = components.host else {
            Log.error("AkamaiSDK: Invalid API Configuration", attributes: [
                "apolloConfiguration.url": apiUrlString
            ])
            return
        }
        guard !apiHost.contains("interceptor") else {
            Log.info("AkamaiSDK: Skip initialization for interceptor host")
            return
        }

        CYFSDKMonitor.enableBackground()
        CYFSDKMonitor.setInitSDKCallBack(delegate: self)
        CYFSDKMonitor.configureSDK(url: "\(scheme)://\(apiHost)")
    }

    func initializeEdgeOne() {
        let basConfig = TCBasConfig()
        let apolloConfiguration: ApolloGQLServiceConfiguration = .default
        let apiUrlString = apolloConfiguration.url
        if let components = URLComponents(string: apiUrlString),
           let apiHost = components.host {
            basConfig.baseUrl = apiHost
            basConfig.logLevel = .DEBUG
            TCBas.initialize(withOptions: basConfig)
            ClientAttestation.sharedInstance()?.start()
        } else {
            Log.error("Invalid API Configuration", attributes: [
                "apolloConfiguration.url": apiUrlString
            ])
        }
    }

    func initializeAnalytics() {
        analytics.application(didFinishLaunchingWithOptions: launchOptions)
    }
    
    func initializeBVSDK() {
        BazaarVoiceService.initialize()
    }

    func initializeQuickTracking() async {
#if DEBUG
        let appkey = "0jedz6kk8vninqa6jbwbgqsu"
#else
        let appkey = "9wws2evnwft8dg1s5edpzgnm"
#endif
        await QTTrackingProvider.shared.initialize(appKey: appkey)
        ExperimentRepository.shared.start(appKey: appkey)
    }
}

extension AppDelegate {
    func setupPushNotification() {
        Task {
            await PushNotificationService.shared.requestNotificationAuthorization()
        }
    }

    func application(_ application: UIApplication, didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data) {
        let tokenString = deviceToken.map { String(format: "%02.2hhx", $0) }.joined()
        PushNotificationService.shared.deviceToken = tokenString
        print("📱 Device Token: \(tokenString)")
    }
}

extension AppDelegate: CYFSDKInitializationDelegate {
    func onSDKInitSuccess() {
        AkamaiBMPRuntimeState.markReady()
        Log.info("AkamaiSDK: Initialization Success")
    }
    
    func onSDKInitFailure(message: String) {
        Log.error("AkamaiSDK: Initialization Failure", attributes: [
            "message": message
        ])
    }
}

//
//  LaunchTasks.swift
//  DragonApp
//
//  Created by Tao on 2025/12/26.
//  

import Foundation
import Synchronization
import Common
import CommonData

enum LaunchTasks {
    static func LoadAllConfigurations(_ context: LaunchContext) -> some CommonTask {
        StandardTask {
            let mutex = Mutex<CheckedContinuation<Void, Never>?>(nil)
            await withTaskCancellationHandler(
                operation: {
                    await withCheckedContinuation { c in
                        mutex.withLock { continuation in
                            continuation = c
                        }
                        Task {
                            await ConfigurationLoader.loadAllConfigurations()
                            mutex.withLock { continuation in
                                continuation?.resume()
                                continuation = nil
                            }
                        }
                    }
                },
                onCancel: {
                    mutex.withLock { continuation in
                        continuation?.resume()
                        continuation = nil
                    }
                }
            )
        }
    }
    
    static func LaunchAds(_ context: LaunchContext) -> some CommonTask {
        StandardTask { @MainActor in
            Task.detached { await context.launchAdsViewModel.fetchLaunchAds() }
            guard context.launchAdsViewModel.isReady == false else { return }
            context.presentLaunchAds()
            
            let mutex = Mutex<CheckedContinuation<Void, Never>?>(nil)
            await withTaskCancellationHandler(
                operation: {
                    guard Task.isCancelled == false else { return }
                    
                    await withCheckedContinuation { continuation in
                        mutex.withLock { $0 = continuation }
                        
                        _ = withObservationTracking({ context.launchAdsViewModel.isReady }) {
                            mutex.withLock {
                                $0?.resume()
                                $0 = nil
                            }
                        }
                    }
                },
                onCancel: {
                    Task { @MainActor in
                        if await context.launchAdsViewModel.presentCachedModel() == false {
                            context.dismissLaunchAds()
                        }
                        mutex.withLock {
                            $0?.resume()
                            $0 = nil
                        }
                    }
                }
            )
        }
    }
    
    static func ConsentGuard(_ context: LaunchContext) -> some CommonTask {
        StandardTask { @MainActor in
            guard context.isConsentAccepted == false else { return }
            await withCheckedContinuation { continuation in
                _ = withObservationTracking({ context.isConsentAccepted }) {
                    continuation.resume()
                }
            }
        }
    }
    
    static func RefreshSession(_ context: LaunchContext) -> some CommonTask {
        StandardTask { @MainActor in
            let mutex = Mutex<CheckedContinuation<Void, Never>?>(nil)
            await withTaskCancellationHandler(
                operation: {
                    await withCheckedContinuation { continuation in
                        mutex.withLock { $0 = continuation }
                        Task { @MainActor in
                            await context.mainEnvironment.authServices.refreshAppSession()
                            mutex.withLock {
                                $0?.resume()
                                $0 = nil
                            }
                        }
                    }
                },
                onCancel: {
                    mutex.withLock {
                        $0?.resume()
                        $0 = nil
                    }
                }
            )
        }
    }
    
    static func LoyaltyInfo(_ context: LaunchContext) -> some CommonTask {
        StandardTask {
            guard let token = try? await context.mainEnvironment.authServices.getAccessToken(), !token.isEmpty else {
                return
            }
            
            let mutex = Mutex<CheckedContinuation<Void, Never>?>(nil)
            await withTaskCancellationHandler(
                operation: { @MainActor in
                    if Task.isCancelled { return }
                    guard context.mainEnvironment.sharedLoyaltyInfo == nil else { return }
                    
                    await withCheckedContinuation { continuation in
                        mutex.withLock {
                            $0 = continuation
                        }
                        _ = withObservationTracking({ context.mainEnvironment.sharedLoyaltyInfo }) {
                            mutex.withLock {
                                $0?.resume()
                                $0 = nil
                            }
                        }
                    }
                },
                onCancel: {
                    mutex.withLock {
                        $0?.resume()
                        $0 = nil
                    }
                }
            )
        }
    }
    
    static func InitializeModules(_ context: LaunchContext) -> some CommonTask {
        StandardTask {
            let mutex = Mutex<CheckedContinuation<Void, Never>?>(nil)
            await withTaskCancellationHandler(
                operation: {
                    await withCheckedContinuation { continuation in
                        mutex.withLock { $0 = continuation }
                        Task {
                            await context.mainEnvironment.initializeModules()
                            await context.updateModulesState()
                            mutex.withLock {
                                $0?.resume()
                                $0 = nil
                            }
                        }
                    }
                },
                onCancel: {
                    mutex.withLock {
                        $0?.resume()
                        $0 = nil
                    }
                }
            )
        }
    }
    
    static func SetupPropertyDB(_ context: LaunchContext) -> some CommonTask {
        StandardTask {
            let propertyDBKey = "PropertyDBKey"
            let storeName = "default.store"
            guard let appVersion = Bundle.main.appShortVersion,
                  let bundleVersion = Bundle.main.bundleVersion else {
                return
            }
            
            let dbVersion = appVersion + "." + bundleVersion
            guard UserDefaults.standard.string(forKey: propertyDBKey) != dbVersion,
                  let storePath = Bundle.main.path(forResource: storeName, ofType: nil) else {
                return
            }
            
            Log.info("Setting up PropertyDB", attributes: [
                "oldVersion": UserDefaults.standard.string(forKey: propertyDBKey) ?? "nil",
                "dbVersion": dbVersion,
            ])
            
            let home = NSHomeDirectory()
            let applicationSupport = home + "/Library/Application Support"
            
            let fileNames = [
                "default.store-shm",
                "default.store-wal",
                storeName,
            ]
            
            do {
                if !FileManager.default.fileExists(atPath: applicationSupport) {
                    try FileManager.default.createDirectory(atPath: applicationSupport, withIntermediateDirectories: true)
                }
                
                for fileName in fileNames {
                    let path = applicationSupport + "/" + fileName
                    if FileManager.default.fileExists(atPath: path) {
                        try FileManager.default.removeItem(atPath: path)
                    }
                }
                
                try FileManager.default.copyItem(atPath: storePath, toPath: applicationSupport + "/" + storeName)
                UserDefaults.standard.set(dbVersion, forKey: propertyDBKey)
            } catch {
                Log.error("❌ Failed to copy property db.", attributes: [
                    "Error": error
                ])
            }
        }
    }
    
    @MainActor
    enum SplashAnimation {
        static func Part1(_ context: LaunchContext) -> some CommonTask {
            StandardTask { @MainActor in
                context.startSplashPart1()
                try? await Task.sleep(for: .seconds(2))
            }
        }
        
        static func Loading(_ context: LaunchContext) -> some CommonTask {
            StandardTask { @MainActor in
                context.startSplashLoading()
            }
        }
        
        static func Part2(_ context: LaunchContext) -> some CommonTask {
            StandardTask { @MainActor in
                context.startSplashPart2()
                try? await Task.sleep(for: .seconds(1))
                context.dismissSplash()
            }
        }
    }
}

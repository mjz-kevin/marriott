//
//  AkamaiBMPRuntimeState.swift
//  DragonApp
//
//  Created by bma845 on 2026/4/24.
//

import Foundation
import AkamaiBMP

/// Keeps Akamai readiness state so sensor headers are only added after SDK init succeeds.
enum AkamaiBMPRuntimeState {
    private static var isReady = false

    static func markReady() {
        isReady = true
    }

    static func sensorDataIfReady() -> String? {
        guard isReady else { return nil }
        return CYFSDKMonitor.getSensorData()
    }
}

//
//  MMKLockVendorRequestTimer.swift
//  Marriott
//
//  Created by Rod Spears on 8/10/23.
//  Copyright © 2023 Marriott International Inc. All rights reserved.
//

import Foundation

public class MMKLockVendorRequestTimer: NSObject {

    private var startTime: Date?
    
    let request: MMKKeyLockVendorRequest
    var duration: TimeInterval = 0

    init(request: MMKKeyLockVendorRequest) {
        self.request = request
    }

    func start() {
        self.startTime = Date()
    }

    func stop() {
        if let startTime {
            duration = Date().timeIntervalSince(startTime)
        } else {
            duration = 0
        }
    }
}

//
//  DailyPosterPresentationViewManagerTests.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/23.
//  

import Testing
import Foundation
@testable import MarriottDiscover

@Suite
class DailyPosterPresentationViewManagerTests {
    var manager: DailyPosterPresentationViewManager!
    
    let dateFormatter: ISO8601DateFormatter = ISO8601DateFormatter()
    
    @Test func `test hh:mm:ss.sss should not be considered`() {
        manager = DailyPosterPresentationViewManager(
            userDefaults: {
                let userDefaults = UserDefaults(suiteName: #function)!
                userDefaults
                    .removeObject(
                        forKey: DailyPosterPresentationViewManager.DateKey
                    )
                return userDefaults
            }()
        )
        
        let `2025-09-22 18:13` = dateFormatter.date(from: "2025-09-22T18:13:00+08:00")!
        let `2025-09-23 18:13` = dateFormatter.date(from: "2025-09-23T18:13:00+08:00")!
        
        manager.record(date: `2025-09-22 18:13`)
        manager.record(date: `2025-09-23 18:13`)
        
        let `2025-09-23 11:14` = dateFormatter.date(from: "2025-09-23T18:14:00+08:00")!
        #expect(manager.isCheckedout(`2025-09-23 11:14`))
        
        let `2025-09-25 11:14` = dateFormatter.date(from: "2025-09-25T11:14:00+08:00")!
        #expect(manager.isCheckedout(`2025-09-25 11:14`) == false)
    }
    
    @Test func `test same day in next month should not be considered checked out`() {
        manager = DailyPosterPresentationViewManager(
            userDefaults: {
                let userDefaults = UserDefaults(suiteName: #function)!
                userDefaults
                    .removeObject(
                        forKey: DailyPosterPresentationViewManager.DateKey
                    )
                return userDefaults
            }()
        )
        
        let `2025-09-22 18:13` = dateFormatter.date(from: "2025-09-22T18:13:00+08:00")!
        let `2025-09-23 18:13` = dateFormatter.date(from: "2025-09-23T18:13:00+08:00")!
        
        manager.record(date: `2025-09-22 18:13`)
        manager.record(date: `2025-09-23 18:13`)
        
        let `2025-10-23 11:14` = dateFormatter.date(from: "2025-10-23T18:14:00+08:00")!
        #expect(manager.isCheckedout(`2025-10-23 11:14`) == false)
    }
}

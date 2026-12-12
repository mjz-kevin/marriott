//
//  NotificationBannerModel.swift
//  MarriottSearch
//
//  Created by Ethan on 2026/4/17.
//

import MBoxes
import Foundation

extension SearchHome.NotificationBanner {
    
    struct NotificationBannerModel: MboxComponent {
        
        let title: String?
        let emergencyLevel: EmergencyLevel?
        let content: String?
        let ctaCopy: String?
        let ctaDestination: URL?
    }
}


extension SearchHome.NotificationBanner.NotificationBannerModel {
    
    enum EmergencyLevel: String, MboxComponent {
        case urgent = "Urgent"
        case normal = "Normal"
    }
}

//
//  CodeGuards.swift
//  Common
//
//  Created by layne on 2026/3/31.
//

import Foundation

public enum CodeGuards: String, CaseIterable {
    
    case cbdtPrivacy
    
    public var key: String {
        "com.marriott.codeguards.\(rawValue)"
    }
    
    public var isEnabled: Bool {
        get {
#if DEBUG
            UserDefaults.standard.bool(forKey: self.key)
#else
            false
#endif
        }
    }
}

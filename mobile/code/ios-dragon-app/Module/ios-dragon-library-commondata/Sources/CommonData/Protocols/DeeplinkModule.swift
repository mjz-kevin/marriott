//
//  DeeplinkModule.swift
//  CommonData
//
//  Created by Ethan on 2025/10/23.
//

import Foundation

@MainActor
public class DeeplinkManager {
    
    public static let shared = DeeplinkManager()
    
    public private(set) var deeplinkModules = [DeeplinkModule]()
    
    private init() { }
    
    public func register(_ module: DeeplinkModule) {
        deeplinkModules.append(module)
    }
}

@MainActor
public protocol DeeplinkModule {
    
    func handleDeeplink(url: URL) -> Bool
}

public extension URL {
    
    var fidName: String? {
        URLComponents(url: self, resolvingAgainstBaseURL: false)?
            .queryItems?
            .first(where: { $0.name.lowercased() == "fid" })?
            .value
    }
}

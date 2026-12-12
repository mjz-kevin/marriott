//
//  RateCollection.swift
//  CommonData
//
//  Created by jjin477 on 2026/5/8.
//

import Foundation

public struct RateCollection: Codable, Sendable {
    public let id: String?
    public let clusterCodeDescription: String?
    
    public init(id: String?, clusterCodeDescription: String?) {
        self.id = id
        self.clusterCodeDescription = clusterCodeDescription
    }
}

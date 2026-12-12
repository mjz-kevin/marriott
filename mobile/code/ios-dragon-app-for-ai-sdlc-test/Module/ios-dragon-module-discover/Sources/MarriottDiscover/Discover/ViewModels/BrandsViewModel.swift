//
//  File.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/28.
//  

import Foundation
import Common
import SwiftUI

@MainActor
@Observable
class BrandsViewModel {
    var contentService: any DiscoverContentService
    var campaigns: [BrandCampaignModel] = []
    let fetchCampaigns: OnceAction<[BrandCampaignModel], Error>
    var brandsSections: [BrandsSection] = []
    var isLoading: Bool = true
    
    init(date: Date = .now, contentService: any DiscoverContentService) {
        self.contentService = contentService
        self.fetchCampaigns = OnceAction<[BrandCampaignModel], Error> {
            try await contentService.fetchBrandCampaigns().filter { date <= ($0.expirationDate ?? .distantFuture) }
        }
    }
    
    func fetch() async {
        guard await !fetchCampaigns.isPerformed else { return }
        
        isLoading = true
        defer { isLoading = false }
        
        do {
            if brandsSections.isEmpty {
                self.brandsSections = try await loadSections()
            }
            self.campaigns = try await fetchCampaigns.perform()
        } catch {
            campaigns = []
        }
    }
}

extension BrandTier {
    init?(shortName: String) {
        switch shortName.lowercased() {
        case "lux": self = .luxury
        case "pre": self = .premium
        case "sele": self = .select
        case "longst" : self = .longerStays
        case "midscale": self = .midScale
        default: return nil
        }
    }
}

extension BrandsViewModel {
    struct BrandsSection: Sendable {
        let tier: BrandTier
        let brands: [ExploringBrand]
        
        var destination: URL? {
            let urlString = "marriottcn://mobile?fid=SR&mb=" + brands.map(\.brandCode).joined(separator: ",")
            return URL(string: urlString)
        }
        
        var brandCodes: [String] {
            brands.map(\.brandCode)
        }
    }
    
    func loadSections() async throws -> [BrandsSection] {
        let jsonInfo: [(tier: BrandTier, fileName: String)] = [
            (.luxury, "BrandsLuxury.json"),
            (.premium, "BrandsPremium.json"),
            (.select, "BrandsSelect.json"),
            (.midScale, "BrandsMidscale.json"),
            (.longerStays, "BrandsLongerStays.json"),
        ]
        
        let decoder = JSONDecoder()
        return try await withThrowingTaskGroup { @Sendable group in
            for (tier, fileName) in jsonInfo {
                group.addTask {
                    return (
                        tier,
                        try await self.loadBrands(from: fileName, decoder: decoder)
                    )
                }
            }
            
            let order = jsonInfo.map(\.tier)
            return try await group.reduce([BrandsSection]()) { partialResult, newResult in
                return partialResult + [BrandsSection(tier: newResult.0, brands: newResult.1)]
            }
            .sorted { s, s1 in
                guard let o = order.firstIndex(of: s.tier), let o1 = order.firstIndex(of: s1.tier) else {
                    return true
                }
                return o < o1
            }
        }
    }
    
    func loadBrands(from jsonName: String, decoder: JSONDecoder) async throws -> [ExploringBrand] {
        guard let url = Bundle.module.url(forResource: jsonName, withExtension: nil) else {
            return []
        }
        return try await loadBrands(from: url, decoder: decoder)
    }
    
    func loadBrands(from jsonURL: URL, decoder: JSONDecoder) async throws -> [ExploringBrand] {
        let data = try Data(contentsOf: jsonURL)
        return try decoder.decode(Array<ExploringBrand>.self, from: data)
    }
}

struct ExploringBrand: Codable, Sendable {
    let image: String
    let name: String
    let destinationURL: String
    let brandCode: String
    let logo: String?
    let website: URL?
}

actor OnceAction<T: Sendable, E: Error> {
    var task: Task<T, Error>?
    let action: @Sendable () async throws -> T
    var isPerformed: Bool { task != nil }
    
    init(action: @Sendable @escaping () async throws -> T) {
        self.action = action
    }
    
    func perform() async throws -> T {
        var t: Task<T, Error> {
            if let task {
                return task
            } else {
                let newTask = Task<T, Error> {
                    return try await action()
                }
                task = newTask
                return newTask
            }
        }
        return try await t.value
    }
}

@propertyWrapper struct OnceView<T> {
    var wrappedValue: T? {
        mutating get {
            defer { value = nil }
            return value
        }
        
        set {
            value = newValue
        }
    }
    
    private var value: T?
    
    init(wrappedValue: T?) {
        self.value = wrappedValue
    }
}

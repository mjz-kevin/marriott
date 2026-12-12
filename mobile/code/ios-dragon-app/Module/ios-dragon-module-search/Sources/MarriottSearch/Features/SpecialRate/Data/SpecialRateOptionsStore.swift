//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/23.
//  

import Foundation
import CommonData
import os
import Synchronization


extension SpecialRate {
    @Observable
    final class OptionsStore: @unchecked Sendable {
        static let _default = Mutex(OptionsStore(altCustomerId: nil))
        static var `default`: OptionsStore {
            return _default.withLock(\.self)
        }
        
        static let DefaultCategaries: [Rate.Category] = [.standard, .points, .seniorDiscount]
        
        private let key = "SpecialRateOptionsKey"
        
        private(set) var options: [Option] = [] {
            didSet {
                if let data = try? jsonEncoder.encode(options), let string = String(data: data, encoding: .utf8) {
                    userDefaults.setValue(string, forKey: key)
                }
            }
        }
        
        private let lock = OSAllocatedUnfairLock()
        
        var selectedOptions: [Option] {
            options.filter(\.isSelected)
        }
        
        let jsonEncoder = JSONEncoder()
        let altCustomerId: String?
        let userDefaults: UserDefaults
        
        init(altCustomerId: String?) {
            self.altCustomerId = altCustomerId
            self.userDefaults = UserDefaults.forUser(altCustomerId: altCustomerId)
            self.options = {
                guard let string = userDefaults.string(forKey: key),
                      let data = string.data(using: .utf8),
                      let decoded = try? JSONDecoder().decode([SpecialRate.Option].self, from: data)
                else {
                    return [
                        Option(
                            category: .standard,
                            desc: LocalizedStringResource.SpecialRate.typeRegularRate.toString(),
                            isSelected: true
                        ),
                        Option(
                            category: .points,
                            desc: LocalizedStringResource.SpecialRate.typePoints.toString(),
                            isSelected: false
                        ),
                        Option(
                            category: .seniorDiscount,
                            desc: LocalizedStringResource.SpecialRate.typeSeniorDiscount.toString(),
                            isSelected: false
                        )
                    ]
                }
                return decoded.map { option in
                    switch option.category {
                    case .standard:
                        return Option(
                            category: option.category,
                            desc: LocalizedStringResource.SpecialRate.typeRegularRate.toString(),
                            isSelected: option.isSelected
                        )
                    case .points:
                        return Option(
                            category: option.category,
                            desc: LocalizedStringResource.SpecialRate.typePoints.toString(),
                            isSelected: option.isSelected
                        )
                    case .seniorDiscount:
                        return Option(
                            category: option.category,
                            desc: LocalizedStringResource.SpecialRate.typeSeniorDiscount.toString(),
                            isSelected: option.isSelected
                        )
                    default: return option
                    }
                }
            }()
        }
        
        func update(_ options: [Option]) {
            lock.withLock {
                self.options = options
            }
        }
        
        func append(_ option: Option) {
            append([option])
        }
        
        func append(_ options: [Option]) {
            lock.withLock {
                self.options.append(contentsOf: options)
            }
        }
        
        func remove(_ category: Rate.Category) {
            lock.withLock {
                options.removeAll(where: { $0.category == category })
            }
        }
        
        func option(for category: Rate.Category) -> Option? {
            return options.first(where: { $0.category == category })
        }
    }
    
    struct Option: Codable, Equatable {
        let category: Rate.Category
        let desc: String
        
        var isSelected: Bool
    }
}

//
//  DevExperimentRepository.swift
//  Common
//
//  Created by Tao on 2026/8/20.
//  

#if DEBUG

import Foundation

public final class DevExperimentRepository: ExperimentRepositoryProtocol, Sendable {
    static let CacheKey = "DevExperimentRepository.experiments"
    
    let repository = QTExperimentRepository()
    
    nonisolated(unsafe) var experiments: [String: AnyExperiment] = [:] {
        didSet {
            storeDevExperiments(experiments)
        }
    }
    nonisolated(unsafe) public var cachedExperiments: [String: AnyExperiment]

    private let queue = DispatchQueue(
        label: "com.marriott.china.ios.DevExperimentRepository",
        qos: .default,
        target: DispatchQueue.global()
    )
    
    init() {
        self.cachedExperiments = Self.fetchDevExperiments()
    }
    
    public func start(appKey: String) {
        repository.start(appKey: appKey)
    }
    
    public func getVariant<T: Experiment>(_ experiment: T) -> T.Variant {
        return queue.sync {
            if let override = self.experiments[experiment.paramName]?.defaultValue.base as? T.Variant {
                return override
            }
            return self.repository.getVariant(experiment)
        }
    }
    
    public func getCachedVariant<T: Experiment>(_ experiment: T) -> T.Variant {
        return self.repository.getVariant(experiment)
    }
    
    public func registeredExperiments() -> [String: AnyExperiment] {
        self.queue.sync {
            return self.experiments
        }
    }
    
    public func register<T: Experiment>(_ experiment: T) {
        queue.async {
            guard self.experiments[experiment.paramName] == nil else { return }
            
            if let cached = self.cachedExperiments[experiment.paramName] {
                self.experiments[experiment.paramName] = AnyExperiment(cached)
            } else {
                self.experiments[experiment.paramName] = AnyExperiment(experiment)
            }
        }
    }
    
    public func update<T: Experiment>(_ experiment: T) {
        queue.async {
            self.experiments[experiment.paramName] = AnyExperiment(experiment)
        }
    }
    
    public func reset<T: Experiment>(_ experiment: T) -> T.Variant {
        return queue.sync {
            let result = ExperimentEntry(paramName: experiment.paramName, defaultValue: self.getCachedVariant(experiment))
            self.experiments[experiment.paramName] = AnyExperiment(result)
            return result.defaultValue
        }
    }
    
    func storeDevExperiments(_ tests: [String: AnyExperiment]) {
        do {
            let encoder = JSONEncoder()
            let json = try String(data: encoder.encode(tests), encoding: .utf8)
            UserDefaults.standard.setValue(json, forKey: Self.CacheKey)
        } catch {
            Log.os.error("Failed to save dev experiments")
        }
    }
    
    static func fetchDevExperiments() -> [String: AnyExperiment] {
        let json = UserDefaults.standard.string(forKey: Self.CacheKey) ?? ""
        return (try? JSONDecoder().decode([String: AnyExperiment].self, from: json.data(using: .utf8)!)) ?? [:]
    }
}

public struct AnyExperimentVariant: ExperimentVariant, Equatable, Codable {
    public let base: any ExperimentVariant
    
    init<V: ExperimentVariant>(base: V) {
        if let anyExperimentVariant = base as? AnyExperimentVariant {
            self.base = anyExperimentVariant.base
        } else {
            self.base = base
        }
    }
    
    public func encode(to encoder: any Encoder) throws {
        var container = try encoder.singleValueContainer()
        
        let dict: [AnyHashable: Any] = [
            "base": base
        ]
        try container.encode(
            JSONSerialization.data(withJSONObject: dict)
        )
    }
    
    public init(from decoder: any Decoder) throws {
        var container = try decoder.singleValueContainer()
        let dict = try JSONSerialization.jsonObject(with: try container.decode(Data.self)) as! [AnyHashable: Any]
        
        let baseValue = dict["base"]!
        if let number = baseValue as? NSNumber {
            if CFGetTypeID(number) == CFBooleanGetTypeID() {
                self.base = number.boolValue
            } else if CFNumberIsFloatType(number) {
                self.base = number.doubleValue
            } else {
                self.base = number.intValue
            }
        } else if let string = baseValue as? String {
            self.base = string
        } else if let dict = baseValue as? [AnyHashable: Any] {
            self.base = dict
        } else {
            self.base = "Failed to initialize ab test \(#file) \(#line)"
        }
    }
    
    public static func == (lhs: Self, rhs: Self) -> Bool {
        if let lHash = (lhs.base as? Hashable)?.hashValue, let rHash = (rhs.base as? Hashable)?.hashValue {
            return lHash == rHash
        } else {
            return false
        }
    }
}

public struct AnyExperiment: Experiment, Codable, Equatable {
    public typealias Variant = AnyExperimentVariant
    
    enum CodingKeys: CodingKey {
        case paramName
        case defaultValue
    }
    
    public let paramName: String
    public let defaultValue: Variant
    
    init<T: Experiment>(_ experiment: T) {
        paramName = experiment.paramName
        if let any = experiment.defaultValue as? AnyExperimentVariant {
            defaultValue = any
        } else {
            defaultValue = AnyExperimentVariant(base: experiment.defaultValue)
        }
    }
    
    public func encode(to encoder: any Encoder) throws {
        var container = try encoder.container(keyedBy: CodingKeys.self)
        try container.encode(paramName, forKey: .paramName)
        try container.encode(defaultValue, forKey: .defaultValue)
    }
    
    public init(from decoder: any Decoder) throws {
        var container = try decoder.container(keyedBy: CodingKeys.self)
        self.paramName = try container.decode(String.self, forKey: .paramName)
        self.defaultValue = try container.decode(AnyExperimentVariant.self, forKey: .defaultValue)
    }
    
    public static func == (lhs: Self, rhs: Self) -> Bool {
        lhs.paramName == rhs.paramName && lhs.defaultValue == rhs.defaultValue
    }
}

#endif

//
//  Experiment.swift
//  Common
//
//  Created by Tao on 8/19/26.
//

import QTCommon
import QTABTestSDK

public protocol ExperimentVariant: Sendable { }

extension Int: ExperimentVariant { }
extension Double: ExperimentVariant { }
extension String: ExperimentVariant { }
extension Bool: ExperimentVariant { }

/// Value 仅支持 String/[String]/Bool/Int/Double 类型, 不支持嵌套
extension Dictionary: ExperimentVariant { }

public protocol Experiment: Sendable {
    associatedtype Variant: ExperimentVariant

    var paramName: String { get }
    var defaultValue: Variant { get }
}

extension Experiment {
    public var variant: Variant { return ExperimentRepository.shared.getVariant(self) }
}

public func RegisterExperiment<T: Experiment>(_ e: T) {
    ExperimentRepository.shared.register(e)
}

public func RegisterExperiments<each T: Experiment>(_ e: repeat each T) {
    for e in repeat (each e) {
        RegisterExperiment(e)
    }
}


public struct ExperimentEntry<Variant: ExperimentVariant>: Experiment {
    public let paramName: String
    public let defaultValue: Variant
    
    public init(paramName: String, defaultValue: Variant) {
        self.paramName = paramName
        self.defaultValue = defaultValue
    }
}

public protocol ExperimentRepositoryProtocol: Sendable {
    func start(appKey: String)
    func getVariant<T: Experiment>(_ e: T) -> T.Variant
    func register<T: Experiment>(_ e: T)
}

public final class ExperimentRepository: Sendable {
#if DEBUG
    public static let shared: ExperimentRepositoryProtocol = DevExperimentRepository()
#else
    public static let shared: ExperimentRepositoryProtocol = QTExperimentRepository()
#endif
}

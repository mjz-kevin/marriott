//
//  QTExperimentRepository.swift
//  Common
//
//  Created by Tao on 2026/8/20.
//  

import QTABTestSDK
import QTCommon

final class QTExperimentRepository: ExperimentRepositoryProtocol {
    init() { }
    
    public func start(appKey: String) {
        QTABTest.start(
            with: QTABTestConfigOptions(
                url: QTConfigure.primaryDomain + "/abtest_results?appkey=" + appKey
            )
        )
    }
    
    func getVariant<T: Experiment>(_ experiment: T) -> T.Variant {
        return QTABTest.sharedInstance.fetchFromCache(
            withParamName: experiment.paramName,
            defaultValue: experiment.defaultValue
        )
        .flatMap { result in
            (result as? [AnyHashable: Any])?["value"] as? T.Variant
        } ?? experiment.defaultValue
    }
    
    func register<T: Experiment>(_ abTest: T) { }
}

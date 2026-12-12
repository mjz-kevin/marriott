//
//  DataController.swift
//  Module
//
//  Created by Alan Downs on 9/25/24.
//

import Foundation
import Combine

protocol DataState {
    
}
protocol ModuleDataError: Error {
    var code: String? { get }
    var title: String? { get }
    var message: String? { get }
}

protocol DataController {
    func execute(action: DataControllerAction)
    func testValuePublisher() -> AnyPublisher<Int, Never>
}

enum DataControllerAction {
    case updateTestValue
}

class TestModuleDataControler: DataController {
    let remoteDataProvider: RemoteDataProvider
    
    var testValueSubject = CurrentValueSubject<Int, Never>(1)
    var dataStateSubject = PassthroughSubject<DataState, Never>()
    
    init() {
        remoteDataProvider = MockDataService()
    }
    
    func execute(action: DataControllerAction) {
        switch action {
        case .updateTestValue:
            updateTestValue()
        }
    }
    
    func testValuePublisher() -> AnyPublisher<Int, Never> {
        testValueSubject
            .eraseToAnyPublisher()
    }
}

extension TestModuleDataControler {
    func updateTestValue() {
        let newTestValue = remoteDataProvider.updateTestValue()
        testValueSubject.send(newTestValue)
    }
}

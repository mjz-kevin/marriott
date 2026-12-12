//
//  File.swift
//  Module
//
//  Created by Alan Downs on 9/25/24.
//

import SwiftUI
import Combine

@Observable
class MainEnvironment {
    private let dataController: DataController
    
    var testValue: Int = 1
    var cancellables = Set<AnyCancellable>()
    
    init(dataController: DataController) {
        self.dataController = dataController
        
        configureData()
    }
    
    func configureData() {
        dataController.testValuePublisher()
            .receive(on: DispatchQueue.main)
            .assign(to: \.testValue, on: self)
            .store(in: &cancellables)
    }
    
    func execute(action: DataControllerAction) {
        dataController.execute(action: action)
    }
}

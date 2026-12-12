//
//  File.swift
//  Module
//
//  Created by Alan Downs on 9/26/24.
//

import Foundation

protocol RemoteDataProvider {
    func updateTestValue() -> Int
}

class MockDataService: RemoteDataProvider {
    var testValue: Int = 1
    
    func updateTestValue() -> Int {
        testValue = testValue + 1
        return testValue
    }
}

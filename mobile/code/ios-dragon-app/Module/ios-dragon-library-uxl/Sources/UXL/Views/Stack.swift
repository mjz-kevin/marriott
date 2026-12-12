//
//  Stack.swift
//  UXL
//
//  Created by Bain Kennedy on 10/27/25.
//

import Foundation

/// A simple stack to manage view models
/// The idea is when a sheet or full screen cover gets something it should be put in here

actor Stack<T> {
    private var t: [T] = []
   
    func current() -> T? {
        return t.last
    }
    
    func push(_ element: T) {
        t.append(element)
    }
    
    @discardableResult func pop() -> T? {
        return t.popLast()
    }
    
    var count: Int {
        return t.count
    }
}





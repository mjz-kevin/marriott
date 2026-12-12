//
//  MboxDelegate.swift
//  MBoxes
//
//  Created by Ethan on 2025/9/3.
//

import Foundation

public protocol MboxDelegate: AnyObject, Sendable {
    
    var defaultParameter: [Mbox.Parameter: String] { get }
}

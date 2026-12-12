//
//  OTPFlow.swift
//  UXL
//
//  Created by Bain Kennedy on 11/7/25.
//

import Foundation

struct OTPResult: Sendable {
    
}

enum OTPError: Error {
    case userCancelled
    case dismissed
}

@Observable
class OTPCoordinator {
    var isPresented: Bool = false
    private var continuation: CheckedContinuation<OTPResult, Error>?
    private var didCompleteOrCancel: Bool = false
    
    enum DismissalReason {
        case completed
        case cancelButton
        case swipeDown
    }
    
    
}

//
//  PaymentMethodService.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 4/4/25.
//

import Foundation
import UXL
import Common
import SwiftUI


// MARK: - Payment Method Errors
enum PaymentMethodServiceError : Error {
    case failed
}

// MARK: - Payment Method Service
protocol PaymentMethodService: Sendable {
    func retrievePaymentMethods() -> AsyncThrowingStream<[UXLPaymentMethodResponse], Error>
    func delete(paymentMethodId: String) async throws
    func add(request: UXLAddPaymentMethodRequest) async throws -> [UXLPaymentMethodResponse]
    func update(paymentMethodId: String, request: UXLEditPaymentMethodRequest) async throws -> [UXLPaymentMethodResponse]
}

// MARK: - Payment Method Observable
@Observable
class PaymentMethods {
    var paymentMethods: [UXLPaymentMethodResponse]?

    var fetching: Bool = false
    
    private let service: PaymentMethodService
    
    init(service: PaymentMethodService = MockPaymentMethodService()) {
        self.service = service
    }
    
    @MainActor
    func refresh() async throws {
        fetching = true
        defer { fetching = false }
        let retreivedMethods = service.retrievePaymentMethods()
       
        for try await methods in retreivedMethods {
            self.paymentMethods = methods
        }
    }
}



// MARK: - Payment Methods Preview Traits
struct PaymentMethodsTrait: PreviewModifier {
    static func makeSharedContext() -> PaymentMethods {
        return PaymentMethods(service: MockPaymentMethodService())
    }
    
    func body(content: Content, context: PaymentMethods) -> some View {
        content
            .environment(context)
    }
}


extension PreviewTrait where T == Preview.ViewTraits {
    static var mockPaymentMethods: Self = .modifier(PaymentMethodsTrait())
}

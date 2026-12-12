//
//  MockPaymentMethodService.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/24/25.
//

@testable import Loyalty
import Common

typealias PaymentStreamHandler = (String) -> AsyncThrowingStream<[UXLPaymentMethodResponse], Error>
typealias PaymentModifyHandler = (String, PaymentMethodEditScreen.PaymentMethodForm) async throws -> Void


//struct MockPaymentMethodService: PaymentMethodService {
//    let streamHandler: PaymentStreamHandler
//    let addHandler: PaymentModifyHandler
//    let updateHandler: PaymentModifyHandler
//    
//    var altCustomerId: String
//    
//    init(
//        altCustomerId: String = "fake-customer-id",
//        streamHandler: @escaping PaymentStreamHandler = { _ in  AsyncThrowingStream { $0.yield([]); $0.finish() } },
//        addHandler: @escaping PaymentModifyHandler = { _, _ in },
//        updateHandler: @escaping PaymentModifyHandler = { _, _ in },
//        
//    ) {
//        self.altCustomerId = altCustomerId
//        self.streamHandler = streamHandler
//        self.addHandler = addHandler
//        self.updateHandler = updateHandler
//    }
//    
//    func retrievePaymentMethods() -> AsyncThrowingStream<[UXLPaymentMethodResponse], Error> {
//        streamHandler(altCustomerId)
//    }
//    
//    func add(paymentMethod: PaymentMethodForm) async throws -> [UXLPaymentMethodResponse] {
//        try await addHandler(altCustomerId, paymentMethod)
//        
//        return []
//    }
//    
//    func update(paymentMethod: PaymentMethodForm) async throws -> [UXLPaymentMethodResponse] {
//        try await updateHandler(altCustomerId, paymentMethod)
//        
//        return []
//    }
//}
//
//


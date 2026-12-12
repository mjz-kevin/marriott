//
//  EAPIPaymentMethodService.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/24/25.
//

import Common
import Foundation
import UXL

struct EAPIPaymentMethodService: PaymentMethodService {    
    let restSync: RestAsync
    let altCustomerId: String
    
    func retrievePaymentMethods() -> AsyncThrowingStream<[UXLPaymentMethodResponse], Error> {
        AsyncThrowingStream { continuation in
            Task {
                let path = "/v3/consumers/\(altCustomerId)/payment-methods"
                let queryParams = [
                    "version": "3.1"
                ]
                
                let result: Result<UXLPaymentMethodsResponse, EAPIError> = await restSync.request(method: .GET, path: path, params: queryParams)
                
                switch result {
                case .success(let paymentResponse):
                    continuation.yield(paymentResponse.paymentMethods)
                    
                case .failure(let apiError):
                    continuation.finish(throwing: apiError)
                }
                
                continuation.finish()
            
            }
        }
    }
    
    func delete(paymentMethodId: String) async throws {
        let path = "/v3/consumers/\(altCustomerId)/payment-methods/\(paymentMethodId)"
        let queryParams = [
            "version": "3.1"
        ]
        
        let result: Result<UXLEmptyResponse, EAPIError> = await restSync.request(method: .DELETE, path: path, params: queryParams)
        
        switch result {
        case .success:
            return
            
        case .failure(let apiError):
            throw apiError
        }
    }
    
    func add(request: UXLAddPaymentMethodRequest) async throws -> [UXLPaymentMethodResponse] {
        let path = "/v3/consumers/\(altCustomerId)/payment-methods"
        let queryParams = [
            "version": "3.1"
        ]

        let result: Result<UXLPaymentMethodsResponse, EAPIError> = await restSync.request(
            method: .POST,
            path: path,
            headers: AccertifyProfileHeaders.make(),
            params: queryParams,
            body: request
        )
        
        switch result {
        case .success(let paymentResponse):
            return paymentResponse.paymentMethods
            
        case .failure(let apiError):
            throw apiError
        }
    }
    
    func update(paymentMethodId: String, request: UXLEditPaymentMethodRequest) async throws -> [UXLPaymentMethodResponse] {
        let path = "/v3/consumers/\(altCustomerId)/payment-methods/\(paymentMethodId)"
        let queryParams = [
            "version": "3.1"
        ]
        
        let result: Result<UXLPaymentMethodsResponse, EAPIError> = await restSync.request(
            method: .PATCH,
            path: path,
            headers: AccertifyProfileHeaders.make(),
            params: queryParams,
            body: request
        )
        
        switch result {
        case .success(let paymentResponse):
            return paymentResponse.paymentMethods
            
        case .failure(let apiError):
            throw apiError
        }
    }
}

/// Client-generated Maglev/Accertify IDs for profile (wallet) payment writes.
/// Matches Android `AccertifyRepository` profile flow. Maglev SDK is not integrated;
/// Android still sends these locally generated values even when the SDK is skipped.
enum AccertifyProfileHeaders {
    static let paymentTrackingID = "X-Payment-Tracking-ID"
    static let deviceTrackingToken = "X-Device-Tracking-Token"

    static func make(now: Date = Date()) -> [String: String] {
        [
            paymentTrackingID: "\(UUID().uuidString)_\(profileTimestamp(now))",
            deviceTrackingToken: "mob_ios_\(UUID().uuidString)"
        ]
    }

    private static func profileTimestamp(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.dateFormat = "HHmmss"
        return formatter.string(from: date)
    }
}




//{
//  "panLast4": "4242",
//  "ccNumber": "4242424242424242",
//  "memberInformation": {
//    "memberEmailAddress": "JMKEN093@MARRIOTT.COM",
//    "memberCountry": "US",
//    "memberCity": "THOUSAND OAKS",
//    "memberId": "558456812",
//    "memberLevel": "MRD",
//    "memberPostalCode": "91320"
//  },
//  "paymentIssuerType": {
//    "code": "V"
//  },
//  "paymentMethodType": {
//    "code": "CCRD"
//  },
//  "nickname": "TEST CARD 2",
//  "purpose": {
//    "code": "P"
//  },
//  "cvvCode": "",
//  "billingAddress": {
//    "postalCode": "91320"
//  },
//  "expiration": {
//    "month": 5,
//    "year": 2027
//  },
//  "preferred": false
//}



/**
 // /v3/payment-methods
 {
   "type": {
     "code": "5.PMT"
   },
   "billingAddress": {
     "postalCode": "91320"
   },
   "creditCards": [
     {
       "number": "4444111144441111",
       "cardHolderName": "Card on File",
       "cvvCode": "",
       "type": {
         "code": "V"
       },
       "expiration": {
         "month": 3,
         "year": 2029
       }
     }
   ]
 }
 */

/**
 {
   "id": "f7e5e20d-8015-4fda-af7c-788c38049ee8",
   "createTimestamp": "2025-04-04 23:05:07.600973"
 }
 */



/**
 {
   "panLast4": "1111",
   "ccNumber": "4444111144441111",
   "memberInformation": {
     "memberEmailAddress": "JMKEN093@MARRIOTT.COM",
     "memberCountry": "US",
     "memberCity": "THOUSAND OAKS",
     "memberId": "558456812",
     "memberLevel": "MRD",
     "memberPostalCode": "91320"
   },
   "paymentIssuerType": {
     "code": "V"
   },
   "paymentMethodType": {
     "code": "CCRD"
   },
   "purpose": {
     "code": "P"
   },
   "cvvCode": "",
   "billingAddress": {
     "postalCode": "91320"
   },
   "expiration": {
     "month": 3,
     "year": 2029
   },
   "preferred": true
 }
 */






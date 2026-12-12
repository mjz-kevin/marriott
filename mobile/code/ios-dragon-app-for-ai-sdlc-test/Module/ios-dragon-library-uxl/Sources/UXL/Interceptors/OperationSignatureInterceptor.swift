//
//  OperationSignatureInterceptor.swift
//  UXL
//
//  Created by Bain Kennedy on 5/13/25.
//

import Foundation
import Apollo


struct OperationSignatureInterceptor: GraphQLInterceptor {
    
    let appNameProvider: @Sendable () -> String
    let appVersion = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "Test"
    
    
    init(appNameProvider: @Sendable @escaping () -> String) {
        self.appNameProvider = appNameProvider
    }
    
    func intercept<Request: GraphQLRequest>( request: Request, next: NextInterceptorFunction<Request> ) async throws -> InterceptorResultStream<Request> {
        var mutatingRequest = request
       
        let currentEndpoint = request.graphQLEndpoint
        let operationName = Request.Operation.operationName
        
        if !currentEndpoint.path.contains(operationName) {
            let url = request.graphQLEndpoint
                .appendingPathComponent("query")
                .appendingPathComponent(operationName)

            mutatingRequest.graphQLEndpoint = url
        }
        
        UXLUtility.log("Request: \(mutatingRequest.graphQLEndpoint.absoluteString)")
    
        mutatingRequest.addHeader(name: "graphql-operation-name", value: operationName)

        if let signature = GQLOperationSignatures.getSignature(for: operationName) {
            mutatingRequest.addHeader(name: "graphql-operation-signature", value: signature)
        } else {
            #if DEBUG
                UXLUtility.log("⚠️ WARNING: No signature found for operation '\(operationName)'. Request may be rejected in production.")
            #endif
        }

        mutatingRequest.addHeader(name: "apollographql-client-name", value: appNameProvider())
        mutatingRequest.addHeader(name: "apollographql-client-version", value: appVersion)
        
        return await next(mutatingRequest)
    }
}



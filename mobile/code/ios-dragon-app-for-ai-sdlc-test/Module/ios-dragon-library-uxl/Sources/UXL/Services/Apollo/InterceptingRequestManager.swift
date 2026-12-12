//
//  InterceptingRequestManager.swift
//  UXL
//
//  Created by Bain Kennedy on 1/15/25.
//

import Apollo

//actor InterceptingRequestManager {
//    private var pendingRequests: [AnyPendingRequest] = []
//    
//    func enqueue<Operation: GraphQLOperation>(
//        chain: RequestChain,
//        request: HTTPRequest<Operation>,
//        completion: @escaping (Result<GraphQLResult<Operation.Data>, Error>) -> Void
//    ) {
//        let box = PendingRequest(chain: chain, request: request, completion: completion)
//        pendingRequests.append(box)
//    }
//    
//    func retryAllPending() {
//        let toRetry = pendingRequests
//        pendingRequests.removeAll()
//        
//        for requestBox in toRetry {
//            requestBox.retry()
//        }
//    }
//    
//    func failAllPending(with error: Error) {
//        let toFail = pendingRequests
//        pendingRequests.removeAll()
//        
//        for requestBox in toFail {
//            requestBox.fail(error)
//            
//        }
//    }
//}

////
////  PendingRequest.swift
////  UXL
////
////  Created by Bain Kennedy on 1/15/25.
////
//
//import Apollo
//
//protocol AnyPendingRequest: AnyObject {
//    /// Called when you're ready to retry
//    func retry()
//    
//    /// Called when the refresh fails and we need to fail the original completion
//    func fail(_ error: Error)
//}
//
//
///// A typed container for one pending request, plus its typed completion.
//final class PendingRequest<Operation: GraphQLOperation>: AnyPendingRequest, @unchecked Sendable {
//    let chain: RequestChain
//    var request: HTTPRequest<Operation>
//    let completion: (Result<GraphQLResult<Operation.Data>, Error>) -> Void
//    
//    init(
//        chain: RequestChain,
//        request: HTTPRequest<Operation>,
//        completion: @escaping (Result<GraphQLResult<Operation.Data>, Error>) -> Void
//    ) {
//        self.chain = chain
//        self.request = request
//        self.completion = completion
//    }
//    
//    func retry() {
//        // Use `chain.retry` to rerun the entire interceptor chain
//        chain.retry(request: request, completion: completion)
//    }
//    
//    func fail(_ error: Error) {
//        completion(.failure(error))
//    }
//}

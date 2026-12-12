//
//  AuthInterceptorActor.swift
//  UXL
//
//  Created by Bain Kennedy on 12/27/24.
//

import Apollo
import Foundation

/* Commenting out experimental code
 
final class NewAuthInterceptor: ApolloInterceptor {
    public var id: String = UUID().uuidString
    
    private let credentialService: OldCredentialService
    private let interceptorActor: InterceptingRequestManager
    private let skipOperations: [String] = [
        UXLGraph.IOSChinaRefreshAccessTokenQuery.operationName
    ]
    
    init(credentialService: OldCredentialService, interceptorActor: InterceptingRequestManager = InterceptingRequestManager()) {
        self.credentialService = credentialService
        self.interceptorActor = interceptorActor
    }
    
    func interceptAsync<Operation>(
        chain: RequestChain,
        request: HTTPRequest<Operation>,
        response: HTTPResponse<Operation>?,
        completion: @escaping (Result<GraphQLResult<Operation.Data>, Error>) -> Void
    ) where Operation: GraphQLOperation {
        /// Just ignore if this is the RefreshTokenQuery...
        if skipOperations.contains(Operation.operationName) {
            chain.proceedAsync(request: request, response: response, interceptor: self, completion: completion)
            return
        }
        
        Task {
            if let credential = await credentialService.credentials {
                request.addHeader(name: "Authorization", value: "Bearer \(credential.accessToken)")
            }
            
            chain.proceedAsync(request: request, response: response, interceptor: self) { [weak self] result in
                guard let self = self else {
                    completion(result)
                    return
                }
                
                switch result {
                case .failure(let error):
                    if self.isTokenExpiredError(error) {
                        Task {
                            await self.interceptorActor.enqueue(
                                chain: chain,
                                request: request,
                                completion: completion
                            )
                            
                            let success = await self.credentialService.refreshIfNeeded()
                            if success, let credential = await self.credentialService.credentials {
                                print("Credential: \(credential.accessToken)")
                                await self.interceptorActor.retryAllPending()
                            } else {
                                await self.interceptorActor.failAllPending(with: error)
                            }
                        }
                    } else {
                        completion(.failure(error))
                    }
                case .success:
                    completion(result)
                }
            }
        }
    }
    
    private func isTokenExpiredError(_ error: Error) -> Bool {
        // check for 401 or custom GraphQL error, etc.
        return false
    }
    
}

*/

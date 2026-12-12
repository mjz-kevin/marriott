//
//  AnyHashableRequest.swift
//  UXL
//
//  Created by Bain Kennedy on 12/27/24.
//

import Apollo
import Foundation


/// AnyHashableRequest is used to store any GraphQL Operation for storage in a collection.
/// 
//struct AnyHashableRequest: Hashable {
//    private let box: AnyHashableRequestBox
//    
//    init<Operation: GraphQLOperation>(_ request: HTTPRequest<Operation>) {
//        self.box = RequestBox(request)
//    }
//    
//    func asHTTPRequest<Operation: GraphQLOperation>() -> HTTPRequest<Operation> {
//        guard let request = box.asHTTPRequest() as? HTTPRequest<Operation> else {
//            fatalError("Could not retreive box, type mismatch?")
//        }
//        
//        return request
//    }
//    
//    static func == (lhs: AnyHashableRequest, rhs: AnyHashableRequest) -> Bool {
//        lhs.box.isEqual(rhs.box)
//    }
//    
//    func hash(into hasher: inout Hasher) {
//        box.hash(into: &hasher)
//    }
//}
//
//
//private protocol AnyHashableRequestBox {
//    func asHTTPRequest() -> Any
//    func isEqual(_ other: AnyHashableRequestBox) -> Bool
//    func hash(into hasher: inout Hasher)
//}
//
//private final class RequestBox<Operation: GraphQLOperation>: AnyHashableRequestBox {
//    let request: HTTPRequest<Operation>
//    
//    init(_ request: HTTPRequest<Operation>) {
//        self.request = request
//    }
//    
//    func asHTTPRequest() -> Any {
//        return request
//    }
//    
//    func isEqual(_ other: any AnyHashableRequestBox) -> Bool {
////        guard let otherBox = other as? RequestBox<Operation> else { return false }
//        
//        return false
//    }
//    
//    func hash(into hasher: inout Hasher) {
//        
//    }
//    
//    
//}

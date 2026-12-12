//
//  GraphQLAuthKind.swift
//  UXL
//

import Apollo

/// This is an operation that can utilize both tokens. A Bearer token and Basic combined
public protocol TwoTokenOperation: GraphQLOperation {}

/// This topic will override and only allow a basic auth token
public protocol BasicAuthOnlyOperation: GraphQLOperation {}

/// This topic is for Guest Auth Services
public protocol GuestAuthOperation: GraphQLOperation {}

/// This topic is for DTT Booking Operations
public protocol UXLBookingOperation: GraphQLOperation {}

/// This topic is for DTT Trips Operations
public protocol UXLTripsOperation: GraphQLOperation {}

/// How a GraphQL operation authenticates. Header formatting lives on `GraphQLAuthorizationInterceptor`.
enum GraphQLAuthKind {
    case normal
    case basicAuthOnlyOperation
    case twoTokenOperation
    
    init(with operation: any GraphQLOperation) {
        let type = type(of: operation)
        
        if type is any BasicAuthOnlyOperation.Type || type is any GuestAuthOperation.Type {
            self = .basicAuthOnlyOperation
        } else if type is any TwoTokenOperation.Type {
            self = .twoTokenOperation
        } else {
            self = .normal
        }
    }
}

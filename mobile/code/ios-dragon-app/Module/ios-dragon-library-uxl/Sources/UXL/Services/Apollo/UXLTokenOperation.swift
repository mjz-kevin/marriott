//
//  UXLTokenOperation.swift
//  UXL
//
//  Created by Bain Kennedy on 2/14/25.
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

//
//  UXLDTTMigrationStatusInterceptor.swift
//  UXL
//
//  Created by Bain Kennedy on 11/12/25.
//


import Foundation
import Apollo
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

/// The Status Repo
actor DTTMigrationStatusRepository {
    /// This is the last received item
    var current: String?
    
    var propertyCodeRepo: [String: String] = [:]
    
    func status(for propertyCode: String? = nil) -> String? {
        if let propertyCode, let statusValue = propertyCodeRepo[propertyCode]  {
            return statusValue
        }
        
        // API will return whatever uxl-migration-status in the response header if we passed it in the request header, even when it's a wrong header. Therefore, we must be very careful when adding header in request, can't simply use the latest(current) one.
//        return current
        return nil
    }
    
    func update(with status: String, propertyCode: String? = nil) {
        self.current = status
        
        if let propertyCode {
            propertyCodeRepo[propertyCode] = status
        }
    }
}

public extension TaskLocal where Value == String? {
    @TaskLocal
    static var propertyCode: String? = nil
}

public func wrapPropertyCode<T>(_ propertyCode: String? = nil, operation: @Sendable () async throws -> T) async rethrows -> T {
    if let propertyCode {
        let response = try await TaskLocal.$propertyCode.withValue(propertyCode) {
            return try await operation()
        }
        return response
    } else {
       return try await operation()
    }
}


struct UXLDTTMigrationStatusInterceptor: HTTPInterceptor {
    let migrationHeader = "uxl-migration-status"
    let propertyCodeHeader = "x-property-code"

    let repo: DTTMigrationStatusRepository
    
    func intercept(request: URLRequest, next: @Sendable (URLRequest) async throws -> Apollo.HTTPResponse) async throws -> Apollo.HTTPResponse {
        var mutatedRequest = request

        if let migrationStatus = await repo.status(for: TaskLocal.propertyCode) {
            mutatedRequest.setValue(migrationStatus, forHTTPHeaderField: migrationHeader)
        }

        if let propertyCode = TaskLocal.propertyCode {
            mutatedRequest.setValue(propertyCode, forHTTPHeaderField: propertyCodeHeader)
        }

        return try await next(mutatedRequest)
            .mapChunks { (response, data) in
                if let migrationHeaderValue = response.value(forHTTPHeaderField: migrationHeader) {
                    await repo.update(with: migrationHeaderValue, propertyCode: TaskLocal.propertyCode)
                }
                
                return data
            }
    }
}


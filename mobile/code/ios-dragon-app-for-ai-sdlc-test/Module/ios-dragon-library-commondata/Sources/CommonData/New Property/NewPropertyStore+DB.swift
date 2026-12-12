
import Foundation
import UXL
import CoreData
import Synchronization

extension NewPropertyStore {
    func fetchProperties(ids: [String]) async throws {
        let propertyFragments = try await propertyService.propertyBasicInfo(for: ids)
        for propertyFragment in propertyFragments {
            let property = Property(id: propertyFragment.id)
            property.update(from: propertyFragment)
            await self.modelContext.insert(property)
        }
        try modelContext.save()
    }
    
    nonisolated public func fetchAllProperties() throws {
        let ids = try Task.immediateDetachedTask {
            await self.fetchAllMarshaCode()
        }
        
        let amountOfIdsPerRequest = 50
        
        let queue = OperationQueue()
        queue.maxConcurrentOperationCount = 10
        
        print("NewPropertyStore:Start \(modelContainer.configurations.first?.url)" )
        for offset in stride(from: 0, to: ids.count, by: 50) {
            queue.addOperation {
                var isSuccessful = false
                while !isSuccessful {
                    do {
                        try Task.immediateDetachedTask {
                            try await self.fetchProperties(ids: Array(ids[offset..<min(offset + 50, ids.count)]))
                        }
                        isSuccessful = true
                        print("NewPropertyStore: \(offset)..<\(offset + 50)" )
                    } catch {
                        print(error)
                    }
                }
            }
        }
        
        queue.waitUntilAllOperationsAreFinished()
        
        print("NewPropertyStore:Done \(modelContainer.configurations.first?.url)" )
    }
    
    nonisolated public func fetchAllMarshaCode() -> [String] {
        struct Queries: Codable {
            struct Query: Codable {
                let id: String
                let values: [String]
            }
            
            let queries: [Query]
        }
        
        struct Response: Codable {
            struct Property: Codable {
                let id: String
            }
            let properties: [Property]
        }
        let allIds = Mutex(Set<String>())
        
        let queue = OperationQueue()
        queue.maxConcurrentOperationCount = 10
        
        for offset in stride(from: 0, to: 10415, by: 100) {
            queue.addOperation {
                var isSuccessful = false
                while !isSuccessful {
                    do {
                        let ids = try Task.immediateDetachedTask {
                            let result: Result<Response, EAPIError> = try await self.propertyService.fetcher.request(
                                method: .POST,
                                path: "/v2/queries/properties",
                                params: [
                                    "offset": "\(offset)",
                                    "limit": "100"
                                ],
                                body: Queries(queries: [Queries.Query(id: "number-in-party", values: ["1"])])
                            )
                            
                            return try result.get().properties.map(\.id)
                        }
                        
                        allIds.withLock { allIds in
                            ids.forEach { id in
                                allIds.insert(id)
                            }
                        }
                        isSuccessful = true
                        print("NewPropertyStore: fetchMarshaCode: \(offset)..<\(offset + 100) Fetched")
                    } catch {
                        
                    }
                }
            }
        }

        queue.waitUntilAllOperationsAreFinished()
        let codes = allIds.withLock(\.self).sorted()
        print("NewPropertyStore: fetchAllMarshaCode: All Codes are Fetched")
        return codes
    }
}

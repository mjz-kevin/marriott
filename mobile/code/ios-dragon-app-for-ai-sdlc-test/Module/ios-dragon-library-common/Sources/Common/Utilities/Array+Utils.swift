//
//  Array+Utils.swift
//  Common
//
//  Created by Ethan on 2025/6/4.
//

import Foundation

/// let array = [0, 1, 2]
/// if let item = array[safe: 5] {
///     print("unreachable")
/// }
public extension Array {

    subscript(safe index: Index) -> Element? {
        startIndex <= index && index < endIndex ? self[index] : nil
    }
}


public extension Array where Element: Sendable {
    /**
     Transforms the elements of the array in parallel and returns an array
     containing only the non-nil results, maintaining the original order.

     - Parameter transform: An asynchronous, sendable closure that transforms
       an element and returns an optional result.
     - Returns: An array of the non-nil transformed elements.
    */
    func concurrentCompactMap<Transformed>(
        _ transform: @escaping @Sendable (Element) async throws -> Transformed?
    ) async rethrows -> [Transformed] where Transformed: Sendable {
        
        // Use withThrowingTaskGroup to execute the transformations concurrently.
        return try await withThrowingTaskGroup(of: (index: Int, result: Transformed?).self) { group in
            
            // We use an index to track the original position, as results
            // come back in an unpredictable order.
            
            // 1. Add a task for each element, including its original index.
            for (index, element) in self.enumerated() {
                group.addTask {
                    let transformed = try await transform(element)
                    return (index: index, result: transformed)
                }
            }

            // 2. Collect the results as they complete.
            var orderedResults: [(index: Int, result: Transformed?)] = []
            orderedResults.reserveCapacity(self.count)
            
            for try await item in group {
                orderedResults.append(item)
            }
            
            // 3. Sort by the original index and then compact the map to filter out nils.
            return orderedResults
                .sorted { $0.index < $1.index }
                .compactMap { $0.result }
        }
    }
}

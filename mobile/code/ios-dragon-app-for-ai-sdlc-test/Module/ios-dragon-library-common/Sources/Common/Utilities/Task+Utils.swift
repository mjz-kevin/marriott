//
//  Task+Utils.swift
//  Common
//
//  Created by Tao on 2026/3/25.
//  

import Foundation
import Synchronization

public struct ImmediateError: Error { }

extension Task where Failure == any Error {
    public static func immediateDetachedTask(
        name: String? = nil,
        priority: TaskPriority? = nil,
        executorPreference taskExecutor: consuming (any TaskExecutor)? = nil,
        operation: sending @escaping @isolated(any) () async throws -> Success
    ) throws -> Success {
        let task: Task<Success, Failure> = Task.detached(
            name: name,
            executorPreference: taskExecutor,
            priority: priority,
            operation: operation
        )
        
        let semaphore = DispatchSemaphore(value: 0)
        let mutex = Mutex<Result<Success, Failure>?>(nil)
        Task<Void, Never>.detached {
            let taskResult = await task.result
            mutex.withLock { result in
                result = taskResult
            }
            semaphore.signal()
        }
        semaphore.wait()
        
        guard let result = mutex.withLock(\.self) else {
            throw ImmediateError()
        }
        switch result {
        case .success(let value):
            return value
        case .failure(let error):
            throw error
        }
    }
}

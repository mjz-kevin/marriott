//
//  CommonTask.swift
//  DragonApp
//
//  Created by Tao on 2025/12/22.
//

import Foundation
import Combine
import Synchronization

public protocol CommonTask: Sendable {
    func waitUntilFinished() -> ExecutionObservation
    func execute() async
}

public final class ExecutionObservation: CommonTask {
    fileprivate let execution: @Sendable () async -> Void
    
    public init() {
        execution = { }
    }
    
    public init(execution: @Sendable @escaping () async -> Void) {
        self.execution = execution
    }
    
    public func waitUntilFinished() -> ExecutionObservation { self }
    
    public func execute() async {
        await execution()
    }
}

extension CommonTask {
    public func timeout(_ duration: TimeInterval) -> some CommonTask {
        return ParellelTask(strategy: .first, [self, DurationTask(duration)])
    }
    
    public func delay(_ duration: TimeInterval) -> some CommonTask {
        return SequentialTask([DurationTask(duration), self])
    }
}

extension Optional: CommonTask where Wrapped: CommonTask {
    public func execute() async {
        await self?.execute()
    }
    
    public func waitUntilFinished() -> ExecutionObservation {
        self?.waitUntilFinished() ?? ExecutionObservation()
    }
}

public actor StandardTask: CommonTask {
    nonisolated let taskContainer = Mutex(CurrentValueSubject<Task<Void, Never>?, Never>(nil))
    private(set) var action: @Sendable () async -> Void
    
    public init(_ action: @Sendable @escaping () async -> Void) {
        self.action = action
    }

    public func execute() async {
        var task: Task<Void, Never> {
            if let t = taskContainer.withLock(\.value) {
                return t
            } else {
                let t = Task { await action() }
                taskContainer.withLock(\.self).send(t)
                return t
            }
        }
        
        await withTaskCancellationHandler(
            operation: { await task.value },
            onCancel: { task.cancel() }
        )
    }
    
    public nonisolated func waitUntilFinished() -> ExecutionObservation {
        struct TaskPublisher: @unchecked Sendable {
            let publisher: CurrentValueSubject<Task<Void, Never>?, Never>
        }
        
        let taskPublisher = TaskPublisher(publisher: taskContainer.withLock(\.self)) //.withLock(\.self)
        return ExecutionObservation { [taskPublisher] in
            struct Values: @unchecked Sendable {
                let passthroughSubject: PassthroughSubject<Task<Void, Never>, Never>
                let cancellable: AnyCancellable
                let subject: PassthroughSubject<Void, Never>
            }
            
            let passthroughSubject = PassthroughSubject<Task<Void, Never>, Never>()
            let cancellable = taskPublisher.publisher.compactMap(\.self).first().subscribe(passthroughSubject)
            let subject = PassthroughSubject<Void, Never>()
            
            let values = Values(
                passthroughSubject: passthroughSubject,
                cancellable: cancellable,
                subject: subject
            )
            
            return await withTaskCancellationHandler(
                operation: {
                    for await task in passthroughSubject.values {
                        Task {
                            await task.value
                            values.subject.send(completion: .finished)
                        }
                        _ = await values.subject.values.collect()
                        return
                    }
                },
                onCancel: {
                    values.subject.send(completion: .finished)
                    values.cancellable.cancel()
                    values.passthroughSubject.send(completion: .finished)
                }
            )
        }
    }
}

public struct DurationTask: CommonTask {
    public let task: StandardTask
    
    public init(_ duration: TimeInterval) {
        self.task = StandardTask { try? await Task.sleep(for: .seconds(duration)) }
    }
    
    public func execute() async {
        await task.execute()
    }
    
    public func waitUntilFinished() -> ExecutionObservation {
        task.waitUntilFinished()
    }
}

public struct SequentialTask: CommonTask {
    let task: StandardTask
    
    public init(_ launchers: [any CommonTask]) {
        self.task = StandardTask {
            for launcher in await launchers {
                if Task.isCancelled { return }
                await launcher.execute()
            }
        }
    }
    
    public func execute() async {
        await task.execute()
    }
    
    public func waitUntilFinished() -> ExecutionObservation {
        task.waitUntilFinished()
    }
}

public struct ParellelTask: CommonTask {
    public struct Strategy : Sendable {
        let handler: @Sendable (inout TaskGroup<Void>) async -> Void
        
        public init(handler: @Sendable @escaping (inout TaskGroup<Void>) async -> Void) {
            self.handler = handler
        }
        
        public func callAsFunction(_ group: inout TaskGroup<Void>) async {
            await handler(&group)
        }
        
        public static let all = Strategy { await $0.waitForAll() }
        public static let first = prefix(1)
        public static func prefix(_ n: Int) -> Strategy {
            Strategy {
                _ = await $0.prefix(n).collect()
                $0.cancelAll()
            }
        }
    }
    
    public let task: StandardTask
    
    public init(strategy: Strategy = .all, _ launchers: [any CommonTask]) {
        self.task = StandardTask {
            await withTaskGroup { group in
                for launcher in launchers {
                    group.addTask {
                        await launcher.execute()
                    }
                }
                await strategy(&group)
            }
        }
    }
    
    public func execute() async {
        await task.execute()
    }
    
    public func waitUntilFinished() -> ExecutionObservation {
        task.waitUntilFinished()
    }
}


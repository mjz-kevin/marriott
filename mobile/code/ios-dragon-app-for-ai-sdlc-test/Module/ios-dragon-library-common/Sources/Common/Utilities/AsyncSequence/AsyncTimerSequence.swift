//
//  AsyncTimerSequence.swift
//  Common
//
//  Created by Paul Kim on 10/24/25.
//

import Foundation

/// An `AsyncSequence` that produces elements at regular intervals.
public struct AsyncTimerSequence<C: Clock>: AsyncSequence {
    public typealias Element = C.Instant

    let clock: C
    let interval: C.Instant.Duration
    let tolerance: C.Instant.Duration?
    let startTime: C.Instant?
    let endTime: C.Instant?

    /// Create an `AsyncTimerSequence` with a given repeating interval.
    /// - Parameters:
    ///   - interval: The duration between each timer event.
    ///   - tolerance: The allowed timing variance for each timer event.
    ///   - clock: The clock to use for timing.
    ///   - startTime: Optional start time. If provided, the first event will occur at this time, then repeat at the specified interval.
    ///   - endTime: Optional end time. If provided, the sequence will stop after this time is reached.
    public init(
        interval: C.Instant.Duration,
        tolerance: C.Instant.Duration? = nil,
        clock: C,
        startTime: C.Instant? = nil,
        endTime: C.Instant? = nil
    ) {
        self.clock = clock
        self.interval = interval
        self.tolerance = tolerance
        self.startTime = startTime
        self.endTime = endTime
    }

    public func makeAsyncIterator() -> Iterator {
        Iterator(
            interval: interval,
            tolerance: tolerance,
            clock: clock,
            startTime: startTime,
            endTime: endTime
        )
    }

    public struct Iterator: AsyncIteratorProtocol {
        var clock: C?
        let interval: C.Instant.Duration
        let tolerance: C.Instant.Duration?
        let startTime: C.Instant?
        let endTime: C.Instant?
        var last: C.Instant?

        init(
            interval: C.Instant.Duration,
            tolerance: C.Instant.Duration?,
            clock: C,
            startTime: C.Instant?,
            endTime: C.Instant?
        ) {
            self.clock = clock
            self.interval = interval
            self.tolerance = tolerance
            self.startTime = startTime
            self.endTime = endTime
        }

        public mutating func next() async -> C.Instant? {
            guard let clock = self.clock else {
                return nil
            }

            // Determine the next target time
            let next: C.Instant
            if let last = self.last {
                // Subsequent iterations: advance by interval
                next = last.advanced(by: self.interval)
            } else if let startTime = self.startTime {
                // First iteration with explicit start time
                next = startTime
            } else {
                // First iteration without start time: use now + interval
                next = clock.now.advanced(by: self.interval)
            }

            // Sleep until the target time
            do {
                try await clock.sleep(until: next, tolerance: self.tolerance)
            } catch {
                self.clock = nil
                return nil
            }

            let now = clock.now
            self.last = next

            // Check if we've reached or passed the end time (after yielding this value)
            if let endTime = self.endTime, next >= endTime {
                self.clock = nil
            }

            return now
        }
    }
}

extension AsyncTimerSequence: Sendable where C: Sendable {}

@available(*, unavailable)
extension AsyncTimerSequence.Iterator: Sendable {}

extension AsyncTimerSequence {
    /// Create an `AsyncTimerSequence` with a given repeating interval.
    public static func repeating(
        every interval: C.Instant.Duration,
        tolerance: C.Instant.Duration? = nil,
        clock: C,
        startingAt startTime: C.Instant? = nil,
        endingAt endTime: C.Instant? = nil
    ) -> AsyncTimerSequence<C> {
        AsyncTimerSequence(
            interval: interval,
            tolerance: tolerance,
            clock: clock,
            startTime: startTime,
            endTime: endTime
        )
    }
}

extension AsyncTimerSequence where C == SuspendingClock {
    /// Create an `AsyncTimerSequence` with a given repeating interval using a SuspendingClock.
    public static func repeating(
        every interval: Duration,
        tolerance: Duration? = nil,
        startingAt startDate: Date? = nil,
        endingAt endDate: Date? = nil
    ) -> AsyncTimerSequence<SuspendingClock> {
        let clock = SuspendingClock()
        let startTime = startDate.map { date in
            clock.now.advanced(by: .seconds(date.timeIntervalSinceNow))
        }
        let endTime = endDate.map { date in
            clock.now.advanced(by: .seconds(date.timeIntervalSinceNow))
        }

        return AsyncTimerSequence(
            interval: interval,
            tolerance: tolerance,
            clock: clock,
            startTime: startTime,
            endTime: endTime
        )
    }

    /// Create an `AsyncTimerSequence` with a given repeating interval and duration using a SuspendingClock.
    public static func repeating(
        every interval: Duration,
        tolerance: Duration? = nil,
        startingAt startDate: Date? = nil,
        for duration: Duration?
    ) -> AsyncTimerSequence<SuspendingClock> {
        let clock = SuspendingClock()
        let startTime = startDate.map { date in
            clock.now.advanced(by: .seconds(date.timeIntervalSinceNow))
        }
        let endTime = duration.map { dur in
            (startTime ?? clock.now).advanced(by: dur)
        }

        return AsyncTimerSequence(
            interval: interval,
            tolerance: tolerance,
            clock: clock,
            startTime: startTime,
            endTime: endTime
        )
    }
}

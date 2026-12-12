//
//  CommonLogger.swift
//  Common
//

import Foundation

public enum LogLevel: Sendable, CaseIterable, Equatable {
    case trace
    case debug
    case info
    case warning
    case error
    case critical
}

public struct LogSource: Sendable, Equatable, CustomStringConvertible {
    public let file: String
    public let function: String
    public let line: UInt

    public init(file: String, function: String, line: UInt) {
        self.file = file
        self.function = function
        self.line = line
    }
    
    public var description: String {
        "[\(file):\(line)] - \(function)"
    }
}

public struct LogEvent {
    public let message: String
    public let level: LogLevel
    public let timestamp: Date
    public let attributes: [AnyHashable: Any]
    public let source: LogSource?

    public init(
        message: String,
        level: LogLevel,
        timestamp: Date = .now,
        attributes: [AnyHashable: Any] = [:],
        source: LogSource? = nil
    ) {
        self.message = message
        self.level = level
        self.timestamp = timestamp
        self.attributes = attributes
        self.source = source
    }
}

/// A destination for logs. Implementations should hand off events quickly and must
/// handle their own SDK availability and error behavior.
public protocol LogClient: Sendable {
    var identifier: String { get }

    func log(_ event: LogEvent)
}

/// Thread-safe storage and fan-out for a set of log clients.
public final class LogClientRegistry: @unchecked Sendable {
    let queue = DispatchQueue(label: "cn.com.marriott.china.ios.common.logger.registry", qos: .background)
    private var clients: [String: any LogClient] = [:]
    
    public init() {
        
    }

    /// Registers a client, replacing a previously registered client with the same identifier.
    public func register(_ client: any LogClient) {
        queue.async {
            self.clients[client.identifier] = client
        }
    }

    public func log(_ event: LogEvent) {
        queue.async {
            self.clients.values.forEach { client in
                client.log(event)
            }
        }
    }
}

public let Log = ProxyLogger.shared

/// Global logging entry point for app and feature modules.
public final class ProxyLogger: LogClient {
    static let shared = ProxyLogger()
    
#if DEBUG
    public let os: LogClient = OSLogger(identifier: "OSLogger")
#else
    public let os: LogClient = EmptyLogger()
#endif
    
    public let identifier: String = "Logger"
    
    let registry = LogClientRegistry()

    private init() {
        register(os)
    }
    
    public func register(_ client: any LogClient) {
        registry.register(client)
    }

    public func log(_ event: LogEvent) {
        registry.log(event)
    }
}

public extension LogClient {
    public func info(
        _ message: String,
        attributes: [AnyHashable: Any] = [:],
        timestamp: Date = .now,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        log(
            LogEvent(
                message: message,
                level: .info,
                attributes: attributes,
                source: LogSource(
                    file: file,
                    function: function,
                    line: line
                )
            )
        )
    }
    
    public func trace(
        _ message: String,
        attributes: [AnyHashable: Any] = [:],
        timestamp: Date = .now,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        log(
            LogEvent(
                message: message,
                level: .trace,
                attributes: attributes,
                source: LogSource(
                    file: file,
                    function: function,
                    line: line
                )
            )
        )
    }

    public func debug(
        _ message: String,
        attributes: [AnyHashable: Any] = [:],
        timestamp: Date = .now,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        log(
            LogEvent(
                message: message,
                level: .debug,
                attributes: attributes,
                source: LogSource(
                    file: file,
                    function: function,
                    line: line
                )
            )
        )
    }

    public func warning(
        _ message: String,
        attributes: [AnyHashable: Any] = [:],
        timestamp: Date = .now,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        log(
            LogEvent(
                message: message,
                level: .warning,
                attributes: attributes,
                source: LogSource(
                    file: file,
                    function: function,
                    line: line
                )
            )
        )
    }

    public func error(
        _ message: String,
        attributes: [AnyHashable: Any] = [:],
        timestamp: Date = .now,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        log(
            LogEvent(
                message: message,
                level: .error,
                attributes: attributes,
                source: LogSource(
                    file: file,
                    function: function,
                    line: line
                )
            )
        )
    }

    public func critical(
        _ message: String,
        attributes: [AnyHashable: Any] = [:],
        timestamp: Date = .now,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        log(
            LogEvent(
                message: message,
                level: .critical,
                attributes: attributes,
                source: LogSource(
                    file: file,
                    function: function,
                    line: line
                )
            )
        )
    }
}

struct EmptyLogger: LogClient {
    let identifier: String = ""
    func log(_ event: LogEvent) { }
}

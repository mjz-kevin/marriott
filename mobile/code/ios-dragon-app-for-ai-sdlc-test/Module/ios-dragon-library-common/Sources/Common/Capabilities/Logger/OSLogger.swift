//
//  OSLogger.swift
//  Common
//
//  Created by Tao on 2026/7/17.
//  

import Foundation
import os

#if DEBUG

public struct OSLogger: LogClient {
    let logger: Logger
    public let identifier: String
    
    public init(identifier: String) {
        self.identifier = identifier
        self.logger = Logger(subsystem: "cn.com.marriott.china.ios", category: identifier)
    }
    
    public func log(_ event: Common.LogEvent) {
        let json: String
        if !event.attributes.isEmpty {
            json = (try? String(data: JSONSerialization.data(withJSONObject: mapObject(event.attributes), options: .prettyPrinted), encoding: .utf8)) ?? ""
        } else {
            json = ""
        }
        
        let timestamp = event.timestamp.ISO8601Format(.iso8601(timeZone: .gmt8, includingFractionalSeconds: true))
        let source = event.source?.description ?? ""
        switch event.level {
        case .trace:
            logger.trace(
                """
                [\(timestamp)] \(source): 
                \(event.message)
                \(json)
                """
            )
        case .debug:
            logger.debug(
                """
                [\(timestamp)] \(source): 
                \(event.message)
                \(json)
                """
            )
        case .info:
            logger.info(
                """
                [\(timestamp)] \(source): 
                \(event.message)
                \(json)
                """
            )
        case .warning:
            logger.warning(
                """
                [\(timestamp)] \(source): 
                \(event.message)
                \(json)
                """
            )
        case .error:
            logger.error(
                """
                [\(timestamp)] \(source): 
                \(event.message)
                \(json)
                """
            )
        case .critical:
            logger.critical(
                """
                [\(timestamp)] \(source): 
                \(event.message)
                \(json)
                """
            )
        }
    }
    
    func mapObject(_ obj: Any) -> Any {
        switch obj {
        case let dictionary as [AnyHashable: Any]:
            var result: [String: Any] = [:]
            dictionary.forEach { key, value in
                result[String(describing: key)] = mapObject(value)
            }
            return result
        case let dictionary as [String: Any]:
            var result: [String: Any] = [:]
            dictionary.forEach { key, value in
                result[key] = mapObject(value)
            }
            return result
        case let dictionary as NSDictionary:
            var result: [String: Any] = [:]
            dictionary.forEach { key, value in
                result[String(describing: key)] = mapObject(value)
            }
            return result
        case let array as [Any]:
            return array.map(mapObject(_:))
        case let array as NSArray:
            return array.map { mapObject($0) }
        case is NSNull:
            return NSNull()
        case let value as Bool:
            return value
        case let value as Int:
            return value
        case let value as Int8:
            return value
        case let value as Int16:
            return value
        case let value as Int32:
            return value
        case let value as Int64:
            return value
        case let value as UInt:
            return value
        case let value as UInt8:
            return value
        case let value as UInt16:
            return value
        case let value as UInt32:
            return value
        case let value as UInt64:
            return value
        case let value as NSDecimalNumber:
            return value
        case let value as Double:
            return value
        case let value as Float:
            return value
        case let value as String:
            return value
        case let value as NSNumber:
            return value
        case let value as NSString:
            return String(value)
        default:
            return "\(obj)"
        }
    }
}

#endif

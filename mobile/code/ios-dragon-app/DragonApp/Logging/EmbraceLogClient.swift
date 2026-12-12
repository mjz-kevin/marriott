//
//  EmbraceLogClient.swift
//  DragonApp
//

import Common
import EmbraceIO
import os

struct EmbraceLogClient: LogClient {
    let identifier = "embrace"

    func log(_ event: LogEvent) {
        var attributes = event.attributes.mapDictionary { (key, value) in
            ("\(key)", "\(value)")
        }
        attributes["_$$source"] = event.source?.description
        let timestamp = event.timestamp ?? .now
        
        switch event.level {
        case .trace:
            Embrace.client?.log(event.message, severity: .trace, timestamp: timestamp, attributes: attributes)
        case .debug:
            Embrace.client?.log(event.message, severity: .debug, timestamp: timestamp, attributes: attributes)
        case .info:
            Embrace.client?.log(event.message, severity: .info, timestamp: timestamp, attributes: attributes)
        case .warning:
            Embrace.client?.log(event.message, severity: .warn, timestamp: timestamp, attributes: attributes)
        case .error:
            Embrace.client?.log(event.message, severity: .error, timestamp: timestamp, attributes: attributes)
        case .critical:
            Embrace.client?.log(event.message, severity: .critical, timestamp: timestamp, attributes: attributes)
        }
    }
}

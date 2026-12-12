//
//  WebAATracking.swift
//  CommonUI
//
//  Created by layne on 2026/6/18.
//

import Common
import Foundation

public struct WebAATrackingEvent: AnalyticsEvent {
    public let type: AnalyticsEventType
    public let pageName: String
    public let properties: [AnalyticsIdentifier: any Codable]?
    
    public init(type: AnalyticsEventType, pageName: String, properties: [AnalyticsIdentifier: any Codable]?) {
        self.type = type
        self.pageName = pageName
        self.properties = properties
    }
}

public enum WebAATrackingParser {
    public enum ParseError: LocalizedError {
        case missingEventType
        case missingEventTypeType
        case invalidEventTypeType(String)
        case missingPageName
        case invalidPropertyType(key: String)
        
        public var errorDescription: String? {
            switch self {
            case .missingEventType:
                "Missing required field: eventType"
            case .missingEventTypeType:
                "Missing required field: eventType.type"
            case .invalidEventTypeType(let type):
                "Invalid eventType.type: \(type)"
            case .missingPageName:
                "Missing required field: pageName"
            case .invalidPropertyType(let key):
                "Invalid property type for key: \(key). Only String, Int, and Bool are supported."
            }
        }
    }
    
    public static func parse(_ params: [String: Any]) throws -> WebAATrackingEvent {
        guard let eventType = params["eventType"] as? [String: Any] else {
            throw ParseError.missingEventType
        }
        
        guard let typeValue = eventType["type"] as? String else {
            throw ParseError.missingEventTypeType
        }
        
        let analyticsType: AnalyticsEventType
        switch typeValue.lowercased() {
        case "state":
            analyticsType = .state
        case "action":
            let action = eventType["action"] as? String
            analyticsType = .action(action)
        default:
            throw ParseError.invalidEventTypeType(typeValue)
        }
        
        guard let pageName = params["pageName"] as? String, !pageName.isEmpty else {
            throw ParseError.missingPageName
        }
        
        let properties = try parseProperties(params["properties"] as? [String: Any])
        
        return WebAATrackingEvent(type: analyticsType, pageName: pageName, properties: properties)
    }
    
    private static func parseProperties(_ properties: [String: Any]?) throws -> [AnalyticsIdentifier: any Codable]? {
        guard let properties, !properties.isEmpty else { return nil }
        
        var parsed: [AnalyticsIdentifier: any Codable] = [:]
        for (key, value) in properties {
            guard let codableValue = parseBasicPropertyValue(value) else {
                throw ParseError.invalidPropertyType(key: key)
            }
            parsed[AnalyticsIdentifier(stringLiteral: key)] = codableValue
        }
        return parsed
    }
    
    private static func parseBasicPropertyValue(_ value: Any) -> (any Codable)? {
        switch value {
        case let string as String:
            return string
        case let bool as Bool:
            return bool
        case let int as Int:
            return int
        case let number as NSNumber:
            if CFGetTypeID(number) == CFBooleanGetTypeID() {
                return number.boolValue
            }
            let intValue = number.intValue
            guard number.doubleValue == Double(intValue) else { return nil }
            return intValue
        default:
            return nil
        }
    }
}

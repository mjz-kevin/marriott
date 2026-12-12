//
//  JSONValue.swift
//  DragonApp
//

#if DEBUG

import Foundation

enum JSONValue: Equatable, Sendable {
    case string(String)
    case number(Double)
    case bool(Bool)
    case array([JSONValue])
    case object([String: JSONValue])
    case null

    var sortedObjectKeys: [String] {
        guard case .object(let dictionary) = self else { return [] }
        return dictionary.keys.sorted()
    }

    static func parseRootObject(from data: Data) throws -> [String: JSONValue] {
        let json = try JSONSerialization.jsonObject(with: data)
        guard let dictionary = json as? [String: Any] else {
            throw JSONValueError.invalidTopLevel
        }
        return try dictionary.mapValues { try makeValue(from: $0) }
    }

    static func makeValue(from json: Any) throws -> JSONValue {
        switch json {
        case let string as String:
            return .string(string)
        case let number as NSNumber:
            if CFGetTypeID(number) == CFBooleanGetTypeID() {
                return .bool(number.boolValue)
            }
            return .number(number.doubleValue)
        case let array as [Any]:
            return .array(try array.map { try makeValue(from: $0) })
        case let dictionary as [String: Any]:
            return .object(try dictionary.mapValues { try makeValue(from: $0) })
        case is NSNull:
            return .null
        default:
            throw JSONValueError.unsupportedType
        }
    }

    static func formatNumber(_ value: Double) -> String {
        if value.rounded() == value {
            return String(Int(value))
        }
        return String(value)
    }
}

enum JSONValueError: LocalizedError {
    case invalidTopLevel
    case unsupportedType

    var errorDescription: String? {
        switch self {
        case .invalidTopLevel:
            return "配置文件顶层必须是 JSON 对象。"
        case .unsupportedType:
            return "配置文件包含不支持的 JSON 类型。"
        }
    }
}

extension String {
    var httpURL: URL? {
        guard let url = URL(string: self),
              let scheme = url.scheme?.lowercased(),
              scheme == "http" || scheme == "https" else {
            return nil
        }
        return url
    }
}

#endif

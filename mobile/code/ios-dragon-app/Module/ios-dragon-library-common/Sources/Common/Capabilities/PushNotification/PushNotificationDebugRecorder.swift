//
//  PushNotificationDebugRecorder.swift
//  Common
//

#if DEBUG

import Foundation
import UserNotifications

public enum PushNotificationDebugTrigger: String, Codable, Sendable {
    case userTap
    case foregroundDelivery

    public var label: String {
        switch self {
        case .userTap:
            return "用户点击"
        case .foregroundDelivery:
            return "前台送达"
        }
    }
}

public struct PushNotificationDebugRecord: Identifiable, Sendable {
    public let id: UUID
    public let receivedAt: Date
    public let trigger: PushNotificationDebugTrigger
    public let title: String?
    public let body: String?
    public let payloadJSON: Data

    public var formattedJSON: String {
        String(data: payloadJSON, encoding: .utf8) ?? ""
    }

    public var exportFilename: String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyyMMdd-HHmmss"
        return "push-\(formatter.string(from: receivedAt)).json"
    }

    static func make(
        userInfo: [AnyHashable: Any],
        content: UNNotificationContent?,
        trigger: PushNotificationDebugTrigger
    ) -> PushNotificationDebugRecord {
        var envelope: [String: Any] = [
            "receivedAt": ISO8601DateFormatter().string(from: Date()),
            "trigger": trigger.rawValue,
            "userInfo": jsonSafeDictionary(from: userInfo)
        ]

        if let content {
            envelope["notification"] = [
                "title": content.title,
                "subtitle": content.subtitle,
                "body": content.body,
                "badge": content.badge?.intValue as Any,
                "categoryIdentifier": content.categoryIdentifier,
                "threadIdentifier": content.threadIdentifier
            ]
        }

        let payloadJSON = (try? JSONSerialization.data(
            withJSONObject: envelope,
            options: [.prettyPrinted, .sortedKeys, .withoutEscapingSlashes]
        )) ?? Data()

        return PushNotificationDebugRecord(
            id: UUID(),
            receivedAt: Date(),
            trigger: trigger,
            title: content?.title.nilIfEmpty(),
            body: content?.body.nilIfEmpty(),
            payloadJSON: payloadJSON
        )
    }
}

@MainActor
@Observable
public final class PushNotificationDebugRecorder {
    public static let shared = PushNotificationDebugRecorder()

    public private(set) var records: [PushNotificationDebugRecord] = []

    private let maxRecords = 50
    private let fileManager = FileManager.default

    private init() {}

    public func record(
        userInfo: [AnyHashable: Any],
        content: UNNotificationContent?,
        trigger: PushNotificationDebugTrigger
    ) {
        let record = PushNotificationDebugRecord.make(
            userInfo: userInfo,
            content: content,
            trigger: trigger
        )
        records.insert(record, at: 0)
        if records.count > maxRecords {
            records.removeLast(records.count - maxRecords)
        }
    }

    public func delete(_ record: PushNotificationDebugRecord) {
        records.removeAll { $0.id == record.id }
    }

    public func clearAll() {
        records.removeAll()
    }

    public var savedExportsDirectory: URL {
        fileManager.urls(for: .documentDirectory, in: .userDomainMask)[0]
            .appending(path: "PushNotificationDebug", directoryHint: .isDirectory)
    }

    @discardableResult
    public func saveToDocuments(_ record: PushNotificationDebugRecord) throws -> URL {
        try fileManager.createDirectory(
            at: savedExportsDirectory,
            withIntermediateDirectories: true
        )
        let fileURL = savedExportsDirectory.appending(path: record.exportFilename)
        try record.payloadJSON.write(to: fileURL, options: .atomic)
        return fileURL
    }
}

private func jsonSafeDictionary(from dictionary: [AnyHashable: Any]) -> [String: Any] {
    dictionary.reduce(into: [String: Any]()) { result, pair in
        result[String(describing: pair.key)] = jsonSafeValue(pair.value)
    }
}

private func jsonSafeValue(_ value: Any) -> Any {
    let value = unwrap(value)

    switch value {
    case let dictionary as [AnyHashable: Any]:
        return jsonSafeDictionary(from: dictionary)
    case let dictionary as [String: Any]:
        return dictionary.mapValues { jsonSafeValue($0) }
    case let array as [Any]:
        return array.map { jsonSafeValue($0) }
    case let string as String:
        return string
    case let bool as Bool:
        return bool
    case let number as NSNumber:
        if CFGetTypeID(number) == CFBooleanGetTypeID() {
            return number.boolValue
        }
        return number
    case is NSNull:
        return NSNull()
    default:
        return String(describing: value)
    }
}

#endif

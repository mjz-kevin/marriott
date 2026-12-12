// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

@_spi(Execution) @_spi(Internal) import ApolloAPI
import Foundation

public extension MobileKeyUXLGraph {
    /// A datetime scalar that handles ISO8601 format (YYYY-MM-DDTHH:MM:SSZ)
    struct DateTimeScalar: CustomScalarType, Hashable {
        public let value: String

        public init(_ value: String) {
            self.value = value
        }

        // MARK: - CustomScalarType
        public init(_jsonValue value: JSONValue) throws {
            guard let string = value as? String else {
                throw JSONDecodingError.couldNotConvert(value: value, to: String.self)
            }
            self.init(string)
        }

        public var _jsonValue: JSONValue {
            return value
        }

        // MARK: - Convenience
        public var date: Foundation.Date? {
            let formatter = ISO8601DateFormatter()
            formatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
            if let date = formatter.date(from: value) {
                return date
            }
            // Fallback without fractional seconds
            formatter.formatOptions = [.withInternetDateTime]
            return formatter.date(from: value)
        }

        public init(date: Foundation.Date) {
            let formatter = ISO8601DateFormatter()
            formatter.formatOptions = [.withInternetDateTime]
            self.init(formatter.string(from: date))
        }
    }

    /// Update the typealias to use the custom scalar
    typealias DateTime = DateTimeScalar
}

public extension Foundation.Date {
    var mobileKeyDateTimeInput: MobileKeyUXLGraph.DateTimeScalar { .init(date: self) }
}
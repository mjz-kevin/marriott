// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

@_spi(Execution) @_spi(Internal) import ApolloAPI
import Foundation

public extension MobileKeyUXLGraph {
    /// A date scalar that handles YYYY-MM-DD format
    struct DateScalar: CustomScalarType, Hashable {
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
            let formatter = DateFormatter()
            formatter.dateFormat = "yyyy-MM-dd"
            formatter.timeZone = TimeZone(secondsFromGMT: 0)
            return formatter.date(from: value)
        }

        public init(date: Foundation.Date) {
            let formatter = DateFormatter()
            formatter.dateFormat = "yyyy-MM-dd"
            formatter.timeZone = TimeZone(secondsFromGMT: 0)
            self.init(formatter.string(from: date))
        }
    }

    /// Update the typealias to use the custom scalar
    typealias Date = DateScalar
}

public extension Foundation.Date {
    var mobileKeyDateInput: MobileKeyUXLGraph.DateScalar { .init(date: self) }
}
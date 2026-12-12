
import SwiftUI
import Synchronization

public typealias TrackingAttributes = [AnyHashable: Any]

// MARK: - Environment

public enum TrackingChannel: Sendable {
    case qt
    case um
}

public final class Tracker: Sendable {
    private let _sharedAttributes = Mutex(UnchckedSendable<TrackingAttributes>(value: [:]))
    public var sharedAttributes: TrackingAttributes {
        set {
            _sharedAttributes.withLock { value in
                value = UnchckedSendable(value: newValue)
            }
        }
        get {
            _sharedAttributes.withLock(\.value)
        }
    }
    
    nonisolated(unsafe) var resolve: (TrackingChannel) -> any TrackingProvider = {
        switch $0 {
        case .qt:
            return QTTrackingProvider.shared
        case .um:
#if canImport(UMCommon)
            return UMTrackingProvider.shared
#else
            struct Placeholder: TrackingProvider {
                func track(_ event: String, pageName: String?, attributes: TrackingAttributes, file: String, function: String, line: UInt) { }
                func enterPage(_ pageName: String, file: String, function: String, line: UInt) { }
                func exitPage(_ pageName: String, attributes: TrackingAttributes, file: String, function: String, line: UInt) { }
                func configGlobalAttributes(_ attributes: TrackingAttributes) { }
                func clearGlobalAttributes(_ keys: [AnyHashable]) { }
                func profileSignIn(_ altCustomerId: String, attributes: TrackingAttributes, file: String, function: String, line: UInt) { }
                func profileSignOff(file: String, function: String, line: UInt) { }
                func extracGlobalAttributes(from params: TrackingAttributes) { }
                func setLatitude(_ latitude: Double, longitude: Double) { }
            }
            return Placeholder()
#endif
        }
    }

    public init() {
        
    }
    
    public func track(
        event: String,
        pageName: String? = nil,
        channel: TrackingChannel = .qt,
        attributes: TrackingAttributes = [:],
        file: String = #file,
        function: String = #function,
        line: UInt = #line
    ) {
        resolve(channel).track(
            event,
            pageName: pageName,
            attributes: sharedAttributes.appending(attributes),
            file: file,
            function: function,
            line: line
        )
    }
    
    public func enterPage(
        _ pageName: String,
        channel: TrackingChannel = .qt,
        file: String = #file,
        function: String = #function,
        line: UInt = #line
    ) {
        resolve(channel).enterPage(
            pageName,
            file: file,
            function: function,
            line: line
        )
    }
    
    public func exitPage(
        _ pageName: String,
        channel: TrackingChannel = .qt,
        attributes: TrackingAttributes = [:],
        file: String = #file,
        function: String = #function,
        line: UInt = #line
    ) {
        resolve(channel).exitPage(
            pageName,
            attributes: sharedAttributes.appending(attributes),
            file: file,
            function: function,
            line: line
        )
    }
}

extension Tracker {
    private struct UnchckedSendable<T>: @unchecked Sendable {
        let value: T
    }
}

extension EnvironmentValues {
    @Entry public var tracker: Tracker = Tracker()
}

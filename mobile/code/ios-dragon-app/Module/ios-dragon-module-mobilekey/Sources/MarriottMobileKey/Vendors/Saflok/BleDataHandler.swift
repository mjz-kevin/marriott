import Foundation

/// Minimal BLE data handler for Saflok responses.
/// This struct parses the response Data and exposes helper methods
/// used by MobileKeyPluginSaflok: `isAccessGranted()` and `getAccessError()`.
///
/// Expected format (placeholder, adjust to actual spec when available):
/// - Byte[0]: status code (0x00 = success, non-zero = error)
/// - Byte[1..]: optional payload / error code (little endian Int32 if present)
public struct BleDataHandler {
    private let status: UInt8
    private let errorCode: Int32

    /// Initialize with raw response message.
    /// Returns nil if message is empty.
    public init?(message: Data) {
        guard let first = message.first else { return nil }
        self.status = first

        if message.count >= 5 {
            // Read next 4 bytes as Int32 (little endian) error code
            let code = message[1..<5].withUnsafeBytes { raw -> Int32 in
                guard let base = raw.bindMemory(to: UInt8.self).baseAddress else { return 0 }
                #if swift(>=5.9)
                // Manual little-endian assembly
                let b0 = Int32(base[0])
                let b1 = Int32(base[1]) << 8
                let b2 = Int32(base[2]) << 16
                let b3 = Int32(base[3]) << 24
                return b0 | b1 | b2 | b3
                #else
                // Fallback parsing
                var value: Int32 = 0
                _ = withUnsafeMutableBytes(of: &value) { dst in
                    let count = min(dst.count, message.count - 1)
                    dst.copyBytes(from: message[1..<(1+count)])
                }
                return Int32(littleEndian: value)
                #endif
            }
            self.errorCode = code
        } else {
            self.errorCode = 0
        }
    }

    /// Returns true if the response indicates access granted.
    /// Convention: status == 0 means success.
    public func isAccessGranted() -> Bool {
        return status == 0x00
    }

    /// Returns an access error code if present; 0 when unknown/no error.
    public func getAccessError() -> Int32 {
        return isAccessGranted() ? 0 : errorCode
    }
}

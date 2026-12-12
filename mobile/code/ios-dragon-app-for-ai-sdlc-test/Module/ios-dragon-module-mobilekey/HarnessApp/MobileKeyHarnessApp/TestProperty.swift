import Foundation
import MarriottMobileKey

/// Test properties for lower environment (non-production) testing
struct TestProperty: Identifiable, Sendable {
    let id = UUID()
    let vendor: PluginType
    let vendorName: String
    let propertyName: String
    let propertyCode: String
    let marshaCode: String

    /// All available test properties for lower environments
    static let all: [TestProperty] = [
        TestProperty(
            vendor: .mock,
            vendorName: "Saflok",
            propertyName: "Element Times Square New York West",
            propertyCode: "NYCEL",
            marshaCode: "NYCEL"
        ),
        TestProperty(
            vendor: .ving,
            vendorName: "Ving",
            propertyName: "Boston Long Wharf",
            propertyCode: "BOSLW",
            marshaCode: "BOSLW"
        ),
        TestProperty(
            vendor: .onity,
            vendorName: "Onity",
            propertyName: "Courtyard Silver Spring Downtown",
            propertyCode: "WASSV",
            marshaCode: "WASSV"
        )
    ]

    /// Get test property by vendor type
    static func property(for vendor: PluginType) -> TestProperty? {
        all.first(where: { $0.vendor == vendor })
    }

    /// Get test property by property code
    static func property(forCode code: String) -> TestProperty? {
        all.first(where: { $0.propertyCode.lowercased() == code.lowercased() })
    }
}

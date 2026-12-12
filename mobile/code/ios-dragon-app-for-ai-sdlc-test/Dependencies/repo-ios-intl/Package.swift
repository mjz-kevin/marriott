// swift-tools-version:5.3
// Package.swift - ClientAttestation SPM Package
//
// Version: 1.3.3
// Summary: ClientAttestation SDK - International version
// Description: ClientAttestation SDK provides client attestation functionality for international regions.

import PackageDescription

let package = Package(
    name: "ClientAttestationIntl",
    
    // Platform support
    platforms: [
        .iOS(.v9)
    ],
    
    // Products - International version only
    products: [
        .library(
            name: "ClientAttestationIntl",
            type: .static,
            targets: ["ClientAttestationIntlWrapper"]
        )
    ],
    
    // No external dependencies
    dependencies: [],
    
    // Targets
    targets: [
        // ==================== Core Frameworks ====================
        
        // TCBasCommon.xcframework (from COS)
        .binaryTarget(
            name: "TCBasCommon",
            url: "https://mediacloud-76607.gzc.vod.tencent-cloud.com/EO/iOS/spm/release/1.3.3/TCBasCommon.xcframework.zip",
            checksum: "244a4cab1e4a0f6bc22538d9df519f6ffbf48f581b5ebc680b13f377526d29fb"
        ),
        
        // ClientAttestation.xcframework (from COS)
        .binaryTarget(
            name: "ClientAttestation",
            url: "https://mediacloud-76607.gzc.vod.tencent-cloud.com/EO/iOS/spm/release/1.3.3/ClientAttestation.xcframework.zip",
            checksum: "a8e306b0066054661e71f82910d088be461e3302fdade7535a127b1d1f3bcfb0"
        ),
        
        // ==================== International Version ====================
        
        // ClientAttestation_Intl.xcframework (from COS)
        .binaryTarget(
            name: "ClientAttestationIntl",
            url: "https://mediacloud-76607.gzc.vod.tencent-cloud.com/EO/iOS/spm/release/1.3.3/ClientAttestation_Intl.xcframework.zip",
            checksum: "0492b401eee65677a722333272d56eb93a291b334a1d606f29acdb2c913000ff"
        ),
        
        // TuringShield.xcframework (from COS)
        .binaryTarget(
            name: "TuringShield",
            url: "https://mediacloud-76607.gzc.vod.tencent-cloud.com/EO/iOS/spm/release/1.3.3/TuringShield.xcframework.zip",
            checksum: "37626503adb333980c5d229a75a6b6d2fd9fbff6328de2c6af249ca6ecafc629"
        ),
        
        // Intl Wrapper Target (combines Core + Intl + TuringShield)
        .target(
            name: "ClientAttestationIntlWrapper",
            dependencies: [
                "TCBasCommon",
                "ClientAttestation",
                "ClientAttestationIntl",
                "TuringShield"
            ],
            path: "Sources/IntlWrapper",
            publicHeadersPath: nil,
            cSettings: [
                .define("TCBAS_INTL_VERSION", to: "1")
            ],
            linkerSettings: [
                .linkedFramework("WebKit"),
                .linkedFramework("AVFoundation"),
                .linkedFramework("Security"),
                .linkedFramework("SystemConfiguration"),
                .linkedFramework("CoreTelephony"),
                .linkedFramework("CoreMotion"),
                .linkedLibrary("z"),
                .linkedLibrary("c++"),
            ]
        )
    ]
)

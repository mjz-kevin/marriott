// swift-tools-version:5.3
// Package.swift - WechatOpenSDK local SPM package

import PackageDescription

let package = Package(
    name: "WechatOpenSDK",
    platforms: [
        .iOS(.v9)
    ],
    products: [
        .library(
            name: "WechatOpenSDK",
            type: .static,
            targets: [
                "WechatOpenSDK",
                "WechatOpenSDKWrapper"
            ]
        )
    ],
    dependencies: [],
    targets: [
        .binaryTarget(
            name: "WechatOpenSDK",
            path: "WechatOpenSDK.xcframework"
        ),
        .target(
            name: "WechatOpenSDKWrapper",
            dependencies: [
                "WechatOpenSDK"
            ],
            path: "Sources/WechatOpenSDKWrapper",
            publicHeadersPath: nil,
            linkerSettings: [
                .linkedFramework("Security"),
                .linkedFramework("CoreTelephony"),
                .linkedFramework("SystemConfiguration"),
                .linkedFramework("CFNetwork"),
                .linkedLibrary("sqlite3.0"),
                .linkedLibrary("c++"),
                .linkedLibrary("z"),
            ]
        )
    ]
)

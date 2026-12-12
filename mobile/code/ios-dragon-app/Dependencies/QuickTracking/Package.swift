// swift-tools-version: 6.0
// The swift-tools-version declares the minimum version of Swift required to build this package.

import PackageDescription

let package = Package(
    name: "QuickTracking",
    products: [
        // Products define the executables and libraries a package produces, making them visible to other packages.
        .library(
            name: "QTCommon",
            targets: ["QTCommon"]
        ),
        .library(
            name: "QTCommonLog",
            targets: ["QTCommonLog"]
        ),
        .library(
            name: "QTSDKMonitor",
            targets: ["QTSDKMonitor"]
        ),
        .library(
            name: "QTABTest",
            targets: ["QTABTest"]
        ),
    ],
    targets: [
        .binaryTarget(
            name: "QTCommon",
            url: "https://umplus-sdk-download.oss-cn-shanghai.aliyuncs.com/iOS/QTCommon/QTCommon_1.9.0.zip",
            checksum: "e648e97d3de1db8c231a97d12d058dcdabb79ec1cfd1977d61bac6a89f3231d0"
        ),
        .binaryTarget(
            name: "QTCommonLog",
            url: "https://umplus-sdk-download.oss-cn-shanghai.aliyuncs.com/iOS/QTCommonLog/QTCommonLog_1.0.0.zip",
            checksum: "37631e43253543362ddad66db5b774e2acce5a7ddbd68afef3ff9a6404a7aa0a"
        ),
        .binaryTarget(
            name: "QTSDKMonitor",
            url: "https://umplus-sdk-download.oss-cn-shanghai.aliyuncs.com/iOS/QTSDKMonitor/QTSDKMonitor_1.0.0.zip",
            checksum: "ff2794e8b09414de049bfbd56c2842cd10ffdcbcd577a4c2fc078303301254e1"
        ),
        .binaryTarget(
            name: "QTABTest",
            url: "https://umplus-sdk-download.oss-cn-shanghai.aliyuncs.com/iOS/QTABTest/QTABTest_1.4.5.zip",
            checksum: "252faa2364ce05e820a9709e2bf4b33515651e4094e6e9657e698e0e56deb68d"
        ),
    ],
    swiftLanguageModes: [.v6]
)

// swift-tools-version: 6.0
// The swift-tools-version declares the minimum version of Swift required to build this package.

import PackageDescription

let package = Package(
    name: "Umeng",
    products: [
        // Products define the executables and libraries a package produces, making them visible to other packages.
        .library(
            name: "UMCommon",
            targets: ["UMCommon"]
        ),
        .library(
            name: "UMDevice",
            targets: ["UMDevice"]
        )
    ],
    targets: [
        .binaryTarget(
            name: "UMCommon",
            url: "https://umplus-sdk-download.oss-cn-shanghai.aliyuncs.com/iOS/UMCommon/UMCommon_7.5.11.zip",
            checksum: "405a008abadf6fb20b7eeb94666610fa78c41f01e6976bc66c1d6abdfd60c5f8"
        ),
        .binaryTarget(
            name: "UMDevice",
            url: "https://umplus-sdk-download.oss-cn-shanghai.aliyuncs.com/iOS/UMDevice/UMDevice_3.6.0.zip",
            checksum: "d2cda7bec252a5a425cbf079589147854ca56afaa007adcc2c25f7ed8cbde04c"
        )
    ],
    swiftLanguageModes: [.v6]
)

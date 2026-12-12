// swift-tools-version: 6.0
// The swift-tools-version declares the minimum version of Swift required to build this package.

import Foundation
import PackageDescription

let packageName: String = "MarriottSearch"
let package = Package(
    name: packageName,
    defaultLocalization: "zh-Hans",
    platforms: [.iOS(.v18)],
    products: [
        // Products define the executables and libraries a package produces, making them visible to other packages.
        .library(
            name: packageName,
            targets: [packageName]
        ),
    ],
    dependencies: [
        .package(path: "../ios-dragon-library-commondata"),
        .package(path: "../ios-dragon-library-mboxes"),
        .package(path: "../ios-dragon-library-uxl")
    ],
    targets: [
        // Targets are the basic building blocks of a package, defining a module or a test suite.
        // Targets can depend on other targets in this package and products from dependencies.
        .target(
            name: packageName,
            dependencies: [
                .product(name: "CommonData", package: "ios-dragon-library-commondata"),
                .product(name: "MBoxes", package: "ios-dragon-library-mboxes"),
                .product(name: "UXL", package: "ios-dragon-library-uxl"),
            ],
            resources: [
                .process("Resources"),
            ]
        ),
        .testTarget(
            name: "\(packageName)Tests",
            dependencies: [PackageDescription.Target.Dependency(stringLiteral: packageName)]
        ),
    ]
)

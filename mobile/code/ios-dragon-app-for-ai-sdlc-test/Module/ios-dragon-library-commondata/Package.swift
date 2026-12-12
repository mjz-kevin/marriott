// swift-tools-version: 6.0
// The swift-tools-version declares the minimum version of Swift required to build this package.

import Foundation
import PackageDescription

// Define package name and supported platforms
let packageName: String = "CommonData"
let supportedPlatforms: [PackageDescription.SupportedPlatform] = [
    .iOS(.v18)
]

// Source dependencies: Use source
let sourceDependencies: [PackageDescription.Package.Dependency] = [
    .package(path: "../ios-dragon-library-uxl")
]
let sourceTargetDependencies: [PackageDescription.Target.Dependency] = [
    .product(name: "UXL", package: "ios-dragon-library-uxl"),
]

// Local binary frameworks vendored in the repo (used by this package)
let localBinaryTargets: [PackageDescription.Target] = [
    .binaryTarget(
        name: "BVSDK",
        path: "Sources/CommonData/BazaarVoice/BVSDK.xcframework"
    )
]

// Binary dependencies: Use binary frameworks
let binaryDependencies: [PackageDescription.Package.Dependency] = [
    .package(url: "https://git.marriott.com/cnexperience/ios-dragon-library-uxl-spm.git", branch: "main"),
]
let binaryTargetDependencies: [PackageDescription.Target.Dependency] = [
    .product(name: "UXL", package: "ios-dragon-library-uxl-spm"),
]

// External dependencies: Used with both source and binary build types
var packageDependencies: [PackageDescription.Package.Dependency] = []
var targetDependencies: [PackageDescription.Target.Dependency] = []

// Check for binary flag in environment
let envBool: (String?) -> Bool = { env in
    guard let env else { return false }
    return env.lowercased() == "true"
}

// Setting the following env variable will try and use the binaryDependencies packages.
let useBinary = envBool(ProcessInfo.processInfo.environment["USE_BINARY_FRAMEWORKS"])

// Assign dependencies
var packageProduct: [PackageDescription.Product] = []
if useBinary {
    packageProduct = [
        .library(name: packageName, type: .dynamic, targets: [packageName])
    ]
    packageDependencies.append(contentsOf: binaryDependencies)
    targetDependencies.append(contentsOf: binaryTargetDependencies)
} else {
    packageProduct = [
        .library(name: packageName, targets: [packageName])
    ]
    packageDependencies.append(contentsOf: sourceDependencies)
    targetDependencies.append(contentsOf: sourceTargetDependencies)
}

// Add local binary targets (they're part of this repo; no network fetch).
targetDependencies.append(.target(name: "BVSDK"))

// Construct package based on build type
let package = Package(
    name: packageName,
    defaultLocalization: "zh-Hans",
    platforms: supportedPlatforms,
    products: packageProduct,
    dependencies: packageDependencies,
    targets: [
        // Local binary targets
        ] + localBinaryTargets + [
        .target(name: packageName,
                dependencies: targetDependencies,
                resources: [.process("Resources")]
               ),
        .testTarget(name: "\(packageName)Tests",
                    dependencies: [PackageDescription.Target.Dependency(stringLiteral: packageName)]
                   ),
    ]
)

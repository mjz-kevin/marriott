// swift-tools-version: 6.0
// The swift-tools-version declares the minimum version of Swift required to build this package.

import Foundation
import PackageDescription


// Define package name and supported platforms
let packageName: String = "Common"
let supportedPlatforms: [PackageDescription.SupportedPlatform] = [
    .iOS(.v18)
]

// Source dependencies: Use source
let sourceDependencies: [PackageDescription.Package.Dependency] = []
let sourceTargetDependencies: [PackageDescription.Target.Dependency] = []

// Binary dependencies: Use binary frameworks
let binaryDependencies: [PackageDescription.Package.Dependency] = []
let binaryTargetDependencies: [PackageDescription.Target.Dependency] = []

// External dependencies: Used with both source and binary build types
var packageDependencies: [PackageDescription.Package.Dependency] = [
    .package(path: "../../Dependencies/Umeng"),
    .package(path: "../../Dependencies/QuickTracking")
]
var targetDependencies: [PackageDescription.Target.Dependency] = [
    .product(name: "UMCommon", package: "Umeng"),
    .product(name: "UMDevice", package: "Umeng"),
    .product(name: "QTCommon", package: "QuickTracking"),
    .product(name: "QTCommonLog", package: "QuickTracking"),
    .product(name: "QTSDKMonitor", package: "QuickTracking"),
    .product(name: "QTABTest", package: "QuickTracking"),
]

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

// Construct package based on build type
let package = Package(
    name: packageName,
    defaultLocalization: "zh-Hans",
    platforms: supportedPlatforms,
    products: packageProduct,
    dependencies: packageDependencies,
    targets: [
        .target(name: packageName,
                dependencies: targetDependencies,
                exclude: ["Data/ConsentGates/README.md"],
                resources: [.process("Resources")]
               ),
        .testTarget(name: "\(packageName)Tests",
                    dependencies: [PackageDescription.Target.Dependency(stringLiteral: packageName)],
                    resources: [.process("Resources")]
                   )
    ]
)

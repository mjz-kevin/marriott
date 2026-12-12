// swift-tools-version: 6.0
// The swift-tools-version declares the minimum version of Swift required to build this package.

import Foundation
import PackageDescription

// Define package name and supported platforms
let packageName: String = "UITestUtilities"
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
    .package(url: "https://github.com/httpswift/swifter.git", from: "1.4.7")
]
var targetDependencies: [PackageDescription.Target.Dependency] = []

// Check for binary flag in environment
let envBool: (String?) -> Bool = { env in
    guard let env else { return false }
    return env.lowercased() == "true"
}
let useBinary = envBool(ProcessInfo.processInfo.environment["USE_BINARY_FRAMEWORKS"])

// Assign dependencies
var packageProduct: [PackageDescription.Product] = []
if useBinary {
    packageProduct = [
        .library(name: packageName, type: .dynamic, targets: [packageName]),
        .library(name: "CoreTestUtilities", targets: ["CoreTestUtilities"])
    ]
    packageDependencies.append(contentsOf: binaryDependencies)
    targetDependencies.append(contentsOf: binaryTargetDependencies)
} else {
    packageProduct = [
        .library(name: packageName, targets: [packageName]),
        .library(name: "CoreTestUtilities", targets: ["CoreTestUtilities"])
    ]
    packageDependencies.append(contentsOf: sourceDependencies)
    targetDependencies.append(contentsOf: sourceTargetDependencies)
}

// Construct package based on build type
let package = Package(
    name: packageName,
    platforms: supportedPlatforms,
    products: packageProduct,
    dependencies: packageDependencies,
    targets: [
        .target(
            name: "CoreTestUtilities",
            dependencies: [
                .product(name: "Swifter", package: "swifter")
            ]),
        .target(name: packageName, dependencies: ["CoreTestUtilities"])
    ]
)

// swift-tools-version: 6.0
// The swift-tools-version declares the minimum version of Swift required to build this package.

import Foundation
import PackageDescription


// Define package name and supported platforms
let packageName: String = "MarriottTrips"
let supportedPlatforms: [PackageDescription.SupportedPlatform] = [
    .iOS(.v18)
]

// Source dependencies: Use source
let sourceDependencies: [PackageDescription.Package.Dependency] = [
    .package(path: "../ios-dragon-library-common"),
    .package(path: "../ios-dragon-library-commonui"),
    .package(path: "../ios-dragon-library-commondata"),
    .package(path: "../ios-dragon-library-uxl"),
    .package(path: "../ios-dragon-library-mboxes"),
]
let sourceTargetDependencies: [PackageDescription.Target.Dependency] = [
    .product(name: "Common", package: "ios-dragon-library-common"),
    .product(name: "CommonUI", package: "ios-dragon-library-commonui"),
    .product(name: "CommonData", package: "ios-dragon-library-commondata"),
    .product(name: "UXL", package: "ios-dragon-library-uxl"),
    .product(name: "MBoxes", package: "ios-dragon-library-mboxes"),
]

// Binary dependencies: Use binary frameworks
let binaryDependencies: [PackageDescription.Package.Dependency] = [
    .package(url: "https://git.marriott.com/cnexperience/ios-dragon-library-common-spm.git", branch: "main"),
    .package(url: "https://git.marriott.com/cnexperience/ios-dragon-library-commonui.git-spm", branch: "main"),
    .package(url: "https://git.marriott.com/cnexperience/ios-dragon-library-commondata.git-spm", branch: "main"),
    .package(url: "https://git.marriott.com/cnexperience/ios-dragon-library-uxl-spm.git", branch: "main"),
    .package(url: "https://git.marriott.com/cnexperience/ios-dragon-library-mboxes-spm.git", branch: "main"),
]
let binaryTargetDependencies: [PackageDescription.Target.Dependency] = [
    .product(name: "Common", package: "ios-dragon-library-common-spm"),
    .product(name: "CommonUI", package: "ios-dragon-library-commonui-spm"),
    .product(name: "CommonData", package: "ios-dragon-library-commondata-spm"),
    .product(name: "UXL", package: "ios-dragon-library-uxl-spm"),
    .product(name: "MBoxes", package: "ios-dragon-library-mboxes-spm"),
]

// External dependencies: Used with both source and binary build types
var packageDependencies: [PackageDescription.Package.Dependency] = [
    .package(url: "https://github.com/apollographql/apollo-ios.git", .upToNextMajor(from: "2.0.0")),
    .package(url: "https://github.com/adobe/aepsdk-analytics-ios.git", exact: "5.0.2"),
]
var targetDependencies: [PackageDescription.Target.Dependency] = [
    .product(name: "Apollo", package: "apollo-ios"),
    .product(name: "ApolloAPI", package: "apollo-ios"),
    .product(name: "AEPAnalytics", package: "aepsdk-analytics-ios"),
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
                resources: [.process("Resources")]
               ),
        .testTarget(name: "\(packageName)Tests",
                    dependencies: [PackageDescription.Target.Dependency(stringLiteral: packageName)]
                   )
    ]
)

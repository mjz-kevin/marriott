// swift-tools-version: 6.1
// The swift-tools-version declares the minimum version of Swift required to build this package.

import Foundation
import PackageDescription

// Define package name and supported platforms
let packageName: String = "MarriottMobileKey"
let supportedPlatforms: [PackageDescription.SupportedPlatform] = [
    .iOS(.v18)
]


// Source dependencies: Use source
let sourceDependencies: [PackageDescription.Package.Dependency] = [
    .package(path: "../ios-dragon-library-commondata")
]
let sourceTargetDependencies: [PackageDescription.Target.Dependency] = [
    .product(name: "CommonData", package: "ios-dragon-library-commondata"),
]

// Binary dependencies: Use binary frameworks
let binaryDependencies: [PackageDescription.Package.Dependency] = [
    .package(url: "git@git.marriott.com:cnexperience/ios-dragon-library-commondata.git", branch: "main"),
]
let binaryTargetDependencies: [PackageDescription.Target.Dependency] = [
    .product(name: "CommonData", package: "ios-dragon-library-commondata"),
]

// External dependencies: Used with both source and binary build types
var packageDependencies: [PackageDescription.Package.Dependency] = [
    .package(url: "https://github.com/apollographql/apollo-ios.git", exact: "2.2.0"),
]

var targetDependencies: [PackageDescription.Target.Dependency] = []

let mocksEnabled = ProcessInfo.processInfo.environment["MOCKS"] != "NO"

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

struct KeyFramework {
    var name: String 
    var path: String 

    var deps: [KeyFramework] = []
    
    var target: PackageDescription.Target {
        return .binaryTarget(name: name, path: path)
    }
}

/// Mobile Key Vendors
let mobileKeyVendors: [KeyFramework] = [
    .init(name: "OnitySDK", path: "XCFrameworks/Onity/TRFramework.xcframework"),
    .init(name: "KabaSDK", path: "XCFrameworks/Kaba/LegicMobileSdk.xcframework"),
    .init(name: "AssaAbloySDK", path: "XCFrameworks/AssaAbloy/SeosMobileKeysSDK.xcframework"), // No Deps any longer...
]

let mobileKeyDeps: [PackageDescription.Target] = mobileKeyVendors.flatMap(\.deps).map(\.target)
let mobileKeyTargets: [PackageDescription.Target] = mobileKeyVendors.map(\.target) + mobileKeyDeps
let mobileKeyTargetNames: [PackageDescription.Target.Dependency] = mobileKeyTargets.map { .targetItem(name: $0.name, condition: nil) }

// Add Mobile Keys
targetDependencies.append(contentsOf: mobileKeyTargetNames)

// Construct package based on build type
let package = Package(
    name: packageName,
    defaultLocalization: "zh-Hans",
    platforms: supportedPlatforms,
    products: packageProduct,
    dependencies: packageDependencies,
    targets:
        mobileKeyTargets +
        [
        .target(
            name: packageName,
            dependencies: targetDependencies,
            resources: [
                .process("Resources"),
            ]),
        .testTarget(
            name: "\(packageName)Tests",
            dependencies: [
                PackageDescription.Target.Dependency(stringLiteral: packageName),
                .product(name: "ApolloTestSupport", package: "apollo-ios"),
            ]
        ),
    ]
)

package.targets.forEach { target in
    guard target.type == .regular else { return }
    
    var settings = target.swiftSettings ?? []
    
    if mocksEnabled || target.type == .test {
        settings.append(.define("MOCKS"))
    } else {
        target.exclude.append("Mocks")
    }
    
    target.swiftSettings = settings
}

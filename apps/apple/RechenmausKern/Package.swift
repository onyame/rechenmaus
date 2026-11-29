// swift-tools-version: 6.0
import PackageDescription

let package = Package(
    name: "RechenmausKern",
    defaultLocalization: "de",
    platforms: [
        .iOS(.v18),
        .watchOS(.v11),
        .macOS(.v15),
    ],
    products: [
        .library(name: "RechenmausKern", targets: ["RechenmausKern"]),
    ],
    targets: [
        .target(name: "RechenmausKern"),
        .testTarget(name: "RechenmausKernTests", dependencies: ["RechenmausKern"]),
    ]
)

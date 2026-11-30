// swift-tools-version: 6.0
// Swift Package Manager manifest for the iOS side of the dodopayments_checkout
// Flutter plugin, following Flutter's layout for plugin authors:
// https://docs.flutter.dev/packages-and-plugins/swift-package-manager/for-plugin-authors
//
// Like the podspec, this target compiles the iOS core (DodoCheckout) as source:
// scripts/sync-ios-core.sh vendors it into Sources/dodopayments_checkout/DodoCheckoutCore/,
// so the plugin code does not `import DodoCheckout`.
import PackageDescription

let package = Package(
    name: "dodopayments_checkout",
    platforms: [
        // Aligned with the podspec and mobile-sdk/swift.
        .iOS("16.0")
    ],
    products: [
        .library(name: "dodopayments-checkout", targets: ["dodopayments_checkout"])
    ],
    dependencies: [
        .package(name: "FlutterFramework", path: "../FlutterFramework")
    ],
    targets: [
        .target(
            name: "dodopayments_checkout",
            dependencies: [
                .product(name: "FlutterFramework", package: "FlutterFramework")
            ],
            swiftSettings: [
                // Same settings the core is written against (mobile-sdk/swift/Package.swift).
                .swiftLanguageMode(.v6),
                .enableUpcomingFeature("NonisolatedNonsendingByDefault"),
                .enableUpcomingFeature("InferIsolatedConformances"),
            ]
        )
    ]
)

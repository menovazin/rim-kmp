import ProjectDescription

// Native iOS entry point for RIM. Hosts a SwiftUI/TCA UI that consumes the
// logic-only `RimLogic` framework via direct integration: a pre-build
// run-script phase invokes `./gradlew :core:umbrella:embedAndSignAppleFrameworkForXcode`
// (ADR 0008). The native iOS app calls `RimLogicInitializer.shared.doInit()` to start
// shared Koin DI (ADR 0009 / 0015).

let bundleId = "com.rim.kmp"
let deploymentTargets: DeploymentTargets = .iOS("17.0")
let destinations: Destinations = .iOS

// Path from the generated Xcode project (SRCROOT = iosApp/) up to the Gradle
// framework output produced by embedAndSignAppleFrameworkForXcode.
let frameworkSearchPath = "$(SRCROOT)/../../core/umbrella/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)"

let project = Project(
    name: "iosApp",
    targets: [
        .target(
            name: "RimIos",
            destinations: destinations,
            product: .app,
            bundleId: bundleId,
            deploymentTargets: deploymentTargets,
            infoPlist: .extendingDefault(
                with: [
                    "UILaunchScreen": [:],
                    "UILaunchStoryboardName": "LaunchScreen",
                    "CFBundleDisplayName": "RIM KMP",
                    "CFBundleName": "RIM KMP",
                    // Required by Compose Multiplatform for high refresh-rate iPhones;
                    // harmless for the native SwiftUI app which links RimLogic.
                    "CADisableMinimumFrameDurationOnPhone": true,
                ]
            ),
            sources: ["Targets/RimIos/Sources/**"],
            resources: ["Targets/RimIos/Resources/**"],
            scripts: [
                .pre(
                    script: """
                    # Direct integration: build, embed and sign the logic-only
                    # KMP framework (RimLogic) before compiling Swift.
                    cd "$SRCROOT/../../"
                    if [ -z "$JAVA_HOME" ]; then
                        if [ -f "$HOME/.sdkman/candidates/java/current/bin/java" ]; then
                            export JAVA_HOME="$HOME/.sdkman/candidates/java/current"
                        fi
                    fi
                    ./gradlew :core:umbrella:embedAndSignAppleFrameworkForXcode
                    """,
                    name: "Build Kotlin Framework (RimLogic)",
                    basedOnDependencyAnalysis: false
                ),
            ],
            dependencies: [
                .external(name: "ComposableArchitecture"),
                .external(name: "Kingfisher"),
            ],
            settings: .settings(
                base: [
                    "FRAMEWORK_SEARCH_PATHS": ["$(inherited)", frameworkSearchPath],
                    // Kotlin/Native static frameworks need the C++ runtime linked.
                    "OTHER_LDFLAGS": ["$(inherited)", "-framework", "RimLogic", "-lc++"],
                ]
            )
        ),
        .target(
            name: "RimIosTests",
            destinations: destinations,
            product: .unitTests,
            bundleId: "\(bundleId).tests",
            deploymentTargets: deploymentTargets,
            sources: ["Targets/RimIosTests/Sources/**"],
            dependencies: [
                .target(name: "RimIos"),
            ]
        ),
        .target(
            name: "RimIosUITests",
            destinations: destinations,
            product: .uiTests,
            bundleId: "\(bundleId).uitests",
            deploymentTargets: deploymentTargets,
            sources: ["Targets/RimIosUITests/Sources/**"],
            dependencies: [
                .target(name: "RimIos"),
            ]
        ),
    ]
)

import ProjectDescription

// CMP-on-iOS entry point for RIM. Hosts the shared Compose Multiplatform UI
// (:shared-ui) through the `RimShared` full framework via direct integration:
// a pre-build run-script phase invokes
// `./gradlew :shared-ui:embedAndSignAppleFrameworkForXcode` (ADR 0008).

let bundleId = "com.rim.cmp"
let deploymentTargets: DeploymentTargets = .iOS("17.0")
let destinations: Destinations = .iOS

// Path from the generated Xcode project (SRCROOT = iosAppCmp/) up to the Gradle
// framework output produced by embedAndSignAppleFrameworkForXcode.
let frameworkSearchPath = "$(SRCROOT)/../../core/ui/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)"

let project = Project(
    name: "iosAppCmp",
    targets: [
        .target(
            name: "RimCmp",
            destinations: destinations,
            product: .app,
            bundleId: bundleId,
            deploymentTargets: deploymentTargets,
            infoPlist: .extendingDefault(
                with: [
                    "UILaunchScreen": [:],
                    "UILaunchStoryboardName": "LaunchScreen",
                    "CFBundleDisplayName": "RIM CMP",
                    "CFBundleName": "RIM CMP",
                    // Required by Compose Multiplatform for high refresh-rate iPhones;
                    // harmless for the native SwiftUI app which links RimLogic.
                    "CADisableMinimumFrameDurationOnPhone": true,
                ]
            ),
            sources: ["Targets/RimCmp/Sources/**"],
            resources: ["Targets/RimCmp/Resources/**"],
            scripts: [
                .pre(
                    script: """
                    # Direct integration: build, embed and sign the shared Compose
                    # Multiplatform framework (RimShared) before compiling Swift.
                    cd "$SRCROOT/../../"
                    if [ -z "$JAVA_HOME" ]; then
                        if [ -f "$HOME/.sdkman/candidates/java/current/bin/java" ]; then
                            export JAVA_HOME="$HOME/.sdkman/candidates/java/current"
                        fi
                    fi
                    ./gradlew :core:ui:embedAndSignAppleFrameworkForXcode
                    """,
                    name: "Build Kotlin Framework (RimShared)",
                    basedOnDependencyAnalysis: false
                ),
            ],
            settings: .settings(
                base: [
                    "FRAMEWORK_SEARCH_PATHS": ["$(inherited)", frameworkSearchPath],
                    // Kotlin/Native static frameworks need the C++ runtime linked.
                    "OTHER_LDFLAGS": ["$(inherited)", "-framework", "RimShared", "-lc++"],
                ]
            )
        ),
    ]
)

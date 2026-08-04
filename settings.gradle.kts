pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        mavenLocal()
        maven("https://jitpack.io")

        // api-models declares a wasmJs target alongside jvm() (unused here, but kept as-is to
        // match the source repo) — Kotlin/Wasm's toolchain resolves Node.js/binaryen from these
        // ivy repos if that target is ever actually compiled.
        ivy("https://nodejs.org/dist") {
            name = "Node Distributions at https://nodejs.org/dist"
            patternLayout { artifact("v[revision]/[artifact](-v[revision]-[classifier]).[ext]") }
            metadataSources { artifact() }
            content { includeModule("org.nodejs", "node") }
        }
        ivy("https://github.com/yarnpkg/yarn/releases/download") {
            name = "Yarn Distributions at https://github.com/yarnpkg/yarn/releases/download"
            patternLayout { artifact("v[revision]/yarn-v[revision].tar.gz") }
            metadataSources { artifact() }
            content { includeModule("com.yarnpkg", "yarn") }
        }
        ivy("https://github.com/WebAssembly/binaryen/releases/download") {
            name = "Binaryen Distributions at https://github.com/WebAssembly/binaryen/releases/download"
            patternLayout { artifact("version_[revision]/binaryen-version_[revision]-[classifier].[ext]") }
            metadataSources { artifact() }
            content { includeModule("com.github.webassembly", "binaryen") }
        }
    }
}

rootProject.name = "cloudstream-web-unofficial"

// Not a real module dir — android-reference is a git submodule (the upstream CloudStream
// Android app fork); only its :library subproject (MainAPI, extractors, etc.) is used here.
include(":library")
project(":library").projectDir = file("android-reference/library")

include(":common")
project(":common").projectDir = file("common")

include(":android-stubs")
project(":android-stubs").projectDir = file("android-stubs")

include(":plugin-runtime")
project(":plugin-runtime").projectDir = file("plugin-runtime")

include(":player-abstraction")
project(":player-abstraction").projectDir = file("player-abstraction")

include(":api-models")
project(":api-models").projectDir = file("api-models")

include(":server-app")
project(":server-app").projectDir = file("server-app")

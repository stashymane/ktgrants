plugins {
    alias(libs.plugins.kotlin.multiplatform)

    id("multiplatform.target.jvm")
    id("multiplatform.target.wasmJs.node")
}

kotlin {
    sourceSets.commonMain {
        dependencies {
            implementation(projects.permissions)
            implementation(projects.authorization)
        }
    }
}

import com.android.build.api.dsl.LibraryExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("com.android.library")
    alias(libs.plugins.detekt)
    alias(libs.plugins.dependency.analysis)
}

val sdkVersion = rootProject.extra["sdkVersion"] as Int
val minimumSdkVersion = rootProject.extra["minimumSdkVersion"] as Int
val javaVersion = rootProject.extra["javaVersion"] as JavaVersion

extensions.configure<LibraryExtension> {
    namespace = "artemis.agent.konsist"
    compileSdk = sdkVersion

    defaultConfig { minSdk = minimumSdkVersion }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget = JvmTarget.fromTarget(javaVersion.toString())
            javaParameters = true
        }
    }

    tasks.withType<Test>().configureEach { useJUnitPlatform() }
}

dependencies {
    testImplementation(projects.app)

    testImplementation(platform(libs.kotest.bom))
    testImplementation(libs.bundles.konsist.app)
    testImplementation(libs.bundles.konsist.common)
    testRuntimeOnly(libs.bundles.konsist.runtime)

    constraints {
        androidLintTool(libs.asm) {
            because("Version 9.11.1 patches four medium-level security vulnerabilities")
        }
        androidLintTool(libs.bouncycastle) {
            because("Version 1.84 patches five moderate security vulnerabilities")
        }
        androidLintTool(libs.commons.codec) {
            because("Version 1.23.0 patches a high-level security vulnerability")
        }
        androidLintTool(libs.commons.lang3) {
            because("Version 3.18 fixes an uncontrolled recursion error")
        }
        androidLintTool(libs.fastinfoset) {
            because("Version 2.1.2 patches a high-level security vulnerability")
        }
        androidLintTool(libs.guava) {
            because("Version 33.7.2-android patches a high-level security vulnerability")
        }
        androidLintTool(libs.httpclient) { because("Version 4.5.13 patches an XSS vulnerability") }
        detekt(libs.kotlin.stdlib) {
            because("Detekt CLI uses outdated, deprecated Kotlin version")
        }
    }
}

dependencyAnalysis { issues { ignoreSourceSet("androidTest") } }

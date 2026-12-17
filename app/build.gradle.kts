import com.android.build.api.dsl.ApplicationExtension
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("com.android.application")
    kotlin("plugin.serialization")
    alias(libs.plugins.javaagent.android)
    alias(libs.plugins.google.services)
    alias(libs.plugins.crashlytics)
    alias(libs.plugins.firebase.perf)
    alias(libs.plugins.protobuf)
    alias(libs.plugins.detekt)
    alias(libs.plugins.kover)
    alias(libs.plugins.ksp)
    alias(libs.plugins.dependency.analysis)
}

val appName = "Artemis Agent"
val appId = "artemis.agent"
val sdkVersion = rootProject.extra["sdkVersion"] as Int
val minimumSdkVersion = rootProject.extra["minimumSdkVersion"] as Int
val javaVersion = rootProject.extra["javaVersion"] as JavaVersion
val stringRes = "string"
val release = "release"

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()

if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

val changelog =
    rootProject.file("changelog/whatsnew-en-US").readLines().joinToString(" \\u0020\\n") {
        it.replaceFirst('*', '\u2022').replace("'", "\\'").replace("\"", "\\\"")
    }

val versionProperties =
    Properties().apply { rootProject.file("version.properties").inputStream().use { load(it) } }

extensions.configure<ApplicationExtension> {
    namespace = appId
    compileSdk = sdkVersion

    defaultConfig {
        applicationId = appId
        minSdk = minimumSdkVersion
        targetSdk = sdkVersion
        versionCode = versionProperties.getProperty("versionCode").toInt()
        versionName = versionProperties.getProperty("versionName")

        testInstrumentationRunner = "com.kaspersky.kaspresso.runner.KaspressoRunner"
        testInstrumentationRunnerArguments["clearPackageData"] = "true"
    }

    compileOptions {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
        isCoreLibraryDesugaringEnabled = true
    }

    lint.lintConfig = file("lint.xml")

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget = JvmTarget.fromTarget(javaVersion.toString())
            javaParameters = true
        }
    }

    testOptions.execution = "ANDROIDX_TEST_ORCHESTRATOR"
    testOptions.unitTests.all { it.useJUnitPlatform() }

    if (keystoreProperties.isNotEmpty()) {
        signingConfigs {
            create(release) {
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
                storePassword = keystoreProperties.getProperty("storePassword")
                storeFile = file(keystoreProperties.getProperty("storeFile"))
            }
        }
    }

    buildTypes {
        configureEach {
            resValue(stringRes, "app_name", appName)
            resValue(stringRes, "app_version", "$appName ${defaultConfig.versionName}")
            resValue(stringRes, "changelog", changelog)
        }
        release {
            signingConfig = signingConfigs.findByName(release)
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )

            ndk.debugSymbolLevel = "FULL"
        }
    }

    packaging.jniLibs.excludes.add("lib/*/libdatastore_shared_counter.so")

    buildFeatures {
        viewBinding = true
        buildConfig = true
        resValues = true
    }

    val checkVesselData =
        tasks.register("checkVesselData") {
            group = "verification"
            description = "Checks if the app has an Artemis vessel data XML file in its assets."

            val xmlFilePaths =
                files(
                    "src/main/assets/dat/vesselData.xml",
                    "src/main/assets/dat/vesselData.xml.gz",
                )
            inputs.files(xmlFilePaths)

            doLast {
                val found = xmlFilePaths.files.any { it.exists() }

                if (!found) {
                    throw GradleException("No vessel data XML file found in app's assets")
                }
            }
        }

    tasks.preBuild.configure { dependsOn(checkVesselData, ":IAN:konsistCollect") }
}

androidComponents {
    onVariants { variant ->
        val variantName = variant.name.replaceFirstChar { it.uppercaseChar() }

        // As of AGP 9, release test tasks are no longer generated, so we depend on the
        // debug task instead
        tasks
            .named { it == "assemble${variantName}" }
            .configureEach { dependsOn(":app:konsist:testDebugUnitTest") }
        tasks
            .named { it.startsWith("ksp$variantName") && it.endsWith("Kotlin") }
            .configureEach { mustRunAfter("generate${variantName}Proto") }
    }
}

dependencies {
    implementation(fileTree(baseDir = "libs") { include("*.jar") })
    implementation(projects.ian)
    implementation(projects.ian.enums)
    implementation(projects.ian.grid)
    implementation(projects.ian.listener)
    implementation(projects.ian.packets)
    implementation(projects.ian.udp)
    implementation(projects.ian.util)
    implementation(projects.ian.vesseldata)
    implementation(projects.ian.world)

    ksp(projects.ian.processor)

    implementation(libs.bundles.app)
    debugImplementation(libs.bundles.app.debug)
    debugRuntimeOnly(libs.bundles.app.debug.runtime)

    testImplementation(testFixtures(projects.ian.packets))
    testImplementation(testFixtures(projects.ian.util))
    testImplementation(testFixtures(projects.ian.vesseldata))

    testImplementation(platform(libs.kotest.bom))
    testImplementation(libs.bundles.app.test)
    testDebugImplementation(libs.bundles.app.test.debug)
    testRuntimeOnly(libs.bundles.app.test.runtime)
    testJavaagent(libs.byte.buddy.agent)

    androidTestImplementation(libs.bundles.app.androidTest) {
        exclude(group = "org.hamcrest", module = "hamcrest-core")
        exclude(group = "org.hamcrest", module = "hamcrest-library")
    }
    androidTestUtil(libs.test.orchestrator)

    implementation(platform(libs.firebase.bom))
    implementation(libs.bundles.firebase)

    constraints {
        implementation(libs.core.ktx) {
            because("Needed to resolve Dependency Analysis issues with AndroidX Core 1.19.0")
        }

        androidTestImplementation(libs.accessibility.test.framework) {
            because("Needed to resolve static method registerDefaultInstance")
        }

        androidTestImplementation(libs.asm) {
            because("Version 9.11.1 patches four medium-level security vulnerabilities")
        }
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

        implementation(libs.guava) {
            because("Version 33.7.2-android patches a high-level security vulnerability")
        }
        androidLintTool(libs.guava) {
            because("Version 33.7.2-android patches a high-level security vulnerability")
        }

        androidLintTool(libs.httpclient) { because("Version 4.5.13 patches an XSS vulnerability") }

        androidTestImplementation(libs.jsoup) {
            because("Version 1.23.2 patches a high-level security vulnerability")
        }

        detekt(libs.kotlin.stdlib) {
            because("Detekt CLI uses outdated, deprecated Kotlin version")
        }
    }

    coreLibraryDesugaring(libs.desugaring)

    lintChecks(libs.lint.security)
}

detekt {
    source.from(files("src/androidTest/kotlin"))
    ignoredBuildTypes = listOf(release)
    ignoredVariants = listOf(release)
}

kover.currentProject.instrumentation.excludedClasses.addAll(
    "androidx.viewbinding.ViewBinding",
    "okio.*",
)

protobuf {
    protoc { artifact = libs.protoc.get().toString() }

    generateProtoTasks {
        all().configureEach {
            builtins {
                create("java") { option("lite") }
                create("kotlin") { option("lite") }
            }
        }
    }
}

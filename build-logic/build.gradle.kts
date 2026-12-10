import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `java-gradle-plugin`
    `kotlin-dsl`
    alias(libs.plugins.ktfmt)
    alias(libs.plugins.detekt)
    alias(libs.plugins.dependency.analysis)
}

val javaVersion = JavaVersion.VERSION_21

java {
    sourceCompatibility = javaVersion
    targetCompatibility = javaVersion
}

kotlin { compilerOptions { jvmTarget = JvmTarget.fromTarget(javaVersion.toString()) } }

ktfmt { kotlinLangStyle() }

detekt {
    toolVersion = libs.versions.detekt.get()
    basePath = projectDir.toString()
    parallel = true
}

dependencies {
    implementation(libs.bundles.build.logic)
    api(libs.bundles.build.logic.api)
    runtimeOnly(libs.gradle)

    constraints {
        runtimeOnly(libs.asm) {
            because("Version 9.11.1 patches four medium-level security vulnerabilities")
        }
        runtimeOnly(libs.bouncycastle) {
            because("Version 1.84 patches five moderate security vulnerabilities")
        }
        runtimeOnly(libs.commons.codec) {
            because("Version 1.23.0 patches a high-level security vulnerability")
        }
        runtimeOnly(libs.commons.lang3) {
            because("Version 3.18 fixes an uncontrolled recursion error")
        }
        runtimeOnly(libs.fastinfoset) {
            because("Version 2.1.2 patches a high-level security vulnerability")
        }
        runtimeOnly(libs.freemarker) {
            because("Version 2.3.35 patches a critical security vulnerability")
        }
        runtimeOnly(libs.jdom2) {
            because("Version 2.0.6.1 patches a high-level security vulnerability")
        }
        runtimeOnly(libs.jose4j) {
            because("Version 0.9.6 patches a high-level security vulnerability")
        }
        detekt(libs.kotlin.stdlib) {
            because("Detekt CLI uses outdated, deprecated Kotlin version")
        }
        ktfmt(libs.guava) {
            because("Version 33.7.2-android patches a high-level security vulnerability")
        }
    }
}

import com.ncorti.ktfmt.gradle.KtfmtExtension
import com.ncorti.ktfmt.gradle.KtfmtPlugin
import com.ncorti.ktfmt.gradle.TrailingCommaManagementStrategy

// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    dependencies {
        classpath(libs.bundles.classpath)

        constraints {
            classpath(libs.asm) {
                because("Version 9.11.1 patches four medium-level security vulnerabilities")
            }
            classpath(libs.bouncycastle) {
                because("Version 1.84 patches five moderate security vulnerabilities")
            }
            classpath(libs.commons.lang3) {
                because("Version 3.18 fixes an uncontrolled recursion error")
            }
            classpath(libs.fastinfoset) {
                because("Version 2.1.2 patches a high-level security vulnerability")
            }
            classpath(libs.freemarker) {
                because("Version 2.3.35 patches a critical security vulnerability")
            }
            classpath(libs.jdom2) {
                because("Version 2.0.6.1 patches a high-level security vulnerability")
            }
            classpath(libs.jose4j) {
                because("Version 0.9.6 patches a high-level security vulnerability")
            }
        }

        // NOTE: Do not place your application dependencies here; they belong
        // in the individual module build.gradle.kts files
    }
}

val javaVersion = JavaVersion.VERSION_21

extra.apply {
    set("sdkVersion", 37)
    set("minimumSdkVersion", 24)
    set("javaVersion", javaVersion)
}

plugins {
    base
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktfmt) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.crashlytics) apply false
    alias(libs.plugins.dependency.analysis)
    alias(libs.plugins.task.tree)
    alias(libs.plugins.git.hooks)
}

allprojects {
    apply<KtfmtPlugin>()

    configure<KtfmtExtension> {
        kotlinLangStyle()
        maxWidth.set(100)
        trailingCommaManagementStrategy.set(TrailingCommaManagementStrategy.ONLY_ADD)
    }

    dependencies {
        constraints {
            add("ktfmt", rootProject.libs.guava) {
                because("Version 33.7.2-android patches a high-level security vulnerability")
            }
        }
    }
}

dependencies {
    constraints {
        detekt(libs.kotlin.stdlib) {
            because("Detekt CLI uses outdated, deprecated Kotlin version")
        }
    }
}

tasks.detekt { jvmTarget = javaVersion.toString() }

tasks.detektBaseline { jvmTarget = javaVersion.toString() }

dependencyAnalysis {
    issues { all { onAny { severity("fail") } } }
    usage { analysis { checkSuperClasses(true) } }
    useTypesafeProjectAccessors(true)
}

detekt {
    toolVersion = libs.versions.detekt.get()
    basePath = projectDir.toString()
    parallel = true
}

gitHooks { setHooks(mapOf("pre-push" to "buildHealth detekt ktfmtCheck compileDebugKotlin")) }

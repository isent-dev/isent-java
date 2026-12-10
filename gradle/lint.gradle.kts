// Applied by the root build to every module when Gradle runs on Java 17 or later.

import com.diffplug.gradle.spotless.SpotlessExtension
import net.ltgt.gradle.errorprone.ErrorPronePlugin
import net.ltgt.gradle.errorprone.errorprone

buildscript {
    repositories {
        gradlePluginPortal()
    }
    dependencies {
        classpath("com.diffplug.spotless:spotless-plugin-gradle:8.9.0")
        classpath("net.ltgt.gradle:gradle-errorprone-plugin:5.2.0")
    }
}

apply<com.diffplug.gradle.spotless.SpotlessPlugin>()

configure<SpotlessExtension> {
    java {
        target("src/**/*.java")
        googleJavaFormat("2.0.0")
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
    kotlinGradle {
        target("*.gradle.kts")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

// Error Prone 2.x runs on JDK 21 or later.
if (JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_21)) {
    apply<ErrorPronePlugin>()
    dependencies {
        "errorprone"("com.google.errorprone:error_prone_core:2.53.0")
    }
    tasks.withType<JavaCompile>().configureEach {
        options.errorprone {
            disableWarningsInGeneratedCode.set(true)
            // Models compare with getClass(): an EmailDetail never equals the Email it extends.
            disable("EqualsGetClass")
            // Tests may ignore results and use reflection freely.
            if (name.contains("Test", ignoreCase = true)) {
                disable("CheckReturnValue", "UnusedVariable")
            }
        }
    }
} else {
    logger.lifecycle("Error Prone skipped in ${project.path}: it needs Java 21 or later.")
}

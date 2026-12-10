// Conventions shared by :isent and :isent-spring-boot-starter.
//
// Lint (Spotless with google-java-format, Error Prone) needs a newer JDK than the SDK's floor, so it is applied only
// when Gradle runs on Java 17 or later (Error Prone on 21 or later). CI runs Gradle on 21 and the tests on the
// minimum Java version through a toolchain: `-PtestJavaVersion=11`.

val lintJava = JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_17)

allprojects {
    group = "dev.isent"
    version = "0.1.0-SNAPSHOT" // x-release-please-version
}

subprojects {
    if (lintJava) {
        plugins.withId("java") { apply(from = rootProject.file("gradle/lint.gradle.kts")) }
    }
}

if (!lintJava) {
    logger.lifecycle("Lint skipped: Spotless and Error Prone need Java 17 or later (Gradle runs on ${JavaVersion.current()}).")
}

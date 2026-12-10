// The live smoke test (not published): sends one email with an is_test_ key and reads it back. `./gradlew build`
// compiles and lints it; `./gradlew :smoke:run` runs it (see Smoke.java). It runs on the SDK from this repository, or
// with -PisentSource=registry on the newest dev.isent:isent from Maven Central.

plugins {
    application
}

description = "The live smoke test of the isent Java SDK."

application {
    mainClass.set("dev.isent.smoke.Smoke")
}

dependencies {
    if (providers.gradleProperty("isentSource").orNull == "registry") {
        implementation("dev.isent:isent:latest.release")
    } else {
        implementation(project(":isent"))
    }

    testImplementation(libs.jackson.databind)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(11)
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

// -PtestJavaVersion=11 runs it on that Java version (an installed JDK, found as a toolchain), like the SDK's tests.
val testJavaVersion = providers.gradleProperty("testJavaVersion").map { JavaLanguageVersion.of(it) }

tasks.named<JavaExec>("run") {
    if (testJavaVersion.isPresent) {
        javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(testJavaVersion) })
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    inputs.file(rootProject.file("tests/contract/smoke-mailbox-vectors.json"))
        .withPathSensitivity(PathSensitivity.NONE)
    inputs.file(rootProject.file("tests/contract/smoke-recipient-list-vectors.json"))
        .withPathSensitivity(PathSensitivity.NONE)
    if (testJavaVersion.isPresent) {
        javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(testJavaVersion) })
    }
}

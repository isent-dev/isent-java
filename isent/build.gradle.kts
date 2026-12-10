plugins {
    `java-library`
    `maven-publish`
    signing
    jacoco
}

description = "The official Java SDK for the isent email API."

java {
    withSourcesJar()
    withJavadocJar()
}

val contractTest: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

configurations[contractTest.implementationConfigurationName].extendsFrom(configurations.testImplementation.get())
configurations[contractTest.runtimeOnlyConfigurationName].extendsFrom(configurations.testRuntimeOnly.get())

dependencies {
    api(libs.jackson.databind)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.assertj.core)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// -PjacksonVersion=2.15.4 runs the tests (unit and contract) on that Jackson 2 rather than the one
// declared above: CI checks the oldest supported Jackson as well as the declared, latest one.
val jacksonVersion = providers.gradleProperty("jacksonVersion").orNull

if (jacksonVersion != null) {
    val minor = jacksonVersion.split(".")[1].toInt()
    // From 2.20 on, jackson-annotations is versioned major.minor only.
    val annotations = if (minor >= 20) jacksonVersion.substringBeforeLast(".") else jacksonVersion
    listOf("testRuntimeClasspath", "contractTestRuntimeClasspath").forEach { name ->
        configurations.named(name) {
            resolutionStrategy.eachDependency {
                if (requested.group == "com.fasterxml.jackson.core") {
                    useVersion(if (requested.name == "jackson-annotations") annotations else jacksonVersion)
                    because("-PjacksonVersion")
                }
            }
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(11)
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

tasks.jar {
    manifest {
        attributes(
            "Automatic-Module-Name" to "dev.isent",
            "Implementation-Title" to "isent",
            "Implementation-Version" to project.version,
        )
    }
}

tasks.javadoc {
    exclude("dev/isent/internal/**")
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        addStringOption("Xdoclint:all,-missing", "-quiet")
        links("https://docs.oracle.com/en/java/javase/11/docs/api/")
    }
}

// -PtestJavaVersion=11 runs the tests on that Java version (an installed JDK, found as a toolchain).
val testJavaVersion = providers.gradleProperty("testJavaVersion").map { JavaLanguageVersion.of(it) }

val repoRoot = rootDir

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    if (testJavaVersion.isPresent) {
        javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(testJavaVersion) })
    }
    systemProperty("isent.repoRoot", repoRoot.absolutePath)
    systemProperty("isent.version", project.version.toString())
    systemProperty("isent.jacksonVersion", jacksonVersion ?: libs.versions.jackson.get())
    inputs.file(repoRoot.resolve("openapi/isent.openapi.json")).withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.dir(repoRoot.resolve("tests/contract")).withPathSensitivity(PathSensitivity.RELATIVE)
    testLogging {
        events("failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

val contractTestTask = tasks.register<Test>("contractTest") {
    description = "Runs tests/contract/scenarios.json against a Prism mock at ISENT_CONTRACT_URL."
    group = "verification"
    testClassesDirs = contractTest.output.classesDirs
    classpath = contractTest.runtimeClasspath
    val url = providers.environmentVariable("ISENT_CONTRACT_URL")
    inputs.property("contractUrl", url.orElse(""))
    outputs.upToDateWhen { false }
    doFirst {
        if (!url.isPresent) {
            throw GradleException("Set ISENT_CONTRACT_URL to a Prism mock of openapi/isent.openapi.json (see tests/contract/README.md).")
        }
    }
    shouldRunAfter(tasks.test)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.90".toBigDecimal()
            }
            limit {
                counter = "BRANCH"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

tasks.test {
    finalizedBy(tasks.jacocoTestReport)
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}

jacoco {
    toolVersion = "0.8.14"
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "isent"
            from(components["java"])
            pom {
                name.set("isent")
                description.set(project.description)
                url.set("https://github.com/isent-dev/isent-java")
                inceptionYear.set("2026")
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/license/mit")
                        distribution.set("repo")
                    }
                }
                organization {
                    name.set("isent")
                    url.set("https://isent.dev")
                }
                developers {
                    developer {
                        id.set("isent")
                        name.set("isent")
                        url.set("https://isent.dev")
                    }
                }
                scm {
                    url.set("https://github.com/isent-dev/isent-java")
                    connection.set("scm:git:https://github.com/isent-dev/isent-java.git")
                    developerConnection.set("scm:git:ssh://git@github.com/isent-dev/isent-java.git")
                }
                issueManagement {
                    system.set("GitHub")
                    url.set("https://github.com/isent-dev/isent-java/issues")
                }
            }
        }
    }
    repositories {
        // Maven Central through the Central Portal's staging API; credentials come from CI secrets at launch.
        maven {
            name = "central"
            url = uri("https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/")
            credentials {
                username = providers.environmentVariable("CENTRAL_USERNAME").orNull
                password = providers.environmentVariable("CENTRAL_PASSWORD").orNull
            }
        }
        // `./gradlew publishAllPublicationsToLocalRepository` writes the artifacts to build/repo to inspect them.
        maven {
            name = "local"
            url = uri(layout.buildDirectory.dir("repo"))
        }
    }
}

signing {
    val key = providers.environmentVariable("SIGNING_KEY")
    val password = providers.environmentVariable("SIGNING_PASSWORD")
    if (key.isPresent) {
        useInMemoryPgpKeys(key.get(), password.orNull)
    }
    setRequired { key.isPresent }
    sign(publishing.publications["maven"])
}

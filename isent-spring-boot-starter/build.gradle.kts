plugins {
    `java-library`
    `maven-publish`
    signing
    jacoco
}

description = "Spring Boot 4 auto-configuration for the isent Java SDK: an IsentClient bean from isent.* properties."

java {
    withSourcesJar()
    withJavadocJar()
}

dependencies {
    api(project(":isent"))
    implementation(platform(libs.spring.boot.dependencies))
    api("org.springframework.boot:spring-boot-autoconfigure")
    annotationProcessor(platform(libs.spring.boot.dependencies))
    annotationProcessor("org.springframework.boot:spring-boot-autoconfigure-processor")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

    testImplementation(platform(libs.spring.boot.dependencies))
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    // Spring Boot 4 splits web MVC and its test slice into their own modules.
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
    options.encoding = "UTF-8"
    // -processing: the Spring Boot annotation processors claim no annotations, which javac reports.
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing", "-Werror", "-parameters"))
}

tasks.jar {
    manifest {
        attributes(
            "Automatic-Module-Name" to "dev.isent.spring",
            "Implementation-Title" to "isent-spring-boot-starter",
            "Implementation-Version" to project.version,
        )
    }
}

tasks.javadoc {
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        addStringOption("Xdoclint:all,-missing", "-quiet")
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events("failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    finalizedBy(tasks.jacocoTestReport)
}

jacoco {
    toolVersion = "0.8.14"
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.90".toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "isent-spring-boot-starter"
            from(components["java"])
            // The Spring Boot BOM only aligns versions here; consumers bring their own Spring Boot.
            versionMapping {
                allVariants { fromResolutionResult() }
            }
            pom {
                name.set("isent-spring-boot-starter")
                description.set(project.description)
                url.set("https://github.com/isent-dev/isent-java")
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/license/mit")
                        distribution.set("repo")
                    }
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
            }
        }
    }
    repositories {
        maven {
            name = "central"
            url = uri("https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/")
            credentials {
                username = providers.environmentVariable("CENTRAL_USERNAME").orNull
                password = providers.environmentVariable("CENTRAL_PASSWORD").orNull
            }
        }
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

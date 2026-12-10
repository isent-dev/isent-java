plugins {
    application
}

repositories {
    val verifiedM2 = providers.gradleProperty("isentVerifiedM2").orNull
    if (verifiedM2 != null) {
        exclusiveContent {
            forRepository { maven { url = uri(verifiedM2) } }
            filter { includeGroup("dev.isent") }
        }
    }
    mavenCentral()
}

dependencyLocking {
    lockAllConfigurations()
    lockMode.set(LockMode.STRICT)
}

dependencies {
    val isentVersion = providers.gradleProperty("isentVersion").orNull
    if (isentVersion != null) {
        implementation("dev.isent:isent") {
            version { strictly(isentVersion) }
        }
    } else {
        implementation("com.fasterxml.jackson.core:jackson-databind:2.23.0")
    }
}

application {
    mainClass.set("dev.isent.smoke.Smoke")
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(11)
    options.encoding = "UTF-8"
}

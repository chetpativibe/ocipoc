plugins {
    id("java")
    id("application")
}

group = "dev.chetpati"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}
configurations.all {
    resolutionStrategy {
        force("com.fasterxml.jackson.core:jackson-core:2.18.3")
        force("commons-codec:commons-codec:1.17.1")
    }
}

dependencies {
    // OCI SDK — Object Storage
    implementation("com.oracle.oci.sdk:oci-java-sdk-objectstorage:3.57.0")
    implementation("com.oracle.oci.sdk:oci-java-sdk-common-httpclient-jersey3:3.57.0")

    // JUnit
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "dev.chetpati.ocipoc.ObjectStoragePoc"
}

tasks.test {
    useJUnitPlatform()
}
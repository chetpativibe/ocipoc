plugins {
    id("java")
    id("checkstyle")
    id("application")
}

group = "dev.chetpati"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

application {
    mainClass = "dev.chetpati.ocipoc.ObjectStoragePoc"
}

checkstyle {
    toolVersion = "13.4.2"
    configFile = file("config/checkstyle/google_checks.xml")
    isIgnoreFailures = false
    isShowViolations = true
    maxErrors = 0
    maxWarnings = 0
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
    implementation("org.slf4j:slf4j-api:2.0.16")
    implementation("ch.qos.logback:logback-classic:1.5.12")
    implementation("net.logstash.logback:logstash-logback-encoder:8.0")
    implementation("io.opentelemetry:opentelemetry-api:1.40.0")
    implementation("io.opentelemetry:opentelemetry-sdk:1.40.0")
    implementation("io.opentelemetry.instrumentation:opentelemetry-logback-appender-1.0:2.8.0-alpha")
    implementation("com.oracle.oci.sdk:oci-java-sdk-objectstorage:3.57.0")
    implementation("com.oracle.oci.sdk:oci-java-sdk-common-httpclient-jersey3:3.57.0")
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

val scrub = tasks.register("scrubCheckstyle") {
    val reportFile = layout.buildDirectory.file("reports/checkstyle/checkstyleMain.html")
    val projectPath = layout.projectDirectory.asFile.absolutePath
    inputs.file(reportFile)
    doLast {
        val file = reportFile.get().asFile
        if (file.exists()) {
            file.writeText(file.readText().replace("$projectPath/", "./"))
        }
    }
}

tasks.withType<Checkstyle>().configureEach {
    reports {
        xml.required.set(false)
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.file("reports/checkstyle/${name}.html"))
    }
    finalizedBy(scrub)
}

tasks.test {
    useJUnitPlatform()
}
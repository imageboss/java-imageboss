plugins {
    `java-library`
    `maven-publish`
    signing
    kotlin("jvm") version "1.9.23"
    // New Maven Central Publishing via Sonatype Central Portal
    id("com.gradleup.nmcp") version "1.4.4"
    id("com.gradleup.nmcp.aggregation") version "1.4.4"
}

group = "me.imageboss"
version = "1.0.0"

java {
    // Java 17 as both source and target
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17

    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
    withSourcesJar()
    withJavadocJar()
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        // Generate Java 17 compatible bytecode to match Java compilation
        jvmTarget = "17"
    }
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
    testImplementation(kotlin("test"))

    // Gradle 9 requires the JUnit Platform launcher to be on the test runtime classpath explicitly.
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.0")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])

            pom {
                name.set("imageboss-java")
                description.set("Java URL builder for ImageBoss")
                url.set("https://github.com/imageboss/imageboss-java")

                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }

                developers {
                    developer {
                        id.set("imageboss")
                        name.set("ImageBoss")
                        email.set("support@imageboss.me")
                    }
                }

                scm {
                    url.set("https://github.com/imageboss/imageboss-java")
                    connection.set("scm:git:git://github.com/imageboss/imageboss-java.git")
                    developerConnection.set("scm:git:ssh://git@github.com:imageboss/imageboss-java.git")
                }
            }
        }
    }
}

signing {
    // Uses GPG configuration from environment (e.g. in CI).
    val signingKey = System.getenv("SIGNING_KEY")
    val signingPassword = System.getenv("SIGNING_PASSWORD")
    if (!signingKey.isNullOrBlank() && !signingPassword.isNullOrBlank()) {
        useInMemoryPgpKeys(signingKey, signingPassword)
        sign(publishing.publications["mavenJava"])
    }
}

// Configure New Maven Central Publishing (Nmcp) to use the Central Portal.
// This is only required when actually publishing a release (locally or in a
// dedicated release workflow), not for regular CI test runs.
val centralPortalUser = System.getenv("CENTRAL_PORTAL_USERNAME")
val centralPortalPass = System.getenv("CENTRAL_PORTAL_PASSWORD")

if (!centralPortalUser.isNullOrBlank() && !centralPortalPass.isNullOrBlank()) {
    nmcpAggregation {
        centralPortal {
            username = centralPortalUser
            password = centralPortalPass

            // Let the user release from the portal UI after validation
            publishingType = "USER_MANAGED"
            publicationName = "imageboss-java:${project.version}"
        }
    }

    dependencies {
        // Aggregate this project’s publications for Nmcp
        nmcpAggregation(project(":"))
    }
}



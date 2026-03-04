plugins {
    `java-library`
    `maven-publish`
    signing
    kotlin("jvm") version "1.9.23"
}

group = "me.imageboss"
version = "0.1.0-SNAPSHOT"

java {
    // Compile with a Java 17 toolchain but target Java 11 bytecode
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11

    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
    withSourcesJar()
    withJavadocJar()
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        // Generate Java 11 compatible bytecode to match Java compilation
        jvmTarget = "11"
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

    repositories {
        // Maven Central (via OSSRH). Credentials are expected via environment variables.
        maven {
            name = "OSSRH"
            url = uri(
                if ((version as String).endsWith("SNAPSHOT"))
                    "https://s01.oss.sonatype.org/content/repositories/snapshots/"
                else
                    "https://s01.oss.sonatype.org/service/local/staging/deploy/maven2/"
            )
            credentials {
                username = System.getenv("OSSRH_USERNAME")
                password = System.getenv("OSSRH_PASSWORD")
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


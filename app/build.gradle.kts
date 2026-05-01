plugins {
    kotlin("jvm")
    `maven-publish`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
    withJavadocJar()
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    testImplementation(libs.junit)
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])

            groupId = "io.validation"
            artifactId = "validation"
            version = rootProject.version.toString()

            pom {
                name.set("Validation Library")
                description.set("A lightweight validation library for Kotlin applications")
                url.set("https://github.com/maryam2070/validation-library")

                licenses {
                    license {
                        name.set("MIT")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }

                developers {
                    developer {
                        id.set("maryam2070")
                        name.set("Maryam Amr")
                    }
                }
            }
        }
    }

    repositories {
        mavenLocal()
    }
}

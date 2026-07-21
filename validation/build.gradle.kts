plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.multiplatform")
    `maven-publish`
    signing
    id("com.gradleup.nmcp") version "0.0.9"
}

version = "2.0.0"
group = "io.github.maryam2070"

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
        publishLibraryVariants("release")
    }
    jvm {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    // iOS Targets
    iosArm64()
    iosX64()
    iosSimulatorArm64()

    sourceSets {
        val commonMain by getting {
            dependencies {
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }
        val androidMain by getting
        val androidUnitTest by getting
        val jvmMain by getting
        val jvmTest by getting
        
        val iosMain by creating {
            dependsOn(commonMain)
        }
        val iosTest by creating {
            dependsOn(commonTest)
        }
        
        val iosArm64Main by getting { dependsOn(iosMain) }
        val iosX64Main by getting { dependsOn(iosMain) }
        val iosSimulatorArm64Main by getting { dependsOn(iosMain) }
    }
}

android {
    namespace = "io.validation"
    compileSdk = 36
    defaultConfig {
        minSdk = 24
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

publishing {
    publications {
        // KMP automatically creates publications for each target.
        // We can configure them here if needed.
        withType<MavenPublication> {
            pom {
                name.set("Validation Library")
                description.set("A lightweight validation library for Kotlin Multiplatform applications")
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
                        email.set("maryamamr2070@gmail.com")
                    }
                }

                scm {
                    connection.set("scm:git:github.com/maryam2070/validation-library.git")
                    developerConnection.set("scm:git:ssh://github.com/maryam2070/validation-library.git")
                    url.set("https://github.com/maryam2070/validation-library/tree/main")
                }
            }
        }
    }
}

nmcp {
    publishAllPublications {
        username.set(project.findProperty("ossrhUsername")?.toString())
        password.set(project.findProperty("ossrhPassword")?.toString())
    }
}

signing {
    val keyId = project.findProperty("signing.keyId")?.toString()
    val password = project.findProperty("signing.password")?.toString()
    val secretKeyRingFile = project.findProperty("signing.secretKeyRingFile")?.toString()

    if (!keyId.isNullOrEmpty() && !password.isNullOrEmpty() && !secretKeyRingFile.isNullOrEmpty()) {
        sign(publishing.publications)
    }
}

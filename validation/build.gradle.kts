plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    `maven-publish`
    signing
    id("com.gradleup.nmcp") version "0.0.9"
}

// Set version explicitly to avoid "unspecified"
version = "1.0.0"
group = "io.github.maryam2070"

android {
    namespace = "io.validation"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    kotlinOptions {
        jvmTarget = "17"
    }
    
    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }
}

dependencies {
    testImplementation(libs.junit)
}

publishing {
    publications {
        create<MavenPublication>("release") {
            afterEvaluate {
                from(components["release"])
            }
            
            groupId = "io.github.maryam2070"
            artifactId = "validation"
            version = "1.0.0"
            
            pom {
                name.set("Validation Library")
                description.set("A lightweight validation library for Kotlin/Android applications")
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

// Use NMCP to handle the new Sonatype Central Portal upload correctly
nmcp {
    publish("release") {
        username.set(project.findProperty("ossrhUsername")?.toString())
        password.set(project.findProperty("ossrhPassword")?.toString())
    }
}

signing {
    val keyId = project.findProperty("signing.keyId")?.toString()
    val password = project.findProperty("signing.password")?.toString()
    val secretKeyRingFile = project.findProperty("signing.secretKeyRingFile")?.toString()

    if (!keyId.isNullOrEmpty() && !password.isNullOrEmpty() && !secretKeyRingFile.isNullOrEmpty()) {
        sign(publishing.publications["release"])
    }
}

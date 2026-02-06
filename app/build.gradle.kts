plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    `maven-publish`
}

android {
    namespace = "io.validation"
    compileSdk = 36

    defaultConfig {
        minSdk = 24 // Required for java.time API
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
    
    // Publish sources and javadoc
    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }
}

dependencies {
    // Kotlin standard library only - keep it lightweight
    // No external dependencies for now
    
    // Test dependencies
    testImplementation(libs.junit)
}

// Configure publishing for Maven
publishing {
    publications {
        create<MavenPublication>("release") {
            afterEvaluate {
                from(components["release"])
            }
            
            groupId = "io.validation"
            artifactId = "validation"
            version = project.version.toString()
            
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
                    }
                }
            }
        }
    }
}
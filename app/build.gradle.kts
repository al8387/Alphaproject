plugins {
    alias(libs.plugins.android.application)
}

if (file("google-services.json").isFile) {
    apply(plugin = "com.google.gms.google-services")
}

android {
    buildFeatures { resValues = true }
    namespace = "com.example.alphaproject"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.alphaproject"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        resValue("string", "alpha_gemini_model", "")
    }

    buildTypes {
        debug {
            val localModel = providers.fileContents(
                rootProject.layout.projectDirectory.file("alpha-gemini-model.local")
            ).asText.map { it.trim() }
            val geminiModel = providers.gradleProperty("alphaGeminiModel").orElse(localModel)
                .orElse("").get()
            require(geminiModel.matches(Regex("[a-zA-Z0-9._-]*"))) { "Invalid Gemini model name" }
            resValue("string", "alpha_gemini_model", geminiModel)
        }
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-ai")
    debugImplementation("com.google.firebase:firebase-appcheck-debug")
    releaseImplementation("com.google.firebase:firebase-appcheck-playintegrity")
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
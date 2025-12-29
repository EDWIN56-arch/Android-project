plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.foodwastereductionapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.foodwastereductionapp"
        minSdk = 24
        targetSdk = 31
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            keyAlias = "key0"
            keyPassword = "447777"
            storeFile = file("C:/Users/hp/Documents/KeyStore.jks")
            storePassword = "447777"
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {


    implementation("com.google.android.gms:play-services-base:18.2.0")

    // Material Design Components
    implementation("com.google.android.material:material:1.9.0")

    // AndroidX Libraries
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.1")
    implementation("androidx.activity:activity:1.7.2")



    // WorkManager for background tasks
    implementation("androidx.work:work-runtime:2.9.0")

    // Testing Libraries
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

    // Networking Libraries
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Biometric Authentication
    implementation("androidx.biometric:biometric:1.1.0")

    // Libphonenumber for phone number parsing
    implementation("com.googlecode.libphonenumber:libphonenumber:8.12.39")
}

// Suppress deprecation warnings
tasks.withType<JavaCompile> {
    options.compilerArgs.add("-Xlint:deprecation")
}

// Task to copy the release APK to a shared folder
tasks.register<Copy>("copyReleaseApk") {
    from("app/build/outputs/apk/release/")
    into("../shared-apk-folder/")
    include("**/*.apk")
}

// Ensure the task runs after the build process
tasks.named("build") {
    finalizedBy("copyReleaseApk")
}

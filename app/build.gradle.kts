import java.time.Year

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.room)
}

val buildYear = Year.now().value

val dadlibsKeystore = file(
    providers.gradleProperty("dadlibsKeystore").orNull
        ?: "${System.getProperty("user.home")}/keys/dadlibs/dadlibs-legacy-debug.keystore"
)
if (!dadlibsKeystore.exists()) {
    logger.warn(
        "WARNING: DadLibs keystore not found at $dadlibsKeystore. Debug builds will use " +
        "this machine's debug key and release builds will be unsigned; neither will " +
        "install as an update over existing installs."
    )
}

android {
    namespace = "com.brendan.dadlibs"
    compileSdk = 36

    signingConfigs {
        if (dadlibsKeystore.exists()) {
            create("dadlibs") {
                storeFile = dadlibsKeystore
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    defaultConfig {
        applicationId = "com.brendan.dadlibs"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.2.1"
        buildConfigField("String", "COPYRIGHT", "\"Copyright © $buildYear Brendan Mitchell\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        signingConfigs.findByName("dadlibs")?.let { dadlibs ->
            getByName("debug").signingConfig = dadlibs
            getByName("release").signingConfig = dadlibs
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.room.runtime)
    implementation(libs.room.common.jvm)
    implementation(libs.room.runtime.android)
    implementation(libs.process.phoenix)
    implementation(libs.androidx.preference)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.markwon.core)
    implementation(libs.markwon.ext.tables)
    implementation(libs.markwon.ext.strikethrough)
    implementation(libs.moshi.moshi)

    annotationProcessor(libs.room.compiler)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit.v115)
    androidTestImplementation(libs.androidx.espresso.core.v351)
}
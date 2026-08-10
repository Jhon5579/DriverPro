import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()

if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {

    namespace = "com.driverpro.app"

    compileSdk = 34


    signingConfigs {

        create("release") {

            storeFile = file(
                keystoreProperties["storeFile"] as String
            )

            storePassword =
                keystoreProperties["storePassword"] as String

            keyAlias =
                keystoreProperties["keyAlias"] as String

            keyPassword =
                keystoreProperties["keyPassword"] as String
        }

    }


    defaultConfig {

        applicationId = "com.driverpro.app"

        minSdk = 24

        targetSdk = 34

        versionCode = 2

        versionName = "1.1.0"


        vectorDrawables {

            useSupportLibrary = true

        }

    }


    buildTypes {

        release {

            signingConfig =
                signingConfigs.getByName("release")


            isMinifyEnabled = false


            proguardFiles(

                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),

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


    buildFeatures {

        compose = true

    }


    packaging {

        resources {

            excludes += "/META-INF/{AL2.0,LGPL2.1}"

        }

    }

}



dependencies {


    implementation(platform("androidx.compose:compose-bom:2024.10.01"))


    implementation("androidx.compose.ui:ui")

    implementation("androidx.compose.ui:ui-graphics")

    implementation("androidx.compose.ui:ui-tooling-preview")


    implementation("androidx.compose.material3:material3")


    implementation("androidx.compose.material:material-icons-extended")


    implementation("androidx.activity:activity-compose:1.9.3")


    implementation("androidx.core:core-ktx:1.13.1")


    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")


    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")


    implementation("androidx.navigation:navigation-compose:2.8.4")


    implementation("io.coil-kt:coil-compose:2.7.0")



    // ROOM

    implementation("androidx.room:room-runtime:2.6.1")

    implementation("androidx.room:room-ktx:2.6.1")

    ksp("androidx.room:room-compiler:2.6.1")



    // OCR

    implementation("com.google.mlkit:text-recognition:16.0.1")



    // GOOGLE ADMOB

    implementation("com.google.android.gms:play-services-ads:23.6.0")



    debugImplementation("androidx.compose.ui:ui-tooling")

}
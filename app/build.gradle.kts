plugins {
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp")   // Materi Pertemuan 12: generate kode Room
}

android {
    namespace = "com.example.janjisehat"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.janjisehat"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures{
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.gridlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    // Library tambahan
    implementation("androidx.recyclerview:recyclerview:1.3.2")     // Daftar dokter (RecyclerView)
    implementation("com.github.bumptech.glide:glide:4.16.0")      // Gambar dari URL (ListView/Custom Adapter)
    implementation("androidx.viewpager2:viewpager2:1.1.0")         // Onboarding (ViewPager2)
    implementation("com.tbuonomo:dotsindicator:5.1.0")             // Penanda halaman onboarding
    implementation("com.google.zxing:core:3.5.3")                  // Generate QR Code kartu antrean

    // Materi Pertemuan 12: Room Database (fitur Catatan Kesehatan)
    val roomVersion = "2.8.4"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // Materi Pertemuan 13
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Fitur tambahan: peta lokasi praktik dokter (osmdroid + tile CARTO)
    implementation("org.osmdroid:osmdroid-android:6.1.20")
}
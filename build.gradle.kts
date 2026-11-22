// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // Materi Pertemuan 12: KSP untuk Room (versi KSP 2.3.x cocok dengan built-in Kotlin AGP 9)
    id("com.google.devtools.ksp") version "2.3.10" apply false
}

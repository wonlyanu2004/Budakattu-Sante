// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false

    // Explicitly enforce a stable, compatible compose-compiler integration baseline
    alias(libs.plugins.kotlin.compose) apply false

    // Explicitly pin a matching KSP engine baseline for code generation tasks
    id("com.google.devtools.ksp") version "2.0.21-1.0.26" apply false
}
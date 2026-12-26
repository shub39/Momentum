/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "shub39.facedetection"
    compileSdk { version = release(libs.versions.targetSdk.get().toInt()) { minorApiLevel = 2 } }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll(
            "-Xreturn-value-checker=full",
            "-Xexpect-actual-classes",
            "-Xcontext-sensitive-resolution",
            "-Xcompanion-blocks-and-extensions",
            "-Xfull-value-classes",
        )
        optIn.addAll("ExperimentalStdlibApi")
    }
}

dependencies {
    implementation(project(":common:core"))

    implementation(libs.androidx.exifinterface)
    implementation(libs.tasks.vision)
    implementation(libs.kotlinx.coroutines.core)
}

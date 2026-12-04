/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

buildscript {
    repositories {
        // 阿里云镜像优先，官方仓库兜底（镜像同步有延迟时新包仍可解析）
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:9.1.1")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.21")
        classpath("org.jetbrains.kotlin:compose-compiler-gradle-plugin:2.3.21")
        classpath("com.google.dagger:hilt-android-gradle-plugin:2.60.1")
        classpath("androidx.baselineprofile:androidx.baselineprofile.gradle.plugin:1.4.1")
    }
}

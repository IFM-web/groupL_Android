// Top-level build file where you can add configuration options common to all sub-projects/modules.

buildscript {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
    dependencies{
//        classpath ("com.android.tools.build:gradle:8.2.1")
        classpath ("com.android.tools.build:gradle:8.4.0")
    }

}
//
//allprojects {
//    repositories {
//       // google()
//        mavenCentral()
//
//    }
//}


plugins {
  //  id("com.android.application") version "8.2.1" apply false
    id("com.android.application") version "8.9.1" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" // 👈 required for Compose
    id("com.google.gms.google-services") version "4.4.0" apply false
    id("com.google.firebase.crashlytics") version "2.9.9" apply false
}
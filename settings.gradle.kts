pluginManagement {
    repositories {
        maven("https://jitpack.io")
        google()
        mavenCentral()
        gradlePluginPortal()

    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://jitpack.io")
        google()
        mavenCentral()

        maven {
            url = uri("https://maven.regulaforensics.com/RegulaDocumentReader")
        }
    }
}

rootProject.name = "IFMApp"
include(":app")
 
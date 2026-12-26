plugins { id("com.android.application") }

val releaseStoreFile = rootProject.file("release-keystore.jks")
val releaseStorePassword = providers.environmentVariable("IPHONE17_STORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("IPHONE17_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("IPHONE17_KEY_PASSWORD").orNull

android {
    namespace = "dev.iphone17"
    compileSdk = 36
    defaultConfig {
        applicationId = "dev.iphone17"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.2.0"
    }
    signingConfigs {
        create("projectRelease") {
            storeFile = releaseStoreFile
            storePassword = releaseStorePassword
            keyAlias = releaseKeyAlias
            keyPassword = releaseKeyPassword
        }
    }
    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("projectRelease")
            isMinifyEnabled = false
        }
    }
}

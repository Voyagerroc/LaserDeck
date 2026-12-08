import java.io.FileInputStream
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
}

// İmzalama bilgileri depoya girmez: android/keystore.properties (gitignore'da)
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) FileInputStream(f).use { load(it) }
}

android {
    namespace = "com.voyagerroc.laserdeck.ptt"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.voyagerroc.laserdeck.ptt"
        minSdk = 26
        targetSdk = 36
        versionCode = 15
        versionName = "2.1.1"
    }

    // İki dağıtım kanalı, AYNI applicationId:
    //  - play: Google Play. Uygulama içi güncelleme denetimi YOK, INTERNET izni YOK.
    //    Play'den kurulan uygulama kendini Play dışından güncelleyemez/yönlendiremez
    //    (Device and Network Abuse politikası). AAB: :app:bundlePlayRelease
    //  - site: laserdeck-ptt.voyagerroc.workers.dev üzerinden yan yükleme. Sürüm
    //    denetimi ve INTERNET yalnızca burada (src/site/). APK: :app:assembleSiteRelease
    // İki kanal farklı anahtarla imzalanır (Play App Signing ve yerel anahtar);
    // biri diğerinin üzerine kurulamaz.
    flavorDimensions += "dist"
    productFlavors {
        create("play") {
            dimension = "dist"
        }
        create("site") {
            dimension = "dist"
        }
    }

    signingConfigs {
        if (keystoreProps.isNotEmpty()) {
            create("release") {
                storeFile = file(keystoreProps["storeFile"] as String)
                storePassword = keystoreProps["storePassword"] as String
                keyAlias = keystoreProps["keyAlias"] as String
                keyPassword = keystoreProps["keyPassword"] as String
                // Yan yükleme (site üzerinden kurulum) için tüm şemalarla imzala.
                // Varsayılanda yalnızca v2 üretiliyordu; bazı OEM doğrulayıcıları
                // ve eski kurulum akışları v1 ya da v3 bekliyor. Play AAB'yi
                // Play App Signing kendi anahtarıyla yeniden imzalar.
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            // R8: kullanılmayan kod ve kaynaklar atılır. Uygulama yansıma ya da
            // serileştirme kullanmıyor; korunması gerekenler proguard-rules.pro'da.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (keystoreProps.isNotEmpty()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    testImplementation("junit:junit:4.13.2")
    // android.jar'daki org.json yalnızca boş bir taslak; gerçek uygulama olmadan
    // MessageStore birim testinde çalışamaz.
    testImplementation("org.json:json:20260814")
}

import java.util.Properties
import java.security.KeyStore
import java.security.MessageDigest
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
val signingHome = file(System.getenv("FOTOGUARD_SIGNING_HOME") ?: "${System.getProperty("user.home")}/.fotoguard-signing")
val props = Properties()
val propsFile = signingHome.resolve("signing.properties")
if (propsFile.isFile) propsFile.inputStream().use { props.load(it) }
val keyFile = signingHome.resolve("fotoguard.p12")
val configured = keyFile.isFile && propsFile.isFile && signingHome.resolve("certificate.sha256").isFile &&
    !props.getProperty("password").isNullOrBlank()
android {
    namespace = "de.parip69.fotoguard"
    compileSdk = 35
    defaultConfig {
        applicationId = "de.parip69.fotoguard"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
    signingConfigs {
        if (configured) create("permanent") {
            storeFile = keyFile
            storePassword = props.getProperty("password")
            keyAlias = "fotoguard"
            keyPassword = props.getProperty("password")
            storeType = "PKCS12"
        }
    }
    buildTypes {
        debug { signingConfig = if (configured) signingConfigs.getByName("permanent") else null }
        release { signingConfig = if (configured) signingConfigs.getByName("permanent") else null; isMinifyEnabled = false }
    }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
val verifySigning by tasks.registering {
    doLast {
        check(configured) { "Signatur fehlt. scripts/Setup-Signing.ps1 ausführen. Niemals einen Ersatzschlüssel automatisch erzeugen." }
        val ks = KeyStore.getInstance("PKCS12")
        keyFile.inputStream().use { ks.load(it, props.getProperty("password").toCharArray()) }
        val cert = requireNotNull(ks.getCertificate("fotoguard"))
        val hash = MessageDigest.getInstance("SHA-256").digest(cert.encoded).joinToString("") { "%02x".format(it) }
        check(hash.equals(signingHome.resolve("certificate.sha256").readText().trim(), ignoreCase=true)) { "Zertifikat-Fingerabdruck stimmt nicht! Build abgebrochen." }
    }
}
tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(verifySigning) }
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}

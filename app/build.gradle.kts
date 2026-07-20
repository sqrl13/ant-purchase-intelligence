import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties
import java.net.URI

val signingPropertiesFile = rootProject.file("keystore.properties")
val releaseSigning = Properties().apply { if (signingPropertiesFile.exists()) signingPropertiesFile.inputStream().use(::load) }
val backendBaseUrl = providers.gradleProperty("BACKEND_BASE_URL").orNull ?: "https://example.invalid/"
val privacyPolicyUrl = providers.gradleProperty("PRIVACY_POLICY_URL").orNull ?: "https://example.invalid/privacy"
val termsUrl = providers.gradleProperty("TERMS_URL").orNull ?: "https://example.invalid/terms"
val accountDeletionUrl = providers.gradleProperty("ACCOUNT_DELETION_URL").orNull ?: "https://example.invalid/delete-account"
val legalDocumentVersion = providers.gradleProperty("LEGAL_DOCUMENT_VERSION").orNull ?: "unpublished"
val requestedVersionCode = providers.gradleProperty("VERSION_CODE").orNull
val appVersionCode = requestedVersionCode?.toIntOrNull() ?: 1
val appVersionName = providers.gradleProperty("VERSION_NAME").orNull ?: "1.0.0"
require(requestedVersionCode == null || appVersionCode > 0) { "VERSION_CODE must be a positive integer." }
require(appVersionName.isNotBlank()) { "VERSION_NAME cannot be blank." }
fun buildConfigString(value: String) = "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""
fun publicHttps(value: String) = runCatching {
    val uri = URI(value)
    uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.host != "example.invalid" && !uri.host.endsWith(".example.com")
}.getOrDefault(false)

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.kotlinKapt)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.ant.intelligence"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.ant.intelligence"
        minSdk = 26
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "BACKEND_BASE_URL", buildConfigString(backendBaseUrl))
        buildConfigField("String", "PRIVACY_POLICY_URL", buildConfigString(privacyPolicyUrl))
        buildConfigField("String", "TERMS_URL", buildConfigString(termsUrl))
        buildConfigField("String", "ACCOUNT_DELETION_URL", buildConfigString(accountDeletionUrl))
        buildConfigField("String", "LEGAL_DOCUMENT_VERSION", buildConfigString(legalDocumentVersion))
        buildConfigField("boolean", "DEMO_MODE", "true")
    }

    buildFeatures { compose = true; buildConfig = true }
    sourceSets.getByName("androidTest").assets.setSrcDirs(listOf("$projectDir/schemas"))
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }

    buildTypes {
        debug { applicationIdSuffix = ".debug"; versionNameSuffix = "-debug" }
        release {
            buildConfigField("boolean", "DEMO_MODE", "false")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    signingConfigs {
        if (signingPropertiesFile.exists()) create("production") {
            storeFile = rootProject.file(requireNotNull(releaseSigning.getProperty("storeFile")))
            storePassword = requireNotNull(releaseSigning.getProperty("storePassword"))
            keyAlias = requireNotNull(releaseSigning.getProperty("keyAlias"))
            keyPassword = requireNotNull(releaseSigning.getProperty("keyPassword"))
            enableV1Signing = true; enableV2Signing = true; enableV3Signing = true; enableV4Signing = true
        }
    }
    if (signingPropertiesFile.exists()) buildTypes.named("release") { signingConfig = signingConfigs.getByName("production") }
    packaging.resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.concurrent.futures)
    implementation(libs.androidx.concurrent.futures.ktx)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)
    kapt(libs.kotlin.metadata.jvm)
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.hilt.work)
    kapt(libs.androidx.hilt.compiler)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime)
    implementation(libs.coil.compose)
    implementation(libs.retrofit.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.google.mlkit.document.scanner)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.concurrent.futures)
    androidTestImplementation(libs.androidx.concurrent.futures.ktx)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

kapt {
    correctErrorTypes = true
    arguments { arg("room.schemaLocation", "$projectDir/schemas") }
}

val verifyProductionConfiguration by tasks.registering {
    doLast {
        require(publicHttps(backendBaseUrl) && backendBaseUrl.endsWith("/")) { "Production requires -PBACKEND_BASE_URL=https://api.your-domain.example/" }
        require(publicHttps(privacyPolicyUrl)) { "Production requires -PPRIVACY_POLICY_URL=https://your-domain.example/privacy" }
        require(publicHttps(termsUrl)) { "Production requires -PTERMS_URL=https://your-domain.example/terms" }
        require(publicHttps(accountDeletionUrl)) { "Production requires -PACCOUNT_DELETION_URL=https://your-domain.example/delete-account" }
        require(legalDocumentVersion != "unpublished") { "Production requires -PLEGAL_DOCUMENT_VERSION=YYYY-MM-DD or another published legal version." }
        require(signingPropertiesFile.exists()) { "Production requires untracked keystore.properties. See keystore.properties.example." }
    }
}
tasks.matching { it.name == "bundleRelease" || it.name == "assembleRelease" }.configureEach { dependsOn(verifyProductionConfiguration) }

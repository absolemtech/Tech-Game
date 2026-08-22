import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.TaskAction
import java.io.File

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.enzog.aprendecomputacion"
    minSdk = 24
    targetSdk = 36
    versionCode = 6
    versionName = "1.7"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/missing-release-keystore.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD") ?: ""
      keyAlias = System.getenv("KEY_ALIAS") ?: ""
      keyPassword = System.getenv("KEY_PASSWORD") ?: ""
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
}

abstract class ValidateReleaseSigningTask : DefaultTask() {
  @get:Input
  @get:Optional
  abstract val keystorePath: Property<String>

  @get:Input
  @get:Optional
  abstract val storePassword: Property<String>

  @get:Input
  @get:Optional
  abstract val keyAliasValue: Property<String>

  @get:Input
  @get:Optional
  abstract val keyPassword: Property<String>

  @TaskAction
  fun validate() {
    val values = mapOf(
      "KEYSTORE_PATH" to keystorePath.orNull,
      "STORE_PASSWORD" to storePassword.orNull,
      "KEY_ALIAS" to keyAliasValue.orNull,
      "KEY_PASSWORD" to keyPassword.orNull
    )
    val missing = values.filterValues { it.isNullOrBlank() }.keys
    check(missing.isEmpty()) {
      "Release signing requires external environment variables: ${missing.joinToString(", ")}. " +
        "Do not commit keystores or passwords."
    }
    val keystore = File(keystorePath.get())
    check(keystore.exists()) {
      "Release signing keystore not found at KEYSTORE_PATH=${keystore.absolutePath}."
    }
  }
}

val validateReleaseSigning = tasks.register<ValidateReleaseSigningTask>("validateReleaseSigning") {
  group = "verification"
  description = "Fails release builds early when the external upload keystore is not configured."
  keystorePath.set(providers.environmentVariable("KEYSTORE_PATH"))
  storePassword.set(providers.environmentVariable("STORE_PASSWORD"))
  keyAliasValue.set(providers.environmentVariable("KEY_ALIAS"))
  keyPassword.set(providers.environmentVariable("KEY_PASSWORD"))
}

// P4.3 -- release gate de audio/legal. Debug NUNCA depende de esta tarea: un
// asset ausente en debug queda silencioso a proposito (ver SoundManager), pero
// un release sin los 6 .ogg reales + su licencia documentada no debe salir.
abstract class ValidateReleaseAudioAssetsTask : DefaultTask() {
  @get:InputDirectory
  @get:Optional
  abstract val audioDir: DirectoryProperty

  @get:InputFile
  @get:Optional
  abstract val legalFile: RegularFileProperty

  @TaskAction
  fun validate() {
    val requiredFiles = listOf(
      "music_loop.ogg",
      "sfx_click.ogg",
      "sfx_correct.ogg",
      "sfx_error.ogg",
      "sfx_chest.ogg",
      "sfx_levelup.ogg"
    )
    val dir = audioDir.get().asFile
    val missingOrEmpty = requiredFiles.filter { name ->
      val f = File(dir, name)
      !f.exists() || f.length() == 0L
    }
    check(missingOrEmpty.isEmpty()) {
      "Release build blocked: missing or empty audio assets in " +
        "app/src/main/assets/audio/: ${missingOrEmpty.joinToString(", ")}. " +
        "Debug builds tolerate this; release does not. See assets/audio/README.md."
    }

    val legal = legalFile.get().asFile
    check(legal.exists()) { "Release build blocked: LEGAL.md not found at ${legal.absolutePath}." }
    val legalText = legal.readText()
    val pendingFiles = requiredFiles.filter { name ->
      val rowRegex = Regex("""\|\s*`$name`\s*\|(.*)\|\s*$""", RegexOption.MULTILINE)
      val row = rowRegex.find(legalText)?.groupValues?.get(1)
      row == null || row.contains("(pending)")
    }
    check(pendingFiles.isEmpty()) {
      "Release build blocked: LEGAL.md still has pending license/author/source for: " +
        "${pendingFiles.joinToString(", ")}. Fill in the audio table in LEGAL.md before release."
    }
  }
}

val validateReleaseAudioAssets = tasks.register<ValidateReleaseAudioAssetsTask>("validateReleaseAudioAssets") {
  group = "verification"
  description = "Fails release builds when any of the 6 required audio assets is missing/empty, or LEGAL.md still has a pending license entry for one of them."
  audioDir.set(layout.projectDirectory.dir("src/main/assets/audio"))
  legalFile.set(layout.projectDirectory.file("../../LEGAL.md"))
}

tasks.configureEach {
  if (name in listOf("assembleRelease", "bundleRelease")) {
    dependsOn(validateReleaseSigning)
    dependsOn(validateReleaseAudioAssets)
  }
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  // implementation(libs.coil.compose)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.moshi.kotlin)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.moshi.kotlin.codegen)
}

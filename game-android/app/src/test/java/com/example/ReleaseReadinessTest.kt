package com.example

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ReleaseReadinessTest {

  private fun projectRoot(): File {
    var dir = File(System.getProperty("user.dir") ?: ".").absoluteFile
    while (dir.parentFile != null && !File(dir, "app/build.gradle.kts").exists()) {
      dir = dir.parentFile ?: dir
    }
    return dir
  }

  private fun activeGradleLines(file: File): List<String> =
    file.readLines().map { it.trim() }.filter { it.isNotBlank() && !it.startsWith("//") }

  @Test
  fun application_id_is_owned_release_id() {
    val gradle = File(projectRoot(), "app/build.gradle.kts").readText()
    assertTrue(gradle.contains("""applicationId = "com.enzog.aprendecomputacion""""))
    assertFalse(gradle.contains("""applicationId = "com.aistudio.pctec.gmrqzs""""))
  }

  @Test
  fun release_signing_requires_external_environment() {
    val gradle = File(projectRoot(), "app/build.gradle.kts").readText()
    listOf("KEYSTORE_PATH", "STORE_PASSWORD", "KEY_ALIAS", "KEY_PASSWORD").forEach {
      assertTrue("Missing release signing env var check for $it", gradle.contains(it))
    }
    assertTrue(gradle.contains("validateReleaseSigning"))
    assertFalse(gradle.contains("my-upload-key.jks"))
  }

  @Test
  fun chest_price_ui_text_reads_from_single_source_never_hardcoded() {
    // P4.1: UI debe mostrar el precio leyendo RewardRules.CHEST_PRICE — nunca un
    // número suelto. Si alguien vuelve a hardcodear "300"/"500" en el texto del
    // botón/tienda, este test falla y avisa antes de que quede desincronizado.
    val dashboard = File(projectRoot(), "app/src/main/java/com/example/ui/screens/MainDashboard.kt").readText()
    assertTrue(
      "El costo del cofre debe interpolar RewardRules.CHEST_PRICE",
      dashboard.contains("\${RewardRules.CHEST_PRICE}")
    )
    assertFalse("No debe quedar el precio viejo hardcodeado", dashboard.contains("500 ORO"))
    assertFalse("No debe hardcodear el nuevo precio tampoco", dashboard.contains("300 ORO"))
  }

  @Test
  fun unused_network_database_and_firebase_dependencies_are_not_active() {
    val lines = activeGradleLines(File(projectRoot(), "app/build.gradle.kts"))
    val activeText = lines.joinToString("\n")
    listOf(
      "implementation(platform(libs.firebase.bom))",
      "implementation(libs.androidx.room.ktx)",
      "implementation(libs.androidx.room.runtime)",
      "implementation(libs.converter.moshi)",
      "implementation(libs.logging.interceptor)",
      "implementation(libs.okhttp)",
      "implementation(libs.retrofit)",
      "\"ksp\"(libs.androidx.room.compiler)",
      "alias(libs.plugins.secrets)"
    ).forEach {
      assertFalse("Dependency/plugin should not be active: $it", activeText.contains(it))
    }
  }

  @Test
  fun dead_version_catalog_aliases_stay_removed() {
    // P4.2.4: Firebase/Room/Retrofit/OkHttp/Camera/Location/Secrets ya no
    // tienen NADA que las use (ni siquiera comentado) -- si alguien las
    // reintroduce en el catálogo sin usarlas, este test avisa.
    val catalog = File(projectRoot(), "gradle/libs.versions.toml").readText()
    listOf(
      "firebaseBom", "firebase-bom", "firebase-ai",
      "roomRuntime", "roomKtx", "roomCompiler", "androidx-room-",
      "retrofit =", "converterMoshi", "converter-moshi",
      "okhttp =", "loggingInterceptor", "logging-interceptor",
      "cameraCamera2", "cameraLifecycle", "cameraView", "cameraCore", "androidx-camera-",
      "playServicesLocation", "play-services-location",
      "secretsGradlePlugin", "secrets ="
    ).forEach {
      assertFalse("Dead catalog alias should stay removed: $it", catalog.contains(it))
    }
  }

  @Test
  fun foojay_resolver_plugin_is_not_present() {
    // P4.2.4: rompía builds offline (intenta resolver/descargar un JDK toolchain
    // por red). El proyecto no declara ningún jvmToolchain{}, así que no hace falta.
    val settings = File(projectRoot(), "settings.gradle.kts").readText()
    assertFalse(settings.contains("foojay"))
  }

  @Test
  fun gradle_wrapper_is_pinned_to_9_6_1() {
    val props = File(projectRoot(), "gradle/wrapper/gradle-wrapper.properties").readText()
    assertTrue(props.contains("gradle-9.6.1-bin.zip"))
  }
}

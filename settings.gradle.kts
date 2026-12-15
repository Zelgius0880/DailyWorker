pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "dailyWorker"

val parentLocal = File(settingsDir.parentFile, "local.properties")
if (parentLocal.exists() && System.getProperty("android.home") == null) {
    val sdk = java.util.Properties()
        .apply { parentLocal.inputStream().use { load(it) } }
        .getProperty("sdk.dir")
    if (sdk != null) System.setProperty("android.home", sdk)
}
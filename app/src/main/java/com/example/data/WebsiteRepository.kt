package com.example.data

import android.content.Context
import com.example.model.AppCatalogEntry
import com.example.model.SiteBrandConfig
import com.example.model.VersionHistoryItem
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import org.json.JSONArray
import org.json.JSONObject

class WebsiteRepository(private val context: Context) {

  private val prefs = context.getSharedPreferences("appdock_prefs", Context.MODE_PRIVATE)

  private val appsOverrideFile: File
    get() = File(context.filesDir, "apps_override.json")

  private val configOverrideFile: File
    get() = File(context.filesDir, "config_override.js")

  private val configStateFile: File
    get() = File(context.filesDir, "config_state.json")

  fun isBengali(): Boolean = prefs.getBoolean("is_bengali", false)

  fun setBengali(enabled: Boolean) {
    prefs.edit().putBoolean("is_bengali", enabled).apply()
  }

  fun isDarkThemeOverride(): Boolean? =
    if (prefs.contains("is_dark_theme")) prefs.getBoolean("is_dark_theme", false) else null

  fun setDarkThemeOverride(dark: Boolean) {
    prefs.edit().putBoolean("is_dark_theme", dark).apply()
  }

  fun loadCategories(): List<String> {
    return runCatching {
        val raw =
          context.assets.open("website/data/categories.json").bufferedReader().use { it.readText() }
        val arr = JSONObject(raw).optJSONArray("categories") ?: JSONArray()
        (0 until arr.length()).mapNotNull { idx ->
          arr.optJSONObject(idx)?.optString("name")?.takeIf { it.isNotBlank() }
        }
      }
      .getOrDefault(
        listOf(
          "Productivity",
          "Personalization",
          "Utilities",
          "Education",
          "Communication",
          "Experimental",
          "Other",
        )
      )
  }

  fun loadApps(): List<AppCatalogEntry> {
    val jsonText =
      if (appsOverrideFile.exists()) {
        appsOverrideFile.readText()
      } else {
        context.assets.open("website/data/apps.json").bufferedReader().use { it.readText() }
      }
    return parseAppsJson(jsonText)
  }

  fun saveApps(apps: List<AppCatalogEntry>): String {
    val json = serializeAppsJson(apps)
    appsOverrideFile.writeText(json)
    return json
  }

  fun exportAppsJson(apps: List<AppCatalogEntry>): String = serializeAppsJson(apps)

  fun resetAppsToBundled(): List<AppCatalogEntry> {
    if (appsOverrideFile.exists()) appsOverrideFile.delete()
    return loadApps()
  }

  fun hasAppsOverride(): Boolean = appsOverrideFile.exists()

  fun loadSiteConfig(): SiteBrandConfig {
    if (configStateFile.exists()) {
      runCatching {
        val obj = JSONObject(configStateFile.readText())
        val defaults = SiteBrandConfig()
        return SiteBrandConfig(
          siteName = obj.optString("siteName", defaults.siteName),
          siteNameBn = obj.optString("siteNameBn", defaults.siteNameBn),
          brandName = obj.optString("brandName", defaults.brandName),
          brandNameBn = obj.optString("brandNameBn", defaults.brandNameBn),
          tagline = obj.optString("tagline", defaults.tagline),
          taglineBn = obj.optString("taglineBn", defaults.taglineBn),
          heroEyebrow = obj.optString("heroEyebrow", defaults.heroEyebrow),
          heroEyebrowBn = obj.optString("heroEyebrowBn", defaults.heroEyebrowBn),
          heroHeading = obj.optString("heroHeading", defaults.heroHeading),
          heroHeadingBn = obj.optString("heroHeadingBn", defaults.heroHeadingBn),
          heroDescription = obj.optString("heroDescription", defaults.heroDescription),
          heroDescriptionBn = obj.optString("heroDescriptionBn", defaults.heroDescriptionBn),
          developerName = obj.optString("developerName", defaults.developerName),
          developerNameBn = obj.optString("developerNameBn", defaults.developerNameBn),
          developerRole = obj.optString("developerRole", defaults.developerRole),
          developerRoleBn = obj.optString("developerRoleBn", defaults.developerRoleBn),
          developerIntro = obj.optString("developerIntro", defaults.developerIntro),
          developerIntroBn = obj.optString("developerIntroBn", defaults.developerIntroBn),
          developerPhilosophy = obj.optString("developerPhilosophy", defaults.developerPhilosophy),
          developerPhilosophyBn = obj.optString("developerPhilosophyBn", defaults.developerPhilosophyBn),
          developerDisclaimer = obj.optString("developerDisclaimer", defaults.developerDisclaimer),
          developerDisclaimerBn = obj.optString("developerDisclaimerBn", defaults.developerDisclaimerBn),
          email = obj.optString("email", ""),
          github = obj.optString("github", ""),
          whatsapp = obj.optString("whatsapp", ""),
          messenger = obj.optString("messenger", ""),
          telegram = obj.optString("telegram", ""),
          website = obj.optString("website", ""),
        )
      }
    }
    return SiteBrandConfig()
  }

  fun saveSiteConfig(config: SiteBrandConfig): String {
    val stateObj =
      JSONObject().apply {
        put("siteName", config.siteName)
        put("siteNameBn", config.siteNameBn)
        put("brandName", config.brandName)
        put("brandNameBn", config.brandNameBn)
        put("tagline", config.tagline)
        put("taglineBn", config.taglineBn)
        put("heroEyebrow", config.heroEyebrow)
        put("heroEyebrowBn", config.heroEyebrowBn)
        put("heroHeading", config.heroHeading)
        put("heroHeadingBn", config.heroHeadingBn)
        put("heroDescription", config.heroDescription)
        put("heroDescriptionBn", config.heroDescriptionBn)
        put("developerName", config.developerName)
        put("developerNameBn", config.developerNameBn)
        put("developerRole", config.developerRole)
        put("developerRoleBn", config.developerRoleBn)
        put("developerIntro", config.developerIntro)
        put("developerIntroBn", config.developerIntroBn)
        put("developerPhilosophy", config.developerPhilosophy)
        put("developerPhilosophyBn", config.developerPhilosophyBn)
        put("developerDisclaimer", config.developerDisclaimer)
        put("developerDisclaimerBn", config.developerDisclaimerBn)
        put("email", config.email)
        put("github", config.github)
        put("whatsapp", config.whatsapp)
        put("messenger", config.messenger)
        put("telegram", config.telegram)
        put("website", config.website)
      }
    configStateFile.writeText(stateObj.toString(2))
    val jsText = buildConfigJs(config)
    configOverrideFile.writeText(jsText)
    return jsText
  }

  fun exportConfigJs(config: SiteBrandConfig): String = buildConfigJs(config)

  fun resetConfigToBundled(): SiteBrandConfig {
    if (configStateFile.exists()) configStateFile.delete()
    if (configOverrideFile.exists()) configOverrideFile.delete()
    return SiteBrandConfig()
  }

  fun hasConfigOverride(): Boolean = configOverrideFile.exists()

  fun openWebsiteResource(relativePath: String): InputStream? {
    val cleanPath = relativePath.trimStart('/').substringBefore('?').ifEmpty { "index.html" }
    if (cleanPath == "data/apps.json" && appsOverrideFile.exists()) {
      return ByteArrayInputStream(appsOverrideFile.readBytes())
    }
    if (cleanPath == "js/config.js" && configOverrideFile.exists()) {
      return ByteArrayInputStream(configOverrideFile.readBytes())
    }
    return runCatching { context.assets.open("website/$cleanPath") }.getOrNull()
  }

  private fun parseAppsJson(raw: String): List<AppCatalogEntry> {
    val root = JSONObject(raw)
    val arr = root.optJSONArray("apps") ?: return emptyList()
    val result = mutableListOf<AppCatalogEntry>()
    for (i in 0 until arr.length()) {
      val obj = arr.optJSONObject(i) ?: continue
      val historyArr = obj.optJSONArray("versionHistory") ?: JSONArray()
      val history =
        (0 until historyArr.length()).mapNotNull { idx ->
          historyArr.optJSONObject(idx)?.let { h ->
            VersionHistoryItem(
              version = h.optString("version", ""),
              date = h.optString("date", ""),
              notes = h.optString("notes", ""),
            )
          }
        }
      result.add(
        AppCatalogEntry(
          id = obj.optString("id", "app-$i"),
          name = obj.optString("name", "Untitled App"),
          nameBn = obj.optString("nameBn", ""),
          shortDescription = obj.optString("shortDescription", ""),
          shortDescriptionBn = obj.optString("shortDescriptionBn", ""),
          description = obj.optString("description", ""),
          descriptionBn = obj.optString("descriptionBn", ""),
          icon = obj.optString("icon", "assets/icons/sample-app.png"),
          category = obj.optString("category", "Utilities"),
          version = obj.optString("version", "1.0.0"),
          packageName = obj.optString("packageName", ""),
          minimumAndroid = obj.optString("minimumAndroid", "Android 10"),
          fileSize = obj.optString("fileSize", ""),
          releaseDate = obj.optString("releaseDate", ""),
          updatedDate = obj.optString("updatedDate", ""),
          downloadUrl = obj.optString("downloadUrl", ""),
          sha256 = obj.optString("sha256", ""),
          screenshots = obj.optJSONArray("screenshots").toStringList(),
          features = obj.optJSONArray("features").toStringList(),
          featuresBn = obj.optJSONArray("featuresBn").toStringList(),
          changelog = obj.optJSONArray("changelog").toStringList(),
          changelogBn = obj.optJSONArray("changelogBn").toStringList(),
          versionHistory = history,
          featured = obj.optBoolean("featured", false),
          isSample = obj.optBoolean("isSample", false),
          status = obj.optString("status", "published"),
        )
      )
    }
    return result
  }

  private fun serializeAppsJson(apps: List<AppCatalogEntry>): String {
    val arr = JSONArray()
    apps.forEach { app ->
      val obj =
        JSONObject().apply {
          put("id", app.id)
          put("name", app.name)
          if (app.nameBn.isNotBlank()) put("nameBn", app.nameBn)
          put("shortDescription", app.shortDescription)
          if (app.shortDescriptionBn.isNotBlank()) put("shortDescriptionBn", app.shortDescriptionBn)
          put("description", app.description)
          if (app.descriptionBn.isNotBlank()) put("descriptionBn", app.descriptionBn)
          put("icon", app.icon)
          put("category", app.category)
          put("version", app.version)
          put("packageName", app.packageName)
          put("minimumAndroid", app.minimumAndroid)
          put("fileSize", app.fileSize)
          put("releaseDate", app.releaseDate)
          put("updatedDate", app.updatedDate)
          put("downloadUrl", app.downloadUrl)
          put("sha256", app.sha256)
          put("screenshots", JSONArray(app.screenshots))
          put("features", JSONArray(app.features))
          if (app.featuresBn.isNotEmpty()) put("featuresBn", JSONArray(app.featuresBn))
          put("changelog", JSONArray(app.changelog))
          if (app.changelogBn.isNotEmpty()) put("changelogBn", JSONArray(app.changelogBn))
          val historyArr = JSONArray()
          app.versionHistory.forEach { h ->
            historyArr.put(
              JSONObject().apply {
                put("version", h.version)
                put("date", h.date)
                put("notes", h.notes)
              }
            )
          }
          put("versionHistory", historyArr)
          put("featured", app.featured)
          put("isSample", app.isSample)
          put("status", app.status)
        }
      arr.put(obj)
    }
    return JSONObject().apply { put("apps", arr) }.toString(2)
  }

  private fun buildConfigJs(c: SiteBrandConfig): String {
    val root =
      JSONObject().apply {
        put("siteName", c.siteName)
        put("siteNameBn", c.siteNameBn)
        put("brandName", c.brandName)
        put("brandNameBn", c.brandNameBn)
        put("tagline", c.tagline)
        put("taglineBn", c.taglineBn)
        put("logoPath", "assets/logo/logo.png")
        put("faviconPath", "assets/logo/favicon.png")
        put("socialPreviewImage", "assets/images/social-preview.jpg")
        put(
          "hero",
          JSONObject().apply {
            put("eyebrow", c.heroEyebrow)
            put("eyebrowBn", c.heroEyebrowBn)
            put("heading", c.heroHeading)
            put("headingBn", c.heroHeadingBn)
            put("description", c.heroDescription)
            put("descriptionBn", c.heroDescriptionBn)
            put("primaryCtaLabel", "Browse All Apps")
            put("primaryCtaLabelBn", "সব অ্যাপ দেখুন")
            put("secondaryCtaLabel", "About This Platform")
            put("secondaryCtaLabelBn", "প্ল্যাটফর্ম সম্পর্কে")
          },
        )
        put(
          "developer",
          JSONObject().apply {
            put("name", c.developerName)
            put("nameBn", c.developerNameBn)
            put("role", c.developerRole)
            put("roleBn", c.developerRoleBn)
            put("intro", c.developerIntro)
            put("introBn", c.developerIntroBn)
            put("philosophy", c.developerPhilosophy)
            put("philosophyBn", c.developerPhilosophyBn)
            put("disclaimer", c.developerDisclaimer)
            put("disclaimerBn", c.developerDisclaimerBn)
          },
        )
        put(
          "contact",
          JSONObject().apply {
            put("email", c.email)
            put("github", c.github)
            put("whatsapp", c.whatsapp)
            put("messenger", c.messenger)
            put("telegram", c.telegram)
            put("website", c.website)
          },
        )
        put(
          "footer",
          JSONObject().apply {
            put(
              "licenseNote",
              "Static open distribution • Zero trackers • Powered by GitHub Pages & Releases",
            )
            put(
              "licenseNoteBn",
              "স্ট্যাটিক ওপেন ডিস্ট্রিবিউশন • কোনো ট্র্যাকার নেই • GitHub Pages ও Releases দ্বারা পরিচালিত",
            )
            put("repoUrl", c.github)
          },
        )
      }
    return "window.SITE_CONFIG = ${root.toString(2)};\n"
  }

  private fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optString(it).takeIf { s -> s.isNotBlank() } }
  }
}

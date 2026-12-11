package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.WebsiteRepository
import com.example.model.AppCatalogEntry
import com.example.model.MainTab
import com.example.model.SiteBrandConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppDockUiState(
  val selectedTab: MainTab = MainTab.Preview,
  val isBengali: Boolean = false,
  val isDarkThemeOverride: Boolean? = null,
  val apps: List<AppCatalogEntry> = emptyList(),
  val categories: List<String> = emptyList(),
  val siteConfig: SiteBrandConfig = SiteBrandConfig(),
  val hasAppsOverride: Boolean = false,
  val hasConfigOverride: Boolean = false,
  val previewReloadVersion: Int = 0,
  val previewTargetPage: String = "index.html",
  val statusMessage: String? = null,
)

class AppDockViewModel(application: Application) : AndroidViewModel(application) {
  val repository = WebsiteRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(AppDockUiState())
  val uiState: StateFlow<AppDockUiState> = _uiState.asStateFlow()

  init {
    reloadAll()
  }

  fun reloadAll() {
    _uiState.update {
      it.copy(
        isBengali = repository.isBengali(),
        isDarkThemeOverride = repository.isDarkThemeOverride(),
        apps = repository.loadApps(),
        categories = repository.loadCategories(),
        siteConfig = repository.loadSiteConfig(),
        hasAppsOverride = repository.hasAppsOverride(),
        hasConfigOverride = repository.hasConfigOverride(),
      )
    }
  }

  fun toggleLanguage() {
    val next = !_uiState.value.isBengali
    repository.setBengali(next)
    _uiState.update { it.copy(isBengali = next) }
  }

  fun toggleTheme(currentlyDark: Boolean) {
    val next = !currentlyDark
    repository.setDarkThemeOverride(next)
    _uiState.update { it.copy(isDarkThemeOverride = next) }
  }

  fun selectTab(tab: MainTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun navigatePreviewPage(page: String) {
    _uiState.update {
      it.copy(
        selectedTab = MainTab.Preview,
        previewTargetPage = page,
        previewReloadVersion = it.previewReloadVersion + 1,
      )
    }
  }

  fun triggerPreviewReload() {
    _uiState.update { it.copy(previewReloadVersion = it.previewReloadVersion + 1) }
  }

  fun upsertApp(entry: AppCatalogEntry, originalId: String? = null) {
    val cleanId =
      entry.id.trim().ifEmpty {
        entry.name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifEmpty { "custom-app" }
      }
    val sanitized = entry.copy(id = cleanId)
    val current = _uiState.value.apps.toMutableList()
    val existingIndex = current.indexOfFirst { it.id == (originalId ?: cleanId) }
    if (existingIndex >= 0) {
      current[existingIndex] = sanitized
    } else {
      current.add(0, sanitized)
    }
    repository.saveApps(current)
    val msg =
      if (_uiState.value.isBengali) "'${sanitized.name}' সংরক্ষিত হয়েছে"
      else "Saved '${sanitized.name}' to local apps.json preview"
    _uiState.update {
      it.copy(
        apps = current,
        hasAppsOverride = true,
        previewReloadVersion = it.previewReloadVersion + 1,
        statusMessage = msg,
      )
    }
  }

  fun deleteApp(id: String) {
    val updated = _uiState.value.apps.filterNot { it.id == id }
    repository.saveApps(updated)
    val msg =
      if (_uiState.value.isBengali) "'$id' মুছে ফেলা হয়েছে"
      else "Removed app entry '$id'"
    _uiState.update {
      it.copy(
        apps = updated,
        hasAppsOverride = true,
        previewReloadVersion = it.previewReloadVersion + 1,
        statusMessage = msg,
      )
    }
  }

  fun resetAppsToBundled() {
    val bundled = repository.resetAppsToBundled()
    val msg =
      if (_uiState.value.isBengali) "ডিফল্ট apps.json পুনরুদ্ধার করা হয়েছে"
      else "Restored bundled apps.json defaults"
    _uiState.update {
      it.copy(
        apps = bundled,
        hasAppsOverride = false,
        previewReloadVersion = it.previewReloadVersion + 1,
        statusMessage = msg,
      )
    }
  }

  fun saveSiteConfig(config: SiteBrandConfig) {
    repository.saveSiteConfig(config)
    val msg =
      if (_uiState.value.isBengali) "config.js সংরক্ষিত ও লাইভ প্রিভিউ আপডেট হয়েছে"
      else "Saved config.js changes & refreshed live preview"
    _uiState.update {
      it.copy(
        siteConfig = config,
        hasConfigOverride = true,
        previewReloadVersion = it.previewReloadVersion + 1,
        statusMessage = msg,
      )
    }
  }

  fun resetConfigToBundled() {
    val bundled = repository.resetConfigToBundled()
    val msg =
      if (_uiState.value.isBengali) "ডিফল্ট config.js ফিরিয়ে আনা হয়েছে"
      else "Restored default config.js"
    _uiState.update {
      it.copy(
        siteConfig = bundled,
        hasConfigOverride = false,
        previewReloadVersion = it.previewReloadVersion + 1,
        statusMessage = msg,
      )
    }
  }

  fun exportAppsJson(): String = repository.exportAppsJson(_uiState.value.apps)

  fun clearStatusMessage() {
    _uiState.update { it.copy(statusMessage = null) }
  }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppStrings
import com.example.model.MainTab
import com.example.ui.AppDockViewModel
import com.example.ui.screens.CatalogManagerScreen
import com.example.ui.screens.DeployGuideScreen
import com.example.ui.screens.LivePreviewScreen
import com.example.ui.screens.SiteConfigScreen
import com.example.ui.theme.AppDockTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: AppDockViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val isDark = uiState.isDarkThemeOverride ?: isSystemInDarkTheme()

      AppDockTheme(darkTheme = isDark, isBengali = uiState.isBengali) {
        AppDockCompanionApp(
          viewModel = viewModel,
          isDarkTheme = isDark,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDockCompanionApp(
  viewModel: AppDockViewModel,
  isDarkTheme: Boolean,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val strings = remember(uiState.isBengali) { AppStrings.forLang(uiState.isBengali) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  LaunchedEffect(uiState.statusMessage) {
    uiState.statusMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.clearStatusMessage()
    }
  }

  val navItems =
    listOf(
      Triple(MainTab.Preview, strings.tabPreview, Icons.Filled.Language to Icons.Outlined.Language),
      Triple(MainTab.Catalog, strings.tabCatalog, Icons.Filled.Apps to Icons.Outlined.Apps),
      Triple(MainTab.Config, strings.tabConfig, Icons.Filled.Tune to Icons.Outlined.Tune),
      Triple(MainTab.Deploy, strings.tabDeploy, Icons.Filled.RocketLaunch to Icons.Outlined.RocketLaunch),
    )

  val brandTitle =
    if (uiState.isBengali && uiState.siteConfig.brandNameBn.isNotBlank()) {
      uiState.siteConfig.brandNameBn
    } else {
      uiState.siteConfig.brandName
    }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 700.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Image(
                painter = painterResource(id = R.drawable.ic_appdock_foreground_1797004447076),
                contentDescription = "AppDock emblem",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)),
              )
              Spacer(Modifier.width(10.dp))
              Column {
                Text(
                  text = brandTitle,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = strings.studioSubtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          },
          actions = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              modifier = Modifier.padding(end = 4.dp),
            ) {
              FilledTonalButton(
                onClick = viewModel::toggleLanguage,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.testTag("lang_toggle_button"),
              ) {
                Text(
                  text = strings.langToggleLabel,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
              }
              IconButton(
                onClick = { viewModel.toggleTheme(isDarkTheme) },
                modifier = Modifier.testTag("theme_toggle_button"),
              ) {
                Icon(
                  imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                  contentDescription = if (isDarkTheme) "Light mode" else "Dark mode",
                )
              }
            }
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface,
            ),
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar {
            navItems.forEach { (tab, label, iconPair) ->
              val selected = uiState.selectedTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) iconPair.first else iconPair.second,
                    contentDescription = label,
                  )
                },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            navItems.forEach { (tab, label, iconPair) ->
              val selected = uiState.selectedTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) iconPair.first else iconPair.second,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }

        val notify: (String) -> Unit = { message ->
          scope.launch { snackbarHostState.showSnackbar(message) }
        }

        when (uiState.selectedTab) {
          MainTab.Preview ->
            LivePreviewScreen(
              repository = viewModel.repository,
              strings = strings,
              isBengali = uiState.isBengali,
              isDarkTheme = isDarkTheme,
              targetPage = uiState.previewTargetPage,
              reloadVersion = uiState.previewReloadVersion,
              onSelectPage = viewModel::navigatePreviewPage,
              onReload = viewModel::triggerPreviewReload,
              modifier = Modifier.fillMaxSize(),
            )
          MainTab.Catalog ->
            CatalogManagerScreen(
              apps = uiState.apps,
              categories = uiState.categories,
              strings = strings,
              isBengali = uiState.isBengali,
              hasOverride = uiState.hasAppsOverride,
              onSaveApp = viewModel::upsertApp,
              onDeleteApp = viewModel::deleteApp,
              onResetDefaults = viewModel::resetAppsToBundled,
              onExportJson = viewModel::exportAppsJson,
              onPreviewApp = { id -> viewModel.navigatePreviewPage("app.html?id=$id") },
              onNotify = notify,
              modifier = Modifier.fillMaxSize(),
            )
          MainTab.Config ->
            SiteConfigScreen(
              config = uiState.siteConfig,
              strings = strings,
              hasOverride = uiState.hasConfigOverride,
              onSaveConfig = viewModel::saveSiteConfig,
              onResetConfig = viewModel::resetConfigToBundled,
              onExportConfigJs = { draft -> viewModel.repository.exportConfigJs(draft) },
              onNotify = notify,
              modifier = Modifier.fillMaxSize(),
            )
          MainTab.Deploy ->
            DeployGuideScreen(
              strings = strings,
              modifier = Modifier.fillMaxSize(),
            )
        }
      }
    }
  }
}

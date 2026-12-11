package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.WebsiteRepository
import com.example.model.AppStrings

private const val LOCAL_ORIGIN = "https://appassets.androidplatform.net"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LivePreviewScreen(
  repository: WebsiteRepository,
  strings: AppStrings,
  isBengali: Boolean,
  isDarkTheme: Boolean,
  targetPage: String,
  reloadVersion: Int,
  onSelectPage: (String) -> Unit,
  onReload: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var canGoBack by remember { mutableStateOf(false) }
  var isLoading by remember { mutableStateOf(true) }

  BackHandler(enabled = canGoBack) {
    webViewRef?.goBack()
  }

  LaunchedEffect(reloadVersion, targetPage) {
    webViewRef?.let { wv ->
      val url = "$LOCAL_ORIGIN/${targetPage.trimStart('/')}"
      wv.loadUrl(url)
    }
  }

  LaunchedEffect(isBengali) {
    val langCode = if (isBengali) "bn" else "en"
    webViewRef?.evaluateJavascript(
      "if (window.SiteI18n) { window.SiteI18n.setLanguage('$langCode'); }",
      null,
    )
  }

  LaunchedEffect(isDarkTheme) {
    val themeMode = if (isDarkTheme) "dark" else "light"
    webViewRef?.evaluateJavascript(
      "if (window.ThemeManager) { try { localStorage.setItem('appdock_theme_preference', '$themeMode'); } catch(e){} window.ThemeManager.applyTheme('$themeMode'); }",
      null,
    )
  }

  Column(modifier = modifier.fillMaxSize()) {
    Surface(
      tonalElevation = 2.dp,
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (canGoBack) {
          IconButton(
            onClick = { webViewRef?.goBack() },
            modifier = Modifier.testTag("preview_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
            )
          }
        }
        Row(
          modifier = Modifier
            .weight(1f)
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val quickPages =
            listOf(
              strings.chipHome to "index.html",
              strings.chipAllApps to "apps.html",
              strings.chipSampleDetails to "app.html?id=sample-focus-board",
              strings.chipAbout to "about.html",
              strings.chipContact to "contact.html",
            )
          quickPages.forEach { (title, route) ->
            FilterChip(
              selected = targetPage == route,
              onClick = { onSelectPage(route) },
              label = { Text(title) },
              modifier = Modifier.testTag("preview_chip_${route.substringBefore('.')}"),
            )
          }
        }
        IconButton(
          onClick = onReload,
          modifier = Modifier.testTag("preview_reload_button"),
        ) {
          Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reload live preview")
        }
      }
    }

    if (isLoading) {
      LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      AndroidView(
        factory = { ctx ->
          WebView(ctx).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            webViewClient =
              object : WebViewClient() {
                override fun shouldInterceptRequest(
                  view: WebView?,
                  request: WebResourceRequest?,
                ): WebResourceResponse? {
                  val uri = request?.url ?: return null
                  if (uri.scheme == "https" && uri.host == "appassets.androidplatform.net") {
                    val path = (uri.path ?: "/index.html").trimStart('/').ifEmpty { "index.html" }
                    val stream = repository.openWebsiteResource(path) ?: return null
                    return WebResourceResponse(
                      guessMimeType(path),
                      "UTF-8",
                      200,
                      "OK",
                      mapOf("Cache-Control" to "no-store"),
                      stream,
                    )
                  }
                  return null
                }

                override fun shouldOverrideUrlLoading(
                  view: WebView?,
                  request: WebResourceRequest?,
                ): Boolean {
                  val uri = request?.url ?: return false
                  if (uri.host == "appassets.androidplatform.net") {
                    return false
                  }
                  runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri.toString()))
                    ctx.startActivity(intent)
                  }
                  return true
                }

                override fun onPageStarted(
                  view: WebView?,
                  url: String?,
                  favicon: android.graphics.Bitmap?,
                ) {
                  isLoading = true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                  isLoading = false
                  canGoBack = view?.canGoBack() == true
                  val langCode = if (isBengali) "bn" else "en"
                  val themeMode = if (isDarkTheme) "dark" else "light"
                  view?.evaluateJavascript(
                    "if (window.SiteI18n) { window.SiteI18n.setLanguage('$langCode'); }" +
                      "if (window.ThemeManager) { try { localStorage.setItem('appdock_theme_preference', '$themeMode'); } catch(e){} window.ThemeManager.applyTheme('$themeMode'); }",
                    null,
                  )
                }
              }
            webViewRef = this
            loadUrl("$LOCAL_ORIGIN/${targetPage.trimStart('/')}")
          }
        },
        modifier = Modifier.fillMaxSize().testTag("website_preview_webview"),
      )
    }
  }
}

private fun guessMimeType(path: String): String {
  val lower = path.lowercase()
  return when {
    lower.endsWith(".html") -> "text/html"
    lower.endsWith(".css") -> "text/css"
    lower.endsWith(".js") -> "application/javascript"
    lower.endsWith(".json") -> "application/json"
    lower.endsWith(".png") -> "image/png"
    lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
    lower.endsWith(".svg") -> "image/svg+xml"
    lower.endsWith(".xml") -> "application/xml"
    lower.endsWith(".txt") -> "text/plain"
    else -> "application/octet-stream"
  }
}

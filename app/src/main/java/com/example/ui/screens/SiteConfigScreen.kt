package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppStrings
import com.example.model.SiteBrandConfig

@Composable
fun SiteConfigScreen(
  config: SiteBrandConfig,
  strings: AppStrings,
  hasOverride: Boolean,
  onSaveConfig: (SiteBrandConfig) -> Unit,
  onResetConfig: () -> Unit,
  onExportConfigJs: (SiteBrandConfig) -> String,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboard = LocalClipboardManager.current
  var siteName by remember { mutableStateOf(config.siteName) }
  var siteNameBn by remember { mutableStateOf(config.siteNameBn) }
  var brandName by remember { mutableStateOf(config.brandName) }
  var brandNameBn by remember { mutableStateOf(config.brandNameBn) }
  var tagline by remember { mutableStateOf(config.tagline) }
  var taglineBn by remember { mutableStateOf(config.taglineBn) }
  var heroHeading by remember { mutableStateOf(config.heroHeading) }
  var heroHeadingBn by remember { mutableStateOf(config.heroHeadingBn) }
  var heroDescription by remember { mutableStateOf(config.heroDescription) }
  var heroDescriptionBn by remember { mutableStateOf(config.heroDescriptionBn) }
  var developerName by remember { mutableStateOf(config.developerName) }
  var developerIntro by remember { mutableStateOf(config.developerIntro) }
  var email by remember { mutableStateOf(config.email) }
  var github by remember { mutableStateOf(config.github) }
  var whatsapp by remember { mutableStateOf(config.whatsapp) }
  var messenger by remember { mutableStateOf(config.messenger) }
  var telegram by remember { mutableStateOf(config.telegram) }
  var website by remember { mutableStateOf(config.website) }

  LaunchedEffect(config) {
    siteName = config.siteName
    siteNameBn = config.siteNameBn
    brandName = config.brandName
    brandNameBn = config.brandNameBn
    tagline = config.tagline
    taglineBn = config.taglineBn
    heroHeading = config.heroHeading
    heroHeadingBn = config.heroHeadingBn
    heroDescription = config.heroDescription
    heroDescriptionBn = config.heroDescriptionBn
    developerName = config.developerName
    developerIntro = config.developerIntro
    email = config.email
    github = config.github
    whatsapp = config.whatsapp
    messenger = config.messenger
    telegram = config.telegram
    website = config.website
  }

  fun currentDraft() =
    config.copy(
      siteName = siteName,
      siteNameBn = siteNameBn,
      brandName = brandName,
      brandNameBn = brandNameBn,
      tagline = tagline,
      taglineBn = taglineBn,
      heroHeading = heroHeading,
      heroHeadingBn = heroHeadingBn,
      heroDescription = heroDescription,
      heroDescriptionBn = heroDescriptionBn,
      developerName = developerName,
      developerIntro = developerIntro,
      email = email,
      github = github,
      whatsapp = whatsapp,
      messenger = messenger,
      telegram = telegram,
      website = website,
    )

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = strings.configHeaderTitle,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = strings.configHeaderDesc,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    OutlinedTextField(
      value = brandName,
      onValueChange = { brandName = it },
      label = { Text("Brand Name (English)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("config_brand_name"),
    )
    OutlinedTextField(
      value = brandNameBn,
      onValueChange = { brandNameBn = it },
      label = { Text("Brand Name (বাংলা)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = siteName,
      onValueChange = { siteName = it },
      label = { Text("Website Title (English)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = siteNameBn,
      onValueChange = { siteNameBn = it },
      label = { Text("Website Title (বাংলা)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = tagline,
      onValueChange = { tagline = it },
      label = { Text("Tagline (English)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = taglineBn,
      onValueChange = { taglineBn = it },
      label = { Text("Tagline (বাংলা)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = heroHeading,
      onValueChange = { heroHeading = it },
      label = { Text("Hero Heading (English)") },
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = heroHeadingBn,
      onValueChange = { heroHeadingBn = it },
      label = { Text("Hero Heading (বাংলা)") },
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = heroDescription,
      onValueChange = { heroDescription = it },
      label = { Text("Hero Description (English)") },
      minLines = 2,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = heroDescriptionBn,
      onValueChange = { heroDescriptionBn = it },
      label = { Text("Hero Description (বাংলা)") },
      minLines = 2,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = developerName,
      onValueChange = { developerName = it },
      label = { Text("Developer Name") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = developerIntro,
      onValueChange = { developerIntro = it },
      label = { Text("Developer Introduction") },
      minLines = 2,
      modifier = Modifier.fillMaxWidth(),
    )

    Text(
      text = strings.contactLinksHeader,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    OutlinedTextField(
      value = email,
      onValueChange = { email = it },
      label = { Text("Email") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = github,
      onValueChange = { github = it },
      label = { Text("GitHub URL") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = whatsapp,
      onValueChange = { whatsapp = it },
      label = { Text("WhatsApp URL (https://wa.me/...)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = messenger,
      onValueChange = { messenger = it },
      label = { Text("Messenger URL (https://m.me/...)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = telegram,
      onValueChange = { telegram = it },
      label = { Text("Telegram URL") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = website,
      onValueChange = { website = it },
      label = { Text("Personal Website URL") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(
        onClick = { onSaveConfig(currentDraft()) },
        modifier = Modifier.weight(1f).testTag("save_config_button"),
      ) {
        Icon(Icons.Default.Save, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text(strings.saveAndPreview)
      }
      OutlinedButton(
        onClick = {
          clipboard.setText(AnnotatedString(onExportConfigJs(currentDraft())))
          onNotify(strings.copiedConfigJs)
        },
        modifier = Modifier.weight(1f).testTag("copy_config_js_button"),
      ) {
        Icon(Icons.Default.ContentCopy, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text(strings.copyConfigJs)
      }
    }
    if (hasOverride) {
      OutlinedButton(
        onClick = onResetConfig,
        modifier = Modifier.fillMaxWidth().testTag("reset_config_button"),
      ) {
        Icon(Icons.Default.RestartAlt, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text(strings.restoreDefaultConfig)
      }
    }
    Spacer(Modifier.height(16.dp))
  }
}

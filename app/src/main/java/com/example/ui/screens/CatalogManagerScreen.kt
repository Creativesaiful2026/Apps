package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppCatalogEntry
import com.example.model.AppStrings

@Composable
fun CatalogManagerScreen(
  apps: List<AppCatalogEntry>,
  categories: List<String>,
  strings: AppStrings,
  isBengali: Boolean,
  hasOverride: Boolean,
  onSaveApp: (AppCatalogEntry, String?) -> Unit,
  onDeleteApp: (String) -> Unit,
  onResetDefaults: () -> Unit,
  onExportJson: () -> String,
  onPreviewApp: (String) -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboard = LocalClipboardManager.current
  var editingApp by remember { mutableStateOf<AppCatalogEntry?>(null) }
  var editingOriginalId by remember { mutableStateOf<String?>(null) }
  var isCreating by remember { mutableStateOf(false) }

  val publishedCount = apps.count { it.status == "published" }
  val hiddenCount = apps.count { it.status != "published" }
  val featuredCount = apps.count { it.featured }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          isCreating = true
          editingOriginalId = null
          editingApp =
            AppCatalogEntry(
              id = "",
              name = "",
              shortDescription = "",
              description = "",
              category = categories.firstOrNull() ?: "Utilities",
              version = "1.0.0",
              packageName = "com.example.mynewapp",
              minimumAndroid = "Android 10 (API 29)",
              fileSize = "",
              releaseDate = "2026-12-11",
              updatedDate = "2026-12-11",
              downloadUrl = "",
              sha256 = "",
              featured = false,
              isSample = false,
              status = "published",
            )
        },
        modifier = Modifier.testTag("add_app_fab"),
      ) {
        Icon(Icons.Default.Add, contentDescription = strings.addAppTitle)
      }
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          StatTile(
            value = publishedCount.toString(),
            label = strings.statPublished,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f),
          )
          StatTile(
            value = featuredCount.toString(),
            label = strings.statFeatured,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f),
          )
          StatTile(
            value = hiddenCount.toString(),
            label = strings.statDraft,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
          )
        }
      }

      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = strings.catalogHeaderTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = strings.catalogHeaderDesc,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = {
                  clipboard.setText(AnnotatedString(onExportJson()))
                  onNotify(strings.copiedAppsJson)
                },
                modifier = Modifier.testTag("copy_apps_json_button"),
              ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(strings.copyAppsJson)
              }
              if (hasOverride) {
                OutlinedButton(
                  onClick = onResetDefaults,
                  modifier = Modifier.testTag("reset_apps_json_button"),
                ) {
                  Icon(Icons.Default.RestartAlt, contentDescription = null)
                  Spacer(Modifier.width(4.dp))
                  Text(strings.resetLabel)
                }
              }
            }
          }
        }
      }

      if (apps.isEmpty()) {
        item {
          Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
            Column(
              modifier = Modifier.padding(24.dp).fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(strings.emptyCatalogTitle, style = MaterialTheme.typography.titleMedium)
              Spacer(Modifier.height(6.dp))
              Text(
                strings.emptyCatalogDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(apps, key = { it.id }) { app ->
          val displayTitle = if (isBengali && app.nameBn.isNotBlank()) app.nameBn else app.name
          val displayShort =
            if (isBengali && app.shortDescriptionBn.isNotBlank()) app.shortDescriptionBn
            else app.shortDescription

          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().testTag("catalog_entry_card_${app.id}"),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${app.category} • v${app.version} • ${app.status.uppercase()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
                Row {
                  if (app.status == "published") {
                    IconButton(
                      onClick = { onPreviewApp(app.id) },
                      modifier = Modifier.testTag("preview_app_${app.id}"),
                    ) {
                      Icon(Icons.Default.Visibility, contentDescription = "Preview details")
                    }
                  }
                  IconButton(
                    onClick = {
                      isCreating = false
                      editingOriginalId = app.id
                      editingApp = app
                    },
                    modifier = Modifier.testTag("edit_app_${app.id}"),
                  ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit ${app.name}")
                  }
                  IconButton(
                    onClick = { onDeleteApp(app.id) },
                    modifier = Modifier.testTag("delete_app_${app.id}"),
                  ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete ${app.name}")
                  }
                }
              }
              Text(
                text = displayShort,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(app.id) })
                if (app.featured) {
                  AssistChip(onClick = {}, label = { Text(strings.statFeatured) })
                }
              }
            }
          }
        }
      }
    }
  }

  editingApp?.let { target ->
    AppEntryEditorDialog(
      initial = target,
      isNew = isCreating,
      categories = categories,
      strings = strings,
      onDismiss = { editingApp = null },
      onConfirm = { updated ->
        onSaveApp(updated, editingOriginalId)
        editingApp = null
      },
    )
  }
}

@Composable
private fun StatTile(
  value: String,
  label: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = containerColor,
    contentColor = contentColor,
    shape = RoundedCornerShape(16.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppEntryEditorDialog(
  initial: AppCatalogEntry,
  isNew: Boolean,
  categories: List<String>,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onConfirm: (AppCatalogEntry) -> Unit,
) {
  var id by remember { mutableStateOf(initial.id) }
  var name by remember { mutableStateOf(initial.name) }
  var nameBn by remember { mutableStateOf(initial.nameBn) }
  var shortDesc by remember { mutableStateOf(initial.shortDescription) }
  var shortDescBn by remember { mutableStateOf(initial.shortDescriptionBn) }
  var fullDesc by remember { mutableStateOf(initial.description) }
  var category by remember { mutableStateOf(initial.category) }
  var version by remember { mutableStateOf(initial.version) }
  var packageName by remember { mutableStateOf(initial.packageName) }
  var minAndroid by remember { mutableStateOf(initial.minimumAndroid) }
  var fileSize by remember { mutableStateOf(initial.fileSize) }
  var downloadUrl by remember { mutableStateOf(initial.downloadUrl) }
  var sha256 by remember { mutableStateOf(initial.sha256) }
  var changelogText by remember { mutableStateOf(initial.changelog.joinToString("\n")) }
  var featured by remember { mutableStateOf(initial.featured) }
  var status by remember { mutableStateOf(initial.status) }
  var categoryMenuExpanded by remember { mutableStateOf(false) }
  var statusMenuExpanded by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (isNew) strings.addAppTitle else strings.editAppTitle) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("App Name (English)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("editor_app_name"),
        )
        OutlinedTextField(
          value = nameBn,
          onValueChange = { nameBn = it },
          label = { Text("App Name (বাংলা - optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = id,
          onValueChange = { id = it },
          label = { Text("Unique ID (slug)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("editor_app_id"),
        )
        ExposedDropdownMenuBox(
          expanded = categoryMenuExpanded,
          onExpandedChange = { categoryMenuExpanded = it },
        ) {
          OutlinedTextField(
            value = category,
            onValueChange = {},
            readOnly = true,
            label = { Text("Category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
          )
          ExposedDropdownMenu(
            expanded = categoryMenuExpanded,
            onDismissRequest = { categoryMenuExpanded = false },
          ) {
            categories.forEach { cat ->
              DropdownMenuItem(
                text = { Text(cat) },
                onClick = {
                  category = cat
                  categoryMenuExpanded = false
                },
              )
            }
          }
        }
        ExposedDropdownMenuBox(
          expanded = statusMenuExpanded,
          onExpandedChange = { statusMenuExpanded = it },
        ) {
          OutlinedTextField(
            value = status,
            onValueChange = {},
            readOnly = true,
            label = { Text("Status") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusMenuExpanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
          )
          ExposedDropdownMenu(
            expanded = statusMenuExpanded,
            onDismissRequest = { statusMenuExpanded = false },
          ) {
            listOf("published", "draft", "archived").forEach { st ->
              DropdownMenuItem(
                text = { Text(st) },
                onClick = {
                  status = st
                  statusMenuExpanded = false
                },
              )
            }
          }
        }
        OutlinedTextField(
          value = version,
          onValueChange = { version = it },
          label = { Text("Version (e.g. 1.0.0)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = packageName,
          onValueChange = { packageName = it },
          label = { Text("Package Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = minAndroid,
          onValueChange = { minAndroid = it },
          label = { Text("Minimum Android") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = fileSize,
          onValueChange = { fileSize = it },
          label = { Text("APK File Size (e.g. 8.4 MB)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = downloadUrl,
          onValueChange = { downloadUrl = it },
          label = { Text("GitHub Release APK URL") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = sha256,
          onValueChange = { sha256 = it },
          label = { Text("SHA-256 Checksum") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = shortDesc,
          onValueChange = { shortDesc = it },
          label = { Text("Short Description (English)") },
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = shortDescBn,
          onValueChange = { shortDescBn = it },
          label = { Text("Short Description (বাংলা - optional)") },
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = fullDesc,
          onValueChange = { fullDesc = it },
          label = { Text("Full Description") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = changelogText,
          onValueChange = { changelogText = it },
          label = { Text("Changelog (one item per line)") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = featured, onCheckedChange = { featured = it })
          Text("Featured")
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onConfirm(
            initial.copy(
              id = id,
              name = name.ifBlank { "Untitled App" },
              nameBn = nameBn,
              shortDescription = shortDesc,
              shortDescriptionBn = shortDescBn,
              description = fullDesc.ifBlank { shortDesc },
              category = category,
              version = version.ifBlank { "1.0.0" },
              packageName = packageName,
              minimumAndroid = minAndroid,
              fileSize = fileSize,
              downloadUrl = downloadUrl,
              sha256 = sha256,
              changelog = changelogText.lines().map { it.trim() }.filter { it.isNotEmpty() },
              featured = featured,
              isSample = false,
              status = status,
            )
          )
        },
        modifier = Modifier.testTag("editor_save_button"),
      ) {
        Text(strings.saveLabel)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelLabel) }
    },
  )
}

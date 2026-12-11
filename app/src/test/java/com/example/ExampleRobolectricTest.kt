package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.WebsiteRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name and bundled static website assets`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("AppDock", appName)

    val repo = WebsiteRepository(context)
    val apps = repo.loadApps()
    assertTrue(apps.any { it.status == "published" })
    assertTrue(apps.any { it.status == "draft" })
    assertTrue(repo.loadCategories().contains("Utilities"))
    assertNotNull(repo.openWebsiteResource("index.html"))
  }
}

package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import java.io.File

/**
 * Robolectric reuses one sandbox classloader per config and can keep the first Application (and
 * its filesDir) between tests in one JVM. Clear local saves and prefs in the current app dir and
 * in any earlier Robolectric temp dirs so every test starts like a fresh install before the
 * activity is launched by the compose rule.
 */
class ClearAppDataRule : TestRule {
    override fun apply(base: Statement, description: Description): Statement = object : Statement() {
        override fun evaluate() {
            clearAppData()
            base.evaluate()
        }
    }

    companion object {
        private val SAVE_FILES = listOf(
            "campaign.sav", "campaign.sav.bak", "campaign.sav.tmp",
            "endless.sav", "endless.sav.bak", "endless.sav.tmp",
            "settings.sav", "settings.sav.bak", "settings.sav.tmp",
        )

        fun clearAppData() {
            val app = ApplicationProvider.getApplicationContext<Application>()
            app.filesDir.deleteRecursively()
            app.getSharedPreferences("rift_runner_prefs", Context.MODE_PRIVATE).edit().clear().commit()
            val tmp = File(System.getProperty("java.io.tmpdir") ?: "/tmp")
            tmp.listFiles()?.forEach { dir ->
                if (dir.isDirectory && dir.name.startsWith("robolectric-")) {
                    dir.listFiles()?.forEach { pkg ->
                        val files = File(pkg, "files")
                        SAVE_FILES.forEach { File(files, it).delete() }
                        File(pkg, "shared_prefs/rift_runner_prefs.xml").delete()
                    }
                }
            }
        }
    }
}

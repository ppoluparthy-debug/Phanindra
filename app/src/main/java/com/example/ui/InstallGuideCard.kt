package com.example.ui

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

private const val INSTALL_GUIDE_FILENAME = "README.md"

private val INSTALL_GUIDE_MARKDOWN = """
# Motion Graphics — Vehicle Engineering Learning Studio

**Motion Graphics** is an Android learning studio built with Kotlin, Jetpack Compose, Material 3, and Firebase cloud sync for exploring vehicle systems, guided repair workflows, part design concepts, learning modules, and student engineering projects.

> **Educational prototype:** This app does not replace supervised workshop training, manufacturer service manuals, CAD/CAE tools, or safety procedures.

---

## App Overview

- **App Name:** Motion Graphics
- **Package / Application ID:** `com.aistudio.crumbandcup.kvtrmx`
- **Minimum Android Version:** Android 7.0 (`minSdk = 24`)
- **Target SDK:** `37`
- **Version:** `1.0`
- **Tech Stack:** Kotlin, Jetpack Compose, Material 3, Firebase Auth (Google Sign-In), Cloud Firestore

### Workspace Tabs
- **Home** — Overview studio dashboard and quick navigation.
- **Vehicle Lab** — Explore Motorcycle, Car, Aeroplane, Electric vehicle, and Other vehicle systems and components.
- **Repair** — Step-by-step inspection and repair checklist that can be copied into project notes.
- **Design** — Draft and save vehicle part design concepts with notes.
- **Learn** — Core engineering lessons with synced progress tracking.
- **Projects** — Manage, open, edit, share, and delete cloud-synced student projects.
- **Plans** — Workspace plan, cloud sync status, and installation document export.

---

## Option 1: Install Directly on Your Android Phone (APK)

1. Open this project in **Google AI Studio**.
2. Open the **Settings** menu and generate/download the **APK** file.
3. Transfer or download the `.apk` file onto your Android phone (Android 7.0 or newer).
4. Tap the `.apk` file to install it (allow **Install unknown apps** if prompted).
5. Launch **Motion Graphics** and sign in with Google to sync your projects.

---

## Option 2: Install from GitHub Using Android Studio

### Requirements
- Android Studio (latest stable version)
- Android phone with USB debugging enabled (or an Android Emulator)
- Git installed on your computer

### Steps
1. Clone the repository from GitHub:
   ```bash
   git clone https://github.com/<your-username>/<your-repo-name>.git
   cd <your-repo-name>
   ```
2. Open the cloned folder in **Android Studio** and wait for Gradle to sync.
3. Ensure `app/google-services.json` is configured. If using your own Firebase project, enable **Google Sign-In** in Firebase Auth, enable **Cloud Firestore**, add your SHA-1 fingerprint, and deploy `firestore.rules`.
4. Connect your Android phone (or start an emulator) and press **Run**.

---

## Option 3: Build an APK from the Command Line

```bash
./gradlew assembleDebug
```

Find the generated APK at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Copy `app-debug.apk` to your Android phone and tap it to install.

> **Security note:** Never commit `.env` files, private API keys, or release keystores (`.jks`) to a public GitHub repository.
""".trimIndent()

@Composable
fun InstallGuideCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var showPreview by remember { mutableStateOf(false) }

    val savedMessage = stringResource(R.string.install_guide_saved)
    val failedMessage = stringResource(R.string.install_guide_save_failed)

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(INSTALL_GUIDE_MARKDOWN.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("Output stream unavailable")
        }.onSuccess {
            Toast.makeText(context, savedMessage, Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(context, failedMessage, Toast.LENGTH_SHORT).show()
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.install_guide_title),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Text(
                text = stringResource(R.string.install_guide_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = { createDocLauncher.launch(INSTALL_GUIDE_FILENAME) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("install_guide_save_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.FileDownload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_save_guide_file))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showPreview = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("install_guide_preview_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_preview_guide),
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Motion Graphics — GitHub Install Guide (README.md)")
                            putExtra(Intent.EXTRA_TEXT, INSTALL_GUIDE_MARKDOWN)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share install guide"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("install_guide_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_share_guide),
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showPreview) {
        AlertDialog(
            onDismissRequest = { showPreview = false },
            title = { Text(INSTALL_GUIDE_FILENAME) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = INSTALL_GUIDE_MARKDOWN,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPreview = false
                        createDocLauncher.launch(INSTALL_GUIDE_FILENAME)
                    }
                ) {
                    Text(stringResource(R.string.action_save_guide_file))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPreview = false }) {
                    Text(stringResource(R.string.action_close))
                }
            }
        )
    }
}

package com.daycue.app.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.daycue.app.ui.HabitViewModel
import android.widget.Toast

@Composable
fun HomeMenu(
    vm: HabitViewModel, sort: String, onSort: (String) -> Unit,
    hideDone: Boolean, onHide: (Boolean) -> Unit, archived: Boolean, onArchived: (Boolean) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    var about by remember { mutableStateOf(false) }
    val context = LocalContext.current
    fun toast(s: String) = Toast.makeText(context, s, Toast.LENGTH_SHORT).show()
    fun write(uri: android.net.Uri?, text: String) {
        if (uri != null) runCatching { context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(text.toByteArray()) } }
            .onSuccess { toast("Exported") }.onFailure { toast("Export failed") }
    }
    val backup = rememberLauncherForActivityResult(CreateDocument("application/json")) { write(it, vm.backup()) }
    val csv = rememberLauncherForActivityResult(CreateDocument("text/csv")) { write(it, vm.csv()) }
    val restore = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) {
            val ok = runCatching { context.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() } }
                .map { vm.restore(it) }.getOrDefault(false)
            toast(if (ok) "Backup restored" else "Not a DayCue backup")
        }
    }
    @Composable
    fun item(label: String, on: Boolean = false, click: () -> Unit) =
        DropdownMenuItem({ Text(if (on) "✓ $label" else label) }, { click(); open = false })

    IconButton({ open = true }) { Icon(Icons.Default.MoreVert, "Menu") }
    DropdownMenu(open, { open = false }) {
        listOf("Manual", "Name", "Colour", "Score", "Status").forEach { s -> item("Sort: $s", sort == s) { onSort(s) } }
        HorizontalDivider()
        item("Hide done today", hideDone) { onHide(!hideDone) }
        item("Show archived", archived) { onArchived(!archived) }
        item("Light theme", vm.light) { vm.set("light", !vm.light) }
        item("Skip days", vm.skipDays) { vm.set("skip", !vm.skipDays) }
        item("Reverse day order", vm.reverse) { vm.set("reverse", !vm.reverse) }
        HorizontalDivider()
        item("Export backup") { backup.launch("daycue-backup.json") }
        item("Export CSV") { csv.launch("daycue.csv") }
        item("Import backup (replaces all)") { restore.launch(arrayOf("*/*")) }
        item("About") { about = true }
    }
    if (about) AlertDialog({ about = false }, { TextButton({ about = false }) { Text("Close") } },
        title = { Text("DayCue 0.0.1") }, text = { Text("Tap a day to check in. Press and hold to add a note.") })
}

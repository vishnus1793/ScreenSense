package com.screensense.data.export

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import com.screensense.export.ExportFormat
import com.screensense.export.FileNames
import java.io.File

/** Open / share / save helpers. Uses FileProvider and the Storage Access Framework: no storage permissions. */
object ExportFiles {
    fun uri(ctx: Context, f: File): Uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", f)

    fun open(ctx: Context, f: File, format: ExportFormat): Boolean = try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri(ctx, f), format.mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
        true
    } catch (e: ActivityNotFoundException) { false }

    fun share(ctx: Context, files: List<Pair<File, ExportFormat>>) {
        if (files.isEmpty()) return
        val uris = ArrayList(files.map { uri(ctx, it.first) })
        val i = if (uris.size == 1) Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris[0]).setType(files[0].second.mime)
        else Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris).setType("*/*")
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        ctx.startActivity(Intent.createChooser(i, "Share ScreenSense export"))
    }

    /** Copy into a document the user just created via ACTION_CREATE_DOCUMENT (the system never overwrites silently). */
    fun copyToUri(ctx: Context, f: File, target: Uri) {
        ctx.contentResolver.openOutputStream(target, "w")?.use { out -> f.inputStream().use { it.copyTo(out) } } ?: error("Could not open destination")
    }

    /** Copy into a folder chosen with ACTION_OPEN_DOCUMENT_TREE. Existing files are never overwritten: a free name is picked. */
    fun copyToTree(ctx: Context, tree: Uri, files: List<Pair<File, ExportFormat>>): Int {
        val dir = DocumentFile.fromTreeUri(ctx, tree)?.takeIf { it.canWrite() } ?: error("Folder is not writable")
        var n = 0
        for ((f, fmt) in files) {
            val name = FileNames.unique(f.name) { dir.findFile(it) != null }
            val doc = dir.createFile(fmt.mime, name) ?: continue
            ctx.contentResolver.openOutputStream(doc.uri, "w")?.use { out -> f.inputStream().use { it.copyTo(out) } }
            n++
        }
        return n
    }
}

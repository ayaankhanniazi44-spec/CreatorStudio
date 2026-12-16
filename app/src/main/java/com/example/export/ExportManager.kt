package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.local.ApiKeyProfileEntity
import com.example.data.local.GeneratedContentEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

enum class ExportFormat(val label: String, val ext: String, val mimeType: String) {
    TXT("TXT", "txt", "text/plain"),
    MARKDOWN("Markdown", "md", "text/markdown"),
    PDF("PDF", "pdf", "application/pdf"),
    DOC("DOC", "doc", "application/msword")
}

object ExportManager {
    fun shareTextExport(
        context: Context,
        title: String,
        content: String,
        metadataLine: String,
        format: ExportFormat
    ): Result<String> {
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = title.lowercase(Locale.US)
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "creatorstudio_export" }
                .take(40)
            val file = File(exportDir, "${safeName}_${System.currentTimeMillis()}.${format.ext}")

            when (format) {
                ExportFormat.TXT -> {
                    file.writeText("$title\n$metadataLine\n${"=".repeat(42)}\n\n$content")
                }
                ExportFormat.MARKDOWN -> {
                    file.writeText("# $title\n\n> $metadataLine\n\n---\n\n$content\n")
                }
                ExportFormat.DOC -> {
                    val escapedTitle = escapeHtml(title)
                    val escapedMeta = escapeHtml(metadataLine)
                    val escapedBody = escapeHtml(content).replace("\n", "<br/>")
                    val html = """
                        <!DOCTYPE html>
                        <html>
                        <head><meta charset="utf-8"><title>$escapedTitle</title></head>
                        <body style="font-family: sans-serif; line-height: 1.5; padding: 24px;">
                            <h1>$escapedTitle</h1>
                            <p style="color: #555;"><em>$escapedMeta</em></p>
                            <hr/>
                            <div>$escapedBody</div>
                        </body>
                        </html>
                    """.trimIndent()
                    file.writeText(html)
                }
                ExportFormat.PDF -> {
                    writePdfDocument(file, title, metadataLine, content)
                }
            }

            launchShareSheet(context, file, format.mimeType, "Export $title (${format.label})")
            "Ready to save or share ${file.name}"
        }
    }

    fun shareImageFile(context: Context, imagePath: String, title: String): Result<String> {
        return runCatching {
            val file = File(imagePath)
            require(file.exists()) { "Image file not found on device." }
            launchShareSheet(context, file, "image/png", "Export $title")
            "Ready to save or share image"
        }
    }

    fun exportSafeBackupJson(
        context: Context,
        keys: List<ApiKeyProfileEntity>,
        library: List<GeneratedContentEntity>
    ): Result<String> {
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(exportDir, "creatorstudio_safe_backup_$stamp.json")

            val keyArray = JSONArray()
            keys.forEach { k ->
                keyArray.put(
                    JSONObject().apply {
                        put("label", k.label)
                        put("providerId", k.providerId)
                        put("maskedKey", k.maskedKey)
                        put("baseUrl", k.baseUrl)
                        put("selectedModel", k.selectedModel)
                        put("isActive", k.isActive)
                        put("note", "Secret API key omitted for security")
                    }
                )
            }

            val libArray = JSONArray()
            library.forEach { item ->
                libArray.put(
                    JSONObject().apply {
                        put("title", item.title)
                        put("toolId", item.toolId)
                        put("toolName", item.toolName)
                        put("category", item.category)
                        put("promptSummary", item.promptSummary)
                        put("outputText", item.outputText)
                        put("language", item.language)
                        put("platform", item.platform)
                        put("providerLabel", item.providerLabel)
                        put("modelUsed", item.modelUsed)
                        put("isFavorite", item.isFavorite)
                        put("isSavedProject", item.isSavedProject)
                        put("createdAt", item.createdAt)
                    }
                )
            }

            val root = JSONObject().apply {
                put("app", "CreatorStudio AI")
                put("exportedAt", System.currentTimeMillis())
                put("providerProfiles", keyArray)
                put("savedLibrary", libArray)
            }
            file.writeText(root.toString(2))
            launchShareSheet(context, file, "application/json", "CreatorStudio Safe Backup")
            "Backup exported (API secrets safely redacted)"
        }
    }

    private fun launchShareSheet(
        context: Context,
        file: File,
        mimeType: String,
        chooserTitle: String
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun writePdfDocument(
        file: File,
        title: String,
        metadataLine: String,
        content: String
    ) {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 44
        val contentWidth = pageWidth - margin * 2

        val pdf = PdfDocument()
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 18f
            isFakeBoldText = true
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 10f
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 11.5f
        }

        val fullLayout = StaticLayout.Builder.obtain(
            content,
            0,
            content.length,
            bodyPaint,
            contentWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(4f, 1.15f)
            .build()

        var lineIdx = 0
        var pageNum = 1
        while (lineIdx < fullLayout.lineCount || pageNum == 1) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas
            var y = margin.toFloat()

            if (pageNum == 1) {
                canvas.drawText(title.take(60), margin.toFloat(), y + 16f, titlePaint)
                y += 28f
                canvas.drawText(metadataLine.take(85), margin.toFloat(), y + 10f, metaPaint)
                y += 26f
            }

            while (lineIdx < fullLayout.lineCount) {
                val lineHeight = (fullLayout.getLineBottom(lineIdx) - fullLayout.getLineTop(lineIdx)).toFloat()
                if (y + lineHeight > pageHeight - margin) break
                val start = fullLayout.getLineStart(lineIdx)
                val end = fullLayout.getLineEnd(lineIdx)
                val lineText = content.substring(start, end).trimEnd('\n')
                canvas.drawText(lineText, margin.toFloat(), y - fullLayout.getLineAscent(lineIdx), bodyPaint)
                y += lineHeight
                lineIdx++
            }

            pdf.finishPage(page)
            pageNum++
            if (lineIdx >= fullLayout.lineCount) break
        }

        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}

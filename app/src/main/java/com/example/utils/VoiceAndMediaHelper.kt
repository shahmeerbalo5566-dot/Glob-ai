package com.example.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.OpenableColumns
import android.speech.tts.TextToSpeech
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.AppLanguage
import com.example.data.ChatMessageEntity
import com.example.data.UserSettings
import com.example.data.VoiceGender
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PreparedAttachment(
    val uri: String,
    val name: String,
    val mimeType: String,
    val bitmap: Bitmap? = null,
    val bytes: ByteArray? = null,
    val textSnippet: String? = null
)

object AttachmentHelper {
    private const val MAX_INLINE_BYTES = 14 * 1024 * 1024 // Keep safely under 20MB Gemini inline limit

    fun readAttachment(context: Context, uri: Uri): PreparedAttachment? {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri) ?: "application/octet-stream"
        val displayName = queryDisplayName(context, uri) ?: "attachment"

        return runCatching {
            if (mimeType.startsWith("image/")) {
                val decoded = resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
                val scaled = decoded?.let { scaleBitmap(it, 1280) }
                PreparedAttachment(
                    uri = uri.toString(),
                    name = displayName,
                    mimeType = mimeType,
                    bitmap = scaled
                )
            } else {
                val rawBytes = resolver.openInputStream(uri)?.use { stream ->
                    val buffer = ByteArrayOutputStream()
                    val chunk = ByteArray(16 * 1024)
                    var total = 0
                    while (true) {
                        val read = stream.read(chunk)
                        if (read <= 0) break
                        if (total + read > MAX_INLINE_BYTES) {
                            throw IllegalStateException("File exceeds 14MB inline processing limit.")
                        }
                        buffer.write(chunk, 0, read)
                        total += read
                    }
                    buffer.toByteArray()
                } ?: ByteArray(0)

                val textSnippet = if (
                    mimeType.startsWith("text/") ||
                    displayName.endsWith(".txt", true) ||
                    displayName.endsWith(".md", true) ||
                    displayName.endsWith(".json", true) ||
                    displayName.endsWith(".csv", true) ||
                    displayName.endsWith(".kt", true) ||
                    displayName.endsWith(".py", true) ||
                    displayName.endsWith(".js", true)
                ) {
                    rawBytes.decodeToString().take(24_000)
                } else null

                PreparedAttachment(
                    uri = uri.toString(),
                    name = displayName,
                    mimeType = mimeType,
                    bytes = rawBytes,
                    textSnippet = textSnippet
                )
            }
        }.getOrNull()
    }

    fun copyAvatarToInternalStorage(context: Context, uri: Uri): String? {
        return runCatching {
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: return null
            val scaled = scaleBitmap(bitmap, 512)
            val file = File(context.filesDir, "profile_avatar.jpg")
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            file.absolutePath
        }.getOrNull()
    }

    fun saveGeneratedBitmap(context: Context, bitmap: Bitmap): String? {
        return runCatching {
            val dir = File(context.filesDir, "generated_images").apply { mkdirs() }
            val file = File(dir, "glob_img_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            file.absolutePath
        }.getOrNull()
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull()
    }

    private fun scaleBitmap(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / maxOf(w, h).toFloat()
        return Bitmap.createScaledBitmap(
            bitmap,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
    }
}

object FeedbackHelper {
    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun notifyCompletionFeedback(context: Context, settings: UserSettings) {
        if (!settings.notificationsEnabled) return
        if (settings.notificationSound) {
            runCatching {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val ringtone = RingtoneManager.getRingtone(context, uri)
                ringtone?.play()
            }
        }
        if (settings.notificationVibration) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                    vm.defaultVibrator.vibrate(
                        VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(
                            VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE)
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(45)
                    }
                }
            }
        }
    }
}

object ExportHelper {
    fun exportChatAsTextAndShare(
        context: Context,
        title: String,
        messages: List<ChatMessageEntity>
    ) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "GlobAI_Chat_${System.currentTimeMillis()}.txt")
        val sb = StringBuilder()
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        sb.appendLine("GLOB AI CONVERSATION EXPORT")
        sb.appendLine("Title: $title")
        sb.appendLine("Exported: ${sdf.format(Date())}")
        sb.appendLine("----------------------------------------")
        sb.appendLine()
        for (msg in messages) {
            val speaker = if (msg.role == "user") "YOU" else "GLOB AI"
            sb.appendLine("[$speaker] (${sdf.format(Date(msg.timestamp))})")
            if (!msg.attachmentName.isNullOrBlank()) {
                sb.appendLine("Attachment: ${msg.attachmentName}")
            }
            sb.appendLine(msg.content)
            sb.appendLine()
        }
        file.writeText(sb.toString())
        shareFile(context, file, "text/plain", "Export Chat as Text")
    }

    fun exportChatAsPdfAndShare(
        context: Context,
        title: String,
        messages: List<ChatMessageEntity>
    ) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "GlobAI_Chat_${System.currentTimeMillis()}.pdf")

        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val contentWidth = (pageWidth - margin * 2).toInt()

        val document = PdfDocument()
        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas: Canvas = page.canvas

        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.BLACK
        }
        val rolePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.rgb(109, 40, 217)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 11f
            color = android.graphics.Color.DKGRAY
        }

        var y = margin
        canvas.drawText("Glob AI - $title", margin, y + 16f, headerPaint)
        y += 38f

        fun newPage() {
            document.finishPage(page)
            pageNum++
            page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            canvas = page.canvas
            y = margin
        }

        for (msg in messages) {
            val speaker = if (msg.role == "user") "You" else "Glob AI"
            val text = msg.content.ifBlank { "[Media]" }
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1.15f)
                .build()

            if (y + 24f + layout.height > pageHeight - margin) {
                newPage()
            }
            canvas.drawText(speaker, margin, y + 12f, rolePaint)
            y += 18f

            canvas.save()
            canvas.translate(margin, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 16f
        }

        document.finishPage(page)
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()

        shareFile(context, file, "application/pdf", "Export Chat as PDF")
    }

    fun shareImageFile(context: Context, path: String, title: String) {
        val file = File(path)
        if (!file.exists()) return
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    private fun shareFile(context: Context, file: File, mime: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}

class GlobTtsController(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = status == TextToSpeech.SUCCESS
        }
    }

    fun speak(
        text: String,
        language: AppLanguage,
        gender: VoiceGender,
        speed: Float,
        onDone: (() -> Unit)? = null
    ) {
        val engine = tts ?: return
        if (!isReady) return
        val clean = text.replace(Regex("```[\\s\\S]*?```"), "Code block omitted.")
            .replace("*", "")
            .replace("#", "")
            .trim()
        if (clean.isEmpty()) return

        val locale = Locale.forLanguageTag(language.localeTag)
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.US)
        }
        engine.setPitch(gender.pitch)
        engine.setSpeechRate(speed.coerceIn(0.6f, 1.8f))

        if (onDone != null) {
            engine.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    onDone()
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    onDone()
                }
            })
        }
        engine.speak(clean.take(3500), TextToSpeech.QUEUE_FLUSH, null, "glob_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}

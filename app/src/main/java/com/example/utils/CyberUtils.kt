package com.example.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Base64
import android.util.Log
import android.util.LruCache
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.MainActivity
import com.example.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.firebase.Timestamp
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class PickedFilePayload(
    val fileName: String,
    val mimeType: String,
    val base64: String,
    val sizeKb: Int
)

object CyberUtils {

    private const val CHANNEL_LIVE_ID = "cyber_mind_live_alerts"
    const val EXTRA_JOIN_LIVE_CALL = "extra_join_live_call"
    const val DEFAULT_UPI_ID = "ravindershrma1@nyes"
    const val DEFAULT_WHATSAPP_NUMBER = "917505615539"

    // Bounded in-memory Bitmap cache (capped safely to <= 16 MB or 1/8th heap)
    private val bitmapCache: LruCache<String, Bitmap> by lazy {
        val maxKb = ((Runtime.getRuntime().maxMemory() / 1024L) / 8L).toInt().coerceIn(4 * 1024, 16 * 1024)
        object : LruCache<String, Bitmap>(maxKb) {
            override fun sizeOf(key: String, value: Bitmap): Int {
                return (value.byteCount / 1024).coerceAtLeast(1)
            }
        }
    }

    private fun base64CacheKey(base64: String): String {
        val len = base64.length
        return "${len}_${base64.hashCode()}_${base64.take(20)}_${base64.takeLast(12)}"
    }

    fun getCachedBase64Bitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return bitmapCache.get(base64CacheKey(base64))
    }

    fun generateRollNumber(uid: String): String {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val num = (abs(uid.hashCode()) % 9000) + 1000
        return "CM-$year-$num"
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun buildUpiPaymentUri(
        upiId: String,
        payeeName: String,
        amountInr: Int,
        courseTitle: String
    ): String {
        val cleanUpi = upiId.trim().ifBlank { DEFAULT_UPI_ID }
        val encName = URLEncoder.encode(payeeName.trim().ifBlank { "Ravinder Shrma" }, "UTF-8")
        val encNote = URLEncoder.encode("Cyber Mind - $courseTitle", "UTF-8")
        return "upi://pay?pa=$cleanUpi&pn=$encName&am=$amountInr&cu=INR&tn=$encNote"
    }

    fun generateUpiQrBitmap(
        upiId: String,
        payeeName: String,
        amountInr: Int,
        courseTitle: String,
        sizePx: Int = 520
    ): Bitmap? {
        return try {
            val uri = buildUpiPaymentUri(upiId, payeeName, amountInr, courseTitle)
            val hints = mapOf(EncodeHintType.MARGIN to 1)
            val matrix = QRCodeWriter().encode(uri, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bitmap.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: Exception) {
            Log.e("CyberUtils", "QR generation failed", e)
            null
        }
    }

    suspend fun generateUpiQrBitmapAsync(
        upiId: String,
        payeeName: String,
        amountInr: Int,
        courseTitle: String,
        sizePx: Int = 520
    ): Bitmap? = withContext(Dispatchers.Default) {
        generateUpiQrBitmap(upiId, payeeName, amountInr, courseTitle, sizePx)
    }

    fun openUpiAppIntent(
        context: Context,
        upiId: String,
        payeeName: String,
        amountInr: Int,
        courseTitle: String
    ): Boolean {
        return try {
            val uri = Uri.parse(buildUpiPaymentUri(upiId, payeeName, amountInr, courseTitle))
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e("CyberUtils", "No UPI app available", e)
            false
        }
    }

    fun compressAvatarToBase64(context: Context, uri: Uri): String? {
        return try {
            val stream = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(stream)
            stream.close()
            if (original == null) return null

            val side = minOf(original.width, original.height)
            val xOffset = (original.width - side) / 2
            val yOffset = (original.height - side) / 2
            val cropped = Bitmap.createBitmap(original, xOffset, yOffset, side, side)
            val scaled = Bitmap.createScaledBitmap(cropped, 200, 200, true)

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 72, out)
            val bytes = out.toByteArray()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            Log.e("CyberUtils", "Failed to compress avatar", e)
            null
        }
    }

    fun compressFeedImageToBase64(context: Context, uri: Uri): String? {
        return try {
            val stream = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(stream)
            stream.close()
            if (original == null) return null

            val maxDim = 720
            val scale = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
            val targetW = (original.width * scale).toInt().coerceAtLeast(1)
            val targetH = (original.height * scale).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(original, targetW, targetH, true)

            var quality = 70
            var bytes: ByteArray
            do {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                bytes = out.toByteArray()
                quality -= 10
            } while (bytes.size > 290_000 && quality >= 30)

            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            Log.e("CyberUtils", "Failed to compress feed image", e)
            null
        }
    }

    fun readDocumentUriToBase64(
        context: Context,
        uri: Uri,
        maxRawBytes: Int = 330_000
    ): Result<PickedFilePayload> {
        return try {
            var fileName = "document.pdf"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) {
                    fileName = cursor.getString(nameIndex) ?: fileName
                }
            }
            val mimeType = context.contentResolver.getType(uri) ?: "application/pdf"
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return Result.failure(IllegalStateException("Unable to read selected file."))
            if (bytes.isEmpty()) {
                return Result.failure(IllegalArgumentException("Selected file is empty."))
            }
            if (bytes.size > maxRawBytes) {
                return Result.failure(
                    IllegalArgumentException("File exceeds ${maxRawBytes / 1024} KB cloud sync limit. Please choose a smaller or compressed PDF/file.")
                )
            }
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            Result.success(
                PickedFilePayload(
                    fileName = fileName.take(140),
                    mimeType = mimeType.take(80),
                    base64 = base64,
                    sizeKb = (bytes.size / 1024).coerceAtLeast(1)
                )
            )
        } catch (e: Exception) {
            Log.e("CyberUtils", "Failed reading document URI", e)
            Result.failure(e)
        }
    }

    fun openBase64File(
        context: Context,
        fileName: String,
        mimeType: String,
        base64: String
    ): Result<Unit> {
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "cyber_doc.pdf" }
            val dir = File(context.cacheDir, "documents").apply { mkdirs() }
            val file = File(dir, safeName)
            FileOutputStream(file).use { it.write(bytes) }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType.ifBlank { "application/pdf" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(viewIntent)
            } catch (_: Exception) {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = mimeType.ifBlank { "*/*" }
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(share, "Open or Share $safeName").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("CyberUtils", "Failed to open base64 file", e)
            Result.failure(e)
        }
    }

    fun decodeBase64Avatar(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        val key = base64CacheKey(base64)
        bitmapCache.get(key)?.let { return it }
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (bmp != null) {
                bitmapCache.put(key, bmp)
            }
            bmp
        } catch (_: Exception) {
            null
        }
    }

    suspend fun decodeBase64BitmapAsync(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        getCachedBase64Bitmap(base64)?.let { return it }
        return withContext(Dispatchers.Default) {
            decodeBase64Avatar(base64)
        }
    }

    suspend fun compressAvatarToBase64Async(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) { compressAvatarToBase64(context, uri) }

    suspend fun compressFeedImageToBase64Async(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) { compressFeedImageToBase64(context, uri) }

    suspend fun readDocumentUriToBase64Async(
        context: Context,
        uri: Uri,
        maxRawBytes: Int = 330_000
    ): Result<PickedFilePayload> = withContext(Dispatchers.IO) {
        readDocumentUriToBase64(context, uri, maxRawBytes)
    }

    suspend fun encodeFileToBase64Async(
        file: File,
        maxRawBytes: Int = 330_000
    ): Result<String> = withContext(Dispatchers.IO) {
        encodeFileToBase64(file, maxRawBytes)
    }

    fun encodeFileToBase64(file: File, maxRawBytes: Int = 330_000): Result<String> {
        return try {
            val bytes = file.readBytes()
            if (bytes.size > maxRawBytes) {
                Result.failure(IllegalArgumentException("Voice note too long for cloud sync (max ~25s)."))
            } else {
                Result.success(Base64.encodeToString(bytes, Base64.NO_WRAP))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun writeBase64ToVoiceFile(context: Context, id: String, base64: String): File? {
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val dir = File(context.cacheDir, "voice_notes").apply { mkdirs() }
            val file = File(dir, "voice_${id.filter { it.isLetterOrDigit() }.take(24)}.m4a")
            FileOutputStream(file).use { it.write(bytes) }
            file
        } catch (e: Exception) {
            Log.e("CyberUtils", "Failed writing voice file", e)
            null
        }
    }

    fun openWhatsAppPaymentConfirmation(
        context: Context,
        whatsappNumber: String,
        studentName: String,
        rollNumber: String,
        studentPhone: String,
        studentEmail: String,
        courseTitle: String,
        amountInr: Int,
        utrNumber: String,
        upiId: String
    ) {
        val rawDigits = whatsappNumber.filter { it.isDigit() }
        val cleanPhone = if (rawDigits.isBlank() || rawDigits == "919258294556" || rawDigits == "9258294556") {
            DEFAULT_WHATSAPP_NUMBER
        } else {
            rawDigits
        }
        val message = """
            *CYBER MIND — VIP COURSE PAYMENT RECEIVED*
            Student Name: $studentName
            Roll Number: ${rollNumber.ifBlank { "N/A" }}
            Phone: ${studentPhone.ifBlank { "N/A" }}
            Email: ${studentEmail.ifBlank { "N/A" }}
            Course: $courseTitle
            Amount Paid: Rs. $amountInr
            Paid To UPI: ${upiId.ifBlank { DEFAULT_UPI_ID }}
            12-Digit UTR / Transaction ID: $utrNumber
            Status: Automated Confirmation Ready — Please verify & unlock course access.
        """.trimIndent()
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = Uri.parse("https://wa.me/$cleanPhone?text=$encoded")
        openExternalUrl(context, uri.toString())
    }

    fun openExternalUrl(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("CyberUtils", "Unable to open URL: $url", e)
        }
    }

    fun openAppSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("CyberUtils", "Unable to open App Settings", e)
        }
    }

    fun openSupportWhatsApp(context: Context, whatsappNumber: String = DEFAULT_WHATSAPP_NUMBER, studentName: String = "") {
        val rawDigits = whatsappNumber.filter { it.isDigit() }
        val cleanPhone = if (rawDigits.isBlank() || rawDigits == "919258294556" || rawDigits == "9258294556") {
            DEFAULT_WHATSAPP_NUMBER
        } else rawDigits
        val msg = "Hello Ravinder Sir, I need support regarding Cyber Mind Academy.${if (studentName.isNotBlank()) " Student: $studentName" else ""}"
        val encoded = URLEncoder.encode(msg, "UTF-8")
        openExternalUrl(context, "https://wa.me/$cleanPhone?text=$encoded")
    }

    fun calculateCacheSizeKb(context: Context): Long {
        fun dirSize(file: File?): Long {
            if (file == null || !file.exists()) return 0L
            if (file.isFile) return file.length()
            return file.listFiles()?.sumOf { dirSize(it) } ?: 0L
        }
        return (dirSize(context.cacheDir) / 1024L).coerceAtLeast(0L)
    }

    fun clearTempCache(context: Context): Long {
        bitmapCache.evictAll()
        val before = calculateCacheSizeKb(context)
        listOf("certificates", "documents", "voice_notes", "ai_notes", "shared_apk").forEach { sub ->
            runCatching { File(context.cacheDir, sub).deleteRecursively() }
        }
        return (before - calculateCacheSizeKb(context)).coerceAtLeast(0L)
    }

    fun exportAiStudyNotesPdf(
        context: Context,
        title: String,
        modelLabel: String,
        prompt: String,
        answer: String
    ): Result<Unit> {
        return try {
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Portrait
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            canvas.drawColor(Color.parseColor("#05070B"))
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#00F0FF")
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            canvas.drawRoundRect(RectF(20f, 20f, 575f, 822f), 12f, 12f, borderPaint)

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#00F0FF")
                textSize = 18f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#00E676")
                textSize = 11f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E6F1FF")
                textSize = 11.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }

            canvas.drawText("CYBER MIND — AI STUDY NOTES", 40f, 58f, headerPaint)
            canvas.drawText("Engine: $modelLabel • ${SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())}", 40f, 78f, metaPaint)
            canvas.drawText("Topic: ${title.take(65)}", 40f, 98f, metaPaint)

            var y = 128f
            val combined = "QUESTION:\n$prompt\n\nAI SOLUTION:\n$answer"
            val maxCharsPerLine = 74
            combined.lines().forEach { rawLine ->
                var remaining = rawLine
                if (remaining.isEmpty()) {
                    y += 12f
                }
                while (remaining.isNotEmpty() && y < 795f) {
                    val chunk = remaining.take(maxCharsPerLine)
                    canvas.drawText(chunk, 40f, y, bodyPaint)
                    y += 16f
                    remaining = remaining.drop(maxCharsPerLine)
                }
            }

            pdf.finishPage(page)
            val dir = File(context.cacheDir, "ai_notes").apply { mkdirs() }
            val outFile = File(dir, "CyberMind_AI_Notes_${System.currentTimeMillis()}.pdf")
            FileOutputStream(outFile).use { pdf.writeTo(it) }
            pdf.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Cyber Mind AI Study Notes")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(share, "Save or Share AI Notes PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("CyberUtils", "AI PDF export failed", e)
            Result.failure(e)
        }
    }

    fun generateAndShareCertificatePdf(
        context: Context,
        studentName: String,
        rollNumber: String,
        courseTitle: String,
        certificateId: String
    ): Result<Unit> {
        return try {
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            canvas.drawColor(Color.parseColor("#05070B"))

            val goldBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FFB300")
                style = Paint.Style.STROKE
                strokeWidth = 6f
            }
            val cyanBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#00E5FF")
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            canvas.drawRoundRect(RectF(28f, 28f, 814f, 567f), 16f, 16f, goldBorder)
            canvas.drawRoundRect(RectF(42f, 42f, 800f, 553f), 12f, 12f, cyanBorder)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#00E5FF")
                textSize = 22f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.2f
            }
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FFB300")
                textSize = 40f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#9FB4CC")
                textSize = 16f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            val studentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 36f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val coursePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#00E676")
                textSize = 26f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CFE1F5")
                textSize = 13.5f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                textAlign = Paint.Align.LEFT
            }

            canvas.drawText("CYBER MIND • Z-PLUS VERIFIED ACADEMY", 421f, 96f, titlePaint)
            canvas.drawText("CERTIFICATE OF COMPLETION", 421f, 152f, headerPaint)
            canvas.drawText("This certifies that", 421f, 206f, subPaint)
            canvas.drawText(studentName.uppercase(Locale.US), 421f, 258f, studentPaint)
            canvas.drawText("Roll No: ${rollNumber.ifBlank { "VERIFIED-STUDENT" }}", 421f, 286f, subPaint)
            canvas.drawText("has successfully completed all modules, hands-on labs & assessment for", 421f, 320f, subPaint)
            canvas.drawText(courseTitle, 421f, 366f, coursePaint)

            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
            canvas.drawText("Verification ID: $certificateId", 74f, 456f, metaPaint)
            canvas.drawText("Issued Date: $dateStr", 74f, 480f, metaPaint)
            canvas.drawText("Academy: Cyber Guard Academy & Pak.Ind RED HACKERS ACADEMY", 74f, 504f, metaPaint)

            val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FFB300")
                textSize = 20f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
                textAlign = Paint.Align.RIGHT
            }
            val sigTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#9FB4CC")
                textSize = 13f
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText("Ravinder Shrma", 764f, 470f, sigPaint)
            canvas.drawText("Founder & Chief Cyber Trainer", 764f, 492f, sigTitlePaint)
            canvas.drawText("CEH v13 • AI Developer", 764f, 510f, sigTitlePaint)

            pdf.finishPage(page)

            val certDir = File(context.cacheDir, "certificates").apply { mkdirs() }
            val outFile = File(certDir, "CyberMind_${certificateId}.pdf")
            FileOutputStream(outFile).use { pdf.writeTo(it) }
            pdf.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Cyber Mind Verified Certificate — $courseTitle")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Save or Share Certificate PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("CyberUtils", "PDF generation failed", e)
            Result.failure(e)
        }
    }

    fun showHighPriorityNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        isLiveClassCall: Boolean = false
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        try {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_LIVE_ID,
                    "Cyber Mind Live & Security Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Incoming Live Class calls and Z-Plus broadcasts"
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 600, 300, 600)
                }
                manager.createNotificationChannel(channel)
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_JOIN_LIVE_CALL, isLiveClassCall)
            }
            val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val pendingIntent = PendingIntent.getActivity(context, notificationId, launchIntent, pendingFlags)

            val builder = NotificationCompat.Builder(context, CHANNEL_LIVE_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            if (isLiveClassCall) {
                builder.setCategory(NotificationCompat.CATEGORY_CALL)
                builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE))
                builder.setVibrate(longArrayOf(0, 600, 300, 600))
            }

            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (e: Exception) {
            Log.e("CyberUtils", "Notification failed", e)
        }
    }

    /**
     * Day-Based Student Leveling: Day 1 = Level 1, Day 6 = Level 6, Day 30 = Level 30.
     */
    fun calculateDayLevel(createdAt: Timestamp?, nowMs: Long = System.currentTimeMillis()): Int {
        val createdMs = createdAt?.toDate()?.time ?: return 1
        val diffMs = (nowMs - createdMs).coerceAtLeast(0L)
        val daysElapsed = (diffMs / 86_400_000L).toInt()
        return (daysElapsed + 1).coerceIn(1, 10000)
    }

    fun hoursUntilNextLevel(createdAt: Timestamp?, nowMs: Long = System.currentTimeMillis()): Int {
        val createdMs = createdAt?.toDate()?.time ?: return 24
        val diffMs = (nowMs - createdMs).coerceAtLeast(0L)
        val remMs = 86_400_000L - (diffMs % 86_400_000L)
        return ((remMs / 3_600_000L).toInt()).coerceIn(1, 24)
    }

    fun dayLevelProgressFraction(createdAt: Timestamp?, nowMs: Long = System.currentTimeMillis()): Float {
        val createdMs = createdAt?.toDate()?.time ?: return 0.1f
        val diffMs = (nowMs - createdMs).coerceAtLeast(0L)
        return ((diffMs % 86_400_000L).toFloat() / 86_400_000f).coerceIn(0.05f, 1f)
    }

    fun levelRankTitle(level: Int): String = when {
        level >= 60 -> "Grandmaster"
        level >= 30 -> "Elite Legend"
        level >= 15 -> "Cyber Vanguard"
        level >= 7 -> "Specialist"
        level >= 4 -> "Explorer"
        else -> "Rising Cadet"
    }

    fun isStudentOnlineLive(
        onlineNow: Boolean,
        lastActiveAt: Timestamp?,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        if (!onlineNow) return false
        val lastMs = lastActiveAt?.toDate()?.time ?: return false
        return (nowMs - lastMs) <= 120_000L
    }

    fun formatLastSeen(lastActiveAt: Timestamp?, nowMs: Long = System.currentTimeMillis()): String {
        val lastMs = lastActiveAt?.toDate()?.time ?: return "Recently"
        val diffSec = ((nowMs - lastMs) / 1000L).coerceAtLeast(0L)
        return when {
            diffSec < 60 -> "Just now"
            diffSec < 3600 -> "${diffSec / 60}m ago"
            diffSec < 86400 -> "${diffSec / 3600}h ago"
            else -> "${diffSec / 86400}d ago"
        }
    }

    fun extractYouTubeVideoId(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return null
        val patterns = listOf(
            Regex("(?:youtube\\.com/watch\\?(?:.*&)?v=)([a-zA-Z0-9_-]{11})"),
            Regex("(?:youtu\\.be/)([a-zA-Z0-9_-]{11})"),
            Regex("(?:youtube\\.com/shorts/)([a-zA-Z0-9_-]{11})"),
            Regex("(?:youtube\\.com/live/)([a-zA-Z0-9_-]{11})"),
            Regex("(?:youtube\\.com/embed/)([a-zA-Z0-9_-]{11})")
        )
        for (pattern in patterns) {
            val match = pattern.find(trimmed)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1]
            }
        }
        return if (Regex("^[a-zA-Z0-9_-]{11}$").matches(trimmed)) trimmed else null
    }

    fun youtubeThumbnailUrl(videoId: String): String =
        "https://img.youtube.com/vi/$videoId/hqdefault.jpg"

    fun youtubeWatchUrl(videoId: String): String =
        "https://www.youtube.com/watch?v=$videoId"

    fun youtubeEmbedUrl(videoId: String): String =
        "https://www.youtube.com/embed/$videoId?autoplay=1&rel=0&modestbranding=1"

    fun buildDefaultUsername(name: String, rollNumber: String): String {
        val cleanName = name.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(18)
            .ifBlank { "student" }
        val suffix = rollNumber.filter { it.isDigit() }.takeLast(4).ifBlank { "2026" }
        return "${cleanName}_$suffix"
    }

    /**
     * Play-Policy-Safe Direct APK Sharing via FileProvider (zero storage/install permissions).
     */
    suspend fun shareInstalledAppApkAsync(context: Context): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val sourceApk = File(context.applicationInfo.sourceDir)
            if (!sourceApk.exists()) {
                return@withContext Result.failure(IllegalStateException("App APK source not accessible on this device."))
            }
            val outDir = File(context.cacheDir, "shared_apk").apply { mkdirs() }
            val outFile = File(outDir, "CyberMind_Academy.apk")
            FileInputStream(sourceApk).use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            withContext(Dispatchers.Main) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.android.package-archive"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Cyber Mind Academy App (APK)")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Install Cyber Mind Academy by Ravinder Sharma — Free AI & Cyber Security Courses, Live Classes, Pomodoro XP Studio & More!"
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(shareIntent, "Share Cyber Mind APK").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("CyberUtils", "APK share failed", e)
            Result.failure(e)
        }
    }

    fun shareAppInviteLink(
        context: Context,
        studentName: String,
        rollNumber: String,
        dayLevel: Int
    ) {
        try {
            val senderLine = if (studentName.isNotBlank()) {
                "Invited by: $studentName (${rollNumber.ifBlank { "Member" }} • Level $dayLevel)"
            } else {
                "Join Cyber Mind Academy"
            }
            val inviteBody = """
                *Cyber Mind Academy — Founded by Ravinder Sharma*
                Learn Ethical Hacking, AI Engineering, Python, Linux & Live Masterclasses with Verified Certificates!

                • Free AI & Cyber Security Starter Courses
                • Live Interactive Classes & Video Hub
                • Daily Day-Based Leveling, Pomodoro XP & Live Leaderboard
                • Gemini AI & ChatGPT Study Helpdesk

                $senderLine
                Ask Ravinder Sir on WhatsApp for latest APK & batch access: https://wa.me/$DEFAULT_WHATSAPP_NUMBER
            """.trimIndent()
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Join Cyber Mind Academy")
                putExtra(Intent.EXTRA_TEXT, inviteBody)
            }
            val chooser = Intent.createChooser(intent, "Share Cyber Mind Invite").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e("CyberUtils", "Invite share failed", e)
        }
    }
}

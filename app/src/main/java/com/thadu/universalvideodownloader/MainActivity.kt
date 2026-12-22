package com.thadu.universalvideodownloader

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.net.URLDecoder
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var urlInput: EditText
    private lateinit var statusText: TextView
    private lateinit var downloadButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(dp(22), dp(28), dp(22), dp(20))
            setBackgroundColor(0xFFF7F8FA.toInt())
        }

        val heading = TextView(this).apply {
            text = "Universal Video Downloader"
            textSize = 24f
            setTextColor(0xFF172033.toInt())
        }
        root.addView(heading, matchWrap())

        val subtitle = TextView(this).apply {
            text = "Paste a direct video or file link to download."
            textSize = 15f
            setTextColor(0xFF5B6472.toInt())
            setPadding(0, dp(10), 0, dp(20))
        }
        root.addView(subtitle, matchWrap())

        urlInput = EditText(this).apply {
            hint = "https://example.com/video.mp4"
            textSize = 16f
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_URI
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        root.addView(urlInput, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(54)
        ))

        downloadButton = Button(this).apply {
            text = "Download"
            textSize = 16f
            setOnClickListener { startDownload() }
        }
        val buttonParams = matchWrap()
        buttonParams.topMargin = dp(16)
        root.addView(downloadButton, buttonParams)

        statusText = TextView(this).apply {
            text = "Ready"
            textSize = 14f
            setTextColor(0xFF374151.toInt())
            setPadding(0, dp(18), 0, 0)
        }
        root.addView(statusText, matchWrap())

        val note = TextView(this).apply {
            text = "Note: This first build supports direct HTTP/HTTPS download links. " +
                "A normal webpage link may not be a direct video link. " +
                "DRM-protected or restricted streams are not supported."
            textSize = 13f
            setTextColor(0xFF687386.toInt())
            setPadding(0, dp(24), 0, 0)
        }
        root.addView(note, matchWrap())

        setContentView(root)
    }

    private fun startDownload() {
        val raw = urlInput.text.toString().trim()
        val uri = runCatching { Uri.parse(raw) }.getOrNull()
        if (raw.isBlank() || uri == null ||
            (uri.scheme != "https" && uri.scheme != "http") ||
            uri.host.isNullOrBlank()
        ) {
            urlInput.error = "Enter a valid HTTP or HTTPS link"
            return
        }

        try {
            val fileName = safeFileName(uri)
            val request = DownloadManager.Request(uri).apply {
                setTitle(fileName)
                setDescription("Downloading with Universal Video Downloader")
                setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                )
                setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS, fileName
                )
                setAllowedOverMetered(true)
                setAllowedOverRoaming(false)
            }
            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val id = manager.enqueue(request)
            statusText.text = "Download added. ID: $id\nSaved in Downloads."
            Toast.makeText(this, "Download started", Toast.LENGTH_SHORT).show()
            urlInput.text.clear()
        } catch (error: Exception) {
            statusText.text = "Could not start download: ${error.localizedMessage ?: "Unknown error"}"
        }
    }

    private fun safeFileName(uri: Uri): String {
        val rawName = uri.lastPathSegment
            ?.let { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrNull() }
            ?.takeIf { it.isNotBlank() }
            ?: "video_${System.currentTimeMillis()}.mp4"
        val cleaned = rawName
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('.', '_')
            .take(100)
        return cleaned.ifBlank { "video_${System.currentTimeMillis()}.mp4" }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
}

package com.mozaplayer.app

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private var fileChooserCallback:
        android.webkit.ValueCallback<Array<Uri>>? = null

    private var customView: View? = null
    private var customViewCallback:
        WebChromeClient.CustomViewCallback? = null

    private var originalSystemUiVisibility = 0

    private val filePickerLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            val callback = fileChooserCallback
            fileChooserCallback = null

            if (callback == null) return@registerForActivityResult

            if (result.resultCode != Activity.RESULT_OK) {
                callback.onReceiveValue(null)
                return@registerForActivityResult
            }

            val data = result.data
            val uris = mutableListOf<Uri>()

            if (data?.clipData != null) {
                val clip = data.clipData!!

                for (i in 0 until clip.itemCount) {
                    uris.add(clip.getItemAt(i).uri)
                }
            } else {
                data?.data?.let { uris.add(it) }
            }

            callback.onReceiveValue(
                if (uris.isEmpty()) null else uris.toTypedArray()
            )
        }

    private val mediaPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->

            val audioGranted =
                result[Manifest.permission.READ_MEDIA_AUDIO]
                    ?: hasAudioPermission()

            val videoGranted =
                result[Manifest.permission.READ_MEDIA_VIDEO]
                    ?: hasVideoPermission()

            notifyMediaPermission(audioGranted, videoGranted)

            if (!audioGranted || !videoGranted) {
                Toast.makeText(
                    this,
                    "Autorisez l'accès à la musique et aux vidéos pour afficher toute votre bibliothèque.",
                    Toast.LENGTH_LONG
                ).show()
            }

            requestNotificationPermission()
        }

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (!granted) {
                Toast.makeText(
                    this,
                    "Les notifications sont désactivées.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )

        createWebView()
        handleBackButton()
        requestMediaPermissions()
    }

    private fun createWebView() {

        webView = WebView(this).apply {

            setBackgroundColor(
                android.graphics.Color.rgb(18, 19, 20)
            )

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                mediaPlaybackRequiresUserGesture = true
                cacheMode = WebSettings.LOAD_DEFAULT
                loadsImagesAutomatically = true
                blockNetworkImage = false
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
                builtInZoomControls = false
                displayZoomControls = false
                setSupportZoom(false)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    safeBrowsingEnabled = true
                }
            }

            addJavascriptInterface(
                MoZaNativeBridge(),
                "MoZaNative"
            )

            webViewClient = object : WebViewClient() {

                override fun onPageFinished(
                    view: WebView,
                    url: String
                ) {
                    super.onPageFinished(view, url)

                    notifyMediaPermission(
                        hasAudioPermission(),
                        hasVideoPermission()
                    )
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {

                    val url = request.url

                    if (url.scheme == "http" ||
                        url.scheme == "https"
                    ) {
                        try {
                            startActivity(
                                Intent(Intent.ACTION_VIEW, url)
                            )
                        } catch (_: Exception) {
                            Toast.makeText(
                                this@MainActivity,
                                "Impossible d'ouvrir ce lien.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        return true
                    }

                    return false
                }
            }

            webChromeClient = object : WebChromeClient() {

                override fun onShowFileChooser(
                    webView: WebView,
                    filePathCallback:
                        android.webkit.ValueCallback<Array<Uri>>,
                    fileChooserParams: FileChooserParams
                ): Boolean {

                    fileChooserCallback?.onReceiveValue(null)
                    fileChooserCallback = filePathCallback

                    return try {
                        val intent = Intent(
                            Intent.ACTION_OPEN_DOCUMENT
                        ).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "*/*"
                            putExtra(
                                Intent.EXTRA_ALLOW_MULTIPLE,
                                true
                            )
                        }

                        filePickerLauncher.launch(intent)
                        true

                    } catch (_: Exception) {
                        fileChooserCallback?.onReceiveValue(null)
                        fileChooserCallback = null

                        Toast.makeText(
                            this@MainActivity,
                            "Impossible d'ouvrir le gestionnaire de fichiers.",
                            Toast.LENGTH_LONG
                        ).show()

                        false
                    }
                }

                override fun onShowCustomView(
                    view: View,
                    callback: CustomViewCallback
                ) {
                    showFullscreenVideo(view, callback)
                }

                override fun onHideCustomView() {
                    hideFullscreenVideo()
                }

                override fun onConsoleMessage(
                    consoleMessage: ConsoleMessage
                ): Boolean {
                    return true
                }
            }
        }

        setContentView(
            webView,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        webView.loadUrl("file:///android_asset/index.html")
    }

    private inner class MoZaNativeBridge {

        @JavascriptInterface
        fun requestMediaAccess() {
            runOnUiThread {
                requestMediaPermissions()
            }
        }

        @JavascriptInterface
        fun hasMediaAccess(): Boolean {
            return hasAudioPermission() &&
                hasVideoPermission()
        }

        @JavascriptInterface
        fun getMediaLibrary(): String {
            val result = JSONObject()

            try {
                result.put(
                    "authorizedAudio",
                    hasAudioPermission()
                )
                result.put(
                    "authorizedVideo",
                    hasVideoPermission()
                )

                val media = JSONArray()

                if (hasAudioPermission()) {
                    scanAudio(media)
                }

                if (hasVideoPermission()) {
                    scanVideo(media)
                }

                result.put("items", media)
                result.put("success", true)

            } catch (e: Exception) {
                result.put("success", false)
                result.put("error", e.message ?: "Erreur de lecture")
                result.put("items", JSONArray())
            }

            return result.toString()
        }
    }

    private fun requestMediaPermissions() {

        if (Build.VERSION.SDK_INT >= 33) {

            val permissions = mutableListOf<String>()

            if (!hasAudioPermission()) {
                permissions.add(
                    Manifest.permission.READ_MEDIA_AUDIO
                )
            }

            if (!hasVideoPermission()) {
                permissions.add(
                    Manifest.permission.READ_MEDIA_VIDEO
                )
            }

            if (permissions.isNotEmpty()) {
                mediaPermissionLauncher.launch(
                    permissions.toTypedArray()
                )
            } else {
                notifyMediaPermission(true, true)
                requestNotificationPermission()
            }

        } else {

            if (!hasAudioPermission() || !hasVideoPermission()) {
                mediaPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    )
                )
            } else {
                notifyMediaPermission(true, true)
                requestNotificationPermission()
            }
        }
    }

    private fun hasAudioPermission(): Boolean {
        val permission =
            if (Build.VERSION.SDK_INT >= 33) {
                Manifest.permission.READ_MEDIA_AUDIO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }

        return ContextCompat.checkSelfPermission(
            this,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasVideoPermission(): Boolean {
        val permission =
            if (Build.VERSION.SDK_INT >= 33) {
                Manifest.permission.READ_MEDIA_VIDEO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }

        return ContextCompat.checkSelfPermission(
            this,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun notifyMediaPermission(
        audio: Boolean,
        video: Boolean
    ) {
        if (!::webView.isInitialized) return

        val script = """
            window.dispatchEvent(
                new CustomEvent('mozaMediaPermission', {
                    detail: {
                        audio: $audio,
                        video: $video
                    }
                })
            );
        """.trimIndent()

        runOnUiThread {
            webView.evaluateJavascript(script, null)
        }
    }

    private fun scanAudio(output: JSONArray) {

        val collection =
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.SIZE
        )

        readMedia(
            collection,
            projection,
            "audio"
        ) { cursor, id ->

            val uri = ContentUris.withAppendedId(
                collection,
                id
            )

            JSONObject().apply {
                put("id", "audio_$id")
                put("key", uri.toString())
                put("uri", uri.toString())
                put("kind", "audio")
                put("title", cursor.string(
                    MediaStore.Audio.Media.TITLE
                ))
                put("artist", cursor.string(
                    MediaStore.Audio.Media.ARTIST
                ))
                put("album", cursor.string(
                    MediaStore.Audio.Media.ALBUM
                ))
                put("duration", cursor.long(
                    MediaStore.Audio.Media.DURATION
                ))
                put("dateAdded", cursor.long(
                    MediaStore.Audio.Media.DATE_ADDED
                ))
                put("name", cursor.string(
                    MediaStore.Audio.Media.DISPLAY_NAME
                ))
                put("mimeType", cursor.string(
                    MediaStore.Audio.Media.MIME_TYPE
                ))
                put("size", cursor.long(
                    MediaStore.Audio.Media.SIZE
                ))
            }
        }.forEach {
            output.put(it)
        }
    }

    private fun scanVideo(output: JSONArray) {

        val collection =
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.SIZE
        )

        readMedia(
            collection,
            projection,
            "video"
        ) { cursor, id ->

            val uri = ContentUris.withAppendedId(
                collection,
                id
            )

            JSONObject().apply {
                put("id", "video_$id")
                put("key", uri.toString())
                put("uri", uri.toString())
                put("kind", "video")
                put("title", cursor.string(
                    MediaStore.Video.Media.TITLE
                ))
                put("artist", "Vidéo")
                put("album", "Vidéos")
                put("duration", cursor.long(
                    MediaStore.Video.Media.DURATION
                ))
                put("dateAdded", cursor.long(
                    MediaStore.Video.Media.DATE_ADDED
                ))
                put("name", cursor.string(
                    MediaStore.Video.Media.DISPLAY_NAME
                ))
                put("mimeType", cursor.string(
                    MediaStore.Video.Media.MIME_TYPE
                ))
                put("size", cursor.long(
                    MediaStore.Video.Media.SIZE
                ))
            }
        }.forEach {
            output.put(it)
        }
    }

    private fun readMedia(
        collection: Uri,
        projection: Array<String>,
        kind: String,
        buildItem: (Cursor, Long) -> JSONObject
    ): List<JSONObject> {

        val results = mutableListOf<JSONObject>()

        val cursor = contentResolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.MediaColumns.DATE_ADDED} DESC"
        ) ?: return results

        cursor.use {
            val idIndex = it.getColumnIndex(
                MediaStore.MediaColumns._ID
            )

            if (idIndex < 0) return results

            while (it.moveToNext()) {
                try {
                    val id = it.getLong(idIndex)
                    results.add(buildItem(it, id))
                } catch (_: Exception) {
                    // Ignorer un fichier illisible
                }
            }
        }

        return results
    }

    private fun Cursor.string(column: String): String {
        val index = getColumnIndex(column)
        if (index < 0 || isNull(index)) return ""
        return getString(index) ?: ""
    }

    private fun Cursor.long(column: String): Long {
        val index = getColumnIndex(column)
        if (index < 0 || isNull(index)) return 0L
        return getLong(index)
    }

    private fun requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= 33) {

            val permission =
                Manifest.permission.POST_NOTIFICATIONS

            val granted =
                ContextCompat.checkSelfPermission(
                    this,
                    permission
                ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                notificationPermissionLauncher.launch(permission)
            }
        }
    }

    private fun showFullscreenVideo(
        view: View,
        callback: WebChromeClient.CustomViewCallback
    ) {
        if (customView != null) {
            callback.onCustomViewHidden()
            return
        }

        customView = view
        customViewCallback = callback

        originalSystemUiVisibility =
            window.decorView.systemUiVisibility

        val decor = window.decorView as FrameLayout

        decor.addView(
            view,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        window.decorView.systemUiVisibility =
            (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            )
    }

    private fun hideFullscreenVideo() {

        val view = customView ?: return
        val decor = window.decorView as FrameLayout

        decor.removeView(view)
        customView = null

        window.decorView.systemUiVisibility =
            originalSystemUiVisibility

        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
    }

    private fun handleBackButton() {

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (customView != null) {
                        hideFullscreenVideo()
                        return
                    }

                    if (::webView.isInitialized &&
                        webView.canGoBack()
                    ) {
                        webView.goBack()
                        return
                    }

                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        )
    }

    override fun onResume() {
        super.onResume()

        if (::webView.isInitialized) {
            webView.onResume()
        }
    }

    override fun onPause() {
        if (::webView.isInitialized) {
            webView.onPause()
        }

        super.onPause()
    }

    override fun onDestroy() {

        fileChooserCallback?.onReceiveValue(null)
        fileChooserCallback = null

        if (customView != null) {
            hideFullscreenVideo()
        }

        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.clearHistory()
            webView.removeAllViews()
            webView.destroy()
        }

        super.onDestroy()
    }
}

package com.mozaplayer.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.ConsoleMessage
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

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private var fileChooserCallback: android.webkit.ValueCallback<Array<Uri>>? = null

    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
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
        requestNotificationPermission()
    }

    private fun createWebView() {

        webView = WebView(this).apply {

            setBackgroundColor(android.graphics.Color.rgb(18, 19, 20))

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

            webViewClient = object : WebViewClient() {

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {

                    val url = request.url

                    if (url.scheme == "http" || url.scheme == "https") {
                        try {
                            startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    url
                                )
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
                    filePathCallback: android.webkit.ValueCallback<Array<Uri>>,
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

    private fun handleBackButton() {

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (customView != null) {
                        hideFullscreenVideo()
                        return
                    }

                    if (::webView.isInitialized && webView.canGoBack()) {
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

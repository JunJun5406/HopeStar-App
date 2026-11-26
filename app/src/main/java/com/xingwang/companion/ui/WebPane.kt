package com.xingwang.companion.ui

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/** 让页面上的按钮能操作同一个 WebView（刷新 / 回退）。 */
class WebHandle {
    var webView: WebView? = null
        private set

    private var loadedUrl: String? = null
    private var pendingUrl: String? = null

    fun attach(view: WebView) {
        webView = view
        pendingUrl?.let {
            loadedUrl = it
            view.loadUrl(it)
            pendingUrl = null
        }
    }

    fun load(url: String) {
        if (url.isBlank()) return
        val view = webView
        if (view == null) {
            pendingUrl = url
            return
        }
        if (url == loadedUrl) return
        loadedUrl = url
        view.loadUrl(url)
    }

    fun reload() {
        webView?.reload()
    }

    fun canGoBack(): Boolean = webView?.canGoBack() == true

    fun goBack() {
        webView?.goBack()
    }

    fun release() {
        webView?.stopLoading()
        webView?.destroy()
        webView = null
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebPane(url: String, handle: WebHandle, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    loadsImagesAutomatically = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    builtInZoomControls = false
                    displayZoomControls = false
                    cacheMode = WebSettings.LOAD_DEFAULT
                }
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                handle.attach(this)
            }
        },
    )
    LaunchedEffect(url) {
        handle.load(url)
    }
    DisposableEffect(Unit) {
        onDispose { handle.release() }
    }
}

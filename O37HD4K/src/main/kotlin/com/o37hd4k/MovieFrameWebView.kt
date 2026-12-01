package com.o37hd4k

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.HttpUrl
import kotlin.coroutines.resume

/** Read the selected movie's iframe even if the page makes no more network requests after loading. */
@SuppressLint("SetJavaScriptEnabled")
internal suspend fun resolveMovieFrame(context: Context, movie: HttpUrl): String? =
    withContext(Dispatchers.Main.immediate) {
        val view = WebView(context)
        try {
            view.settings.javaScriptEnabled = true
            view.settings.domStorageEnabled = true
            view.webViewClient = WebViewClient()
            val script = Mv18Player.probeScript(movie)
            view.loadUrl(movie.toString())
            withTimeoutOrNull(15_000L) {
                var frame: String?
                do {
                    delay(250)
                    val result = suspendCancellableCoroutine { continuation ->
                        view.evaluateJavascript(script) {
                            continuation.resume(it)
                        }
                    }
                    frame = Mv18Player.frameFromProbe(result)
                } while (frame == null)
                frame
            }
        } finally {
            view.stopLoading()
            view.destroy()
        }
    }

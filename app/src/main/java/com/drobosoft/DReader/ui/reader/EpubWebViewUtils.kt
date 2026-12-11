package com.drobosoft.DReader.ui.reader

import android.webkit.WebView

internal fun restoreWebViewPagingScroll(
    webView: WebView,
    fraction: Float,
    onComplete: (() -> Unit)? = null,
) {
    val safeFraction = fraction.coerceIn(0f, 1f)
    val script = "(function(){ " +
        "var p = document.getElementById('dreader-paginator'); " +
        "if(p && typeof dreaderGetPageInfo === 'function') { " +
        "  var m = dreaderGetPageInfo(); " +
        "  var targetPage = Math.max(1, Math.min(m.totalPages, Math.round($safeFraction * (m.totalPages - 1)) + 1)); " +
        "  dreaderGoToPage(targetPage); " +
        "  return true; " +
        "} " +
        "return false; " +
        "})()"
    webView.evaluateJavascript(script) {
        onComplete?.invoke()
    }
}

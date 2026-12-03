package com.airlock.dialer;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private boolean fallbackTriggered = false;

    private static final String PRIMARY_URL = "http://127.0.0.1:8080/frontend/crm-receptionist.html";
    private static final String FALLBACK_URL = "http://127.0.0.1:8080/index.html";

    private void triggerFallbackIfNeeded(String failedUrl) {
        if (!fallbackTriggered && webView != null && !FALLBACK_URL.equals(failedUrl)) {
            fallbackTriggered = true;
            webView.loadUrl(FALLBACK_URL);
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request != null && request.isForMainFrame()) {
                    triggerFallbackIfNeeded(request.getUrl() != null ? request.getUrl().toString() : "");
                }
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
                super.onReceivedHttpError(view, request, errorResponse);
                if (request != null && request.isForMainFrame() && errorResponse != null && errorResponse.getStatusCode() >= 400) {
                    triggerFallbackIfNeeded(request.getUrl() != null ? request.getUrl().toString() : "");
                }
            }
        });

        fallbackTriggered = false;
        webView.loadUrl(PRIMARY_URL);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.evaluateJavascript(
                "document.dispatchEvent(new Event('visibilitychange'));",
                null
            );
        }
    }
}
